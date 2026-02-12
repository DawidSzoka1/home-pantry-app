from decimal import Decimal
from unittest.mock import patch
from django.test import TestCase
from django.utils import timezone
from rest_framework.test import APITestCase, APIClient
from rest_framework import status

from users.models import User
from products.models import Product, Nutriments, Unit, ProductUnitConversion
from inventory.models import Inventory, InventoryItem
from recipe.models import Recipe, Ingredient, IngredientRecipe
from macros.models import UserMacroGoals, DailyLog, FullDayLog
from macros.services import get_ingredient_amount_in_grams, deduct_from_inventory, log_recipe_as_meal


def mock_get_user(request, token=None):
    """Mock function for get_user_from_request"""
    return User.objects.first()


class UserMacroGoalsTestCase(APITestCase):
    """Tests for UserMacroGoals API"""

    def setUp(self):
        self.user = User.objects.create(
            username='testuser',
            email='test@test.com',
            keycloak_id='test-keycloak-id'
        )
        self.goals = UserMacroGoals.objects.create(
            user=self.user,
            calorie_goal=2500,
            protein_goal=150,
            carbohydrate_goal=300,
            fat_goal=80
        )
        self.client = APIClient()

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_list_user_goals(self):
        """Test listing user macro goals"""
        response = self.client.get('/macros/user-goals/')
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertEqual(len(response.data), 1)
        self.assertEqual(response.data[0]['calorie_goal'], 2500)

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_retrieve_user_goals(self):
        """Test retrieving specific user macro goals"""
        response = self.client.get(f'/macros/user-goals/{self.goals.id}/')
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertEqual(response.data['protein_goal'], 150)

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_update_user_goals(self):
        """Test updating user macro goals"""
        data = {'calorie_goal': 3000, 'protein_goal': 180}
        response = self.client.patch(
            f'/macros/user-goals/{self.goals.id}/',
            data,
            format='json'
        )
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.goals.refresh_from_db()
        self.assertEqual(self.goals.calorie_goal, 3000)
        self.assertEqual(self.goals.protein_goal, 180)


class DailyLogTestCase(APITestCase):
    """Tests for DailyLog API"""

    def setUp(self):
        self.user = User.objects.create(
            username='testuser',
            email='test@test.com',
            keycloak_id='test-keycloak-id'
        )
        self.product = Product.objects.create(
            name='Test Product',
            brand='Test Brand',
            barcode='123456789'
        )
        self.nutriments = Nutriments.objects.create(
            product=self.product,
            calories=Decimal('200'),
            protein=Decimal('20'),
            carbohydrates=Decimal('30'),
            fat=Decimal('10'),
            sugar=Decimal('5'),
            saturated_fat=Decimal('3'),
            fiber=Decimal('2'),
            salt=Decimal('1')
        )
        self.full_day_log = FullDayLog.objects.create(
            user=self.user,
            date='2024-01-15'
        )
        self.daily_log = DailyLog.objects.create(
            user=self.user,
            product=self.product,
            amount_consumed=Decimal('150'),
            meal_type='breakfast',
            full_day_log=self.full_day_log
        )
        self.client = APIClient()

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_list_daily_logs(self):
        """Test listing daily logs"""
        response = self.client.get('/macros/daily-logs/')
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertEqual(len(response.data), 1)

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_create_daily_log(self):
        """Test creating a new daily log via perform_create (auto user + full_day_log)"""
        data = {
            'product': self.product.id,
            'amount_consumed': '200',
            'meal_type': 'lunch',
        }
        response = self.client.post('/macros/daily-logs/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)
        self.assertEqual(DailyLog.objects.count(), 2)
        new_log = DailyLog.objects.latest('id')
        self.assertEqual(new_log.user, self.user)
        self.assertIsNotNone(new_log.full_day_log)

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_create_daily_log_with_inventory_deduction(self):
        """Test creating daily log with inventory_item_id deducts from inventory"""
        inventory = Inventory.objects.create(name='Fridge', user=self.user)
        item = InventoryItem.objects.create(
            inventory=inventory,
            product=self.product,
            quantity=Decimal('500'),
            unit_of_measure='g',
            user=self.user
        )
        data = {
            'product': self.product.id,
            'amount_consumed': '200',
            'meal_type': 'lunch',
            'inventory_item_id': item.id,
        }
        response = self.client.post('/macros/daily-logs/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)
        item.refresh_from_db()
        self.assertEqual(item.quantity, Decimal('300'))

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_create_daily_log_inventory_deduction_deletes_empty_item(self):
        """Test that inventory item is deleted when quantity reaches 0"""
        inventory = Inventory.objects.create(name='Fridge', user=self.user)
        item = InventoryItem.objects.create(
            inventory=inventory,
            product=self.product,
            quantity=Decimal('100'),
            unit_of_measure='g',
            user=self.user
        )
        data = {
            'product': self.product.id,
            'amount_consumed': '150',
            'meal_type': 'lunch',
            'inventory_item_id': item.id,
        }
        response = self.client.post('/macros/daily-logs/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)
        self.assertFalse(InventoryItem.objects.filter(id=item.id).exists())

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_create_daily_log_inventory_cascades_to_other_items(self):
        """Test that deduction cascades across multiple inventory items when preferred item is insufficient"""
        inventory = Inventory.objects.create(name='Fridge', user=self.user)
        # Preferred item: only 60g, expires sooner
        preferred = InventoryItem.objects.create(
            inventory=inventory,
            product=self.product,
            quantity=Decimal('60'),
            unit_of_measure='g',
            user=self.user,
            expiration_date='2025-06-01'
        )
        # Second item: 300g, expires later
        other = InventoryItem.objects.create(
            inventory=inventory,
            product=self.product,
            quantity=Decimal('300'),
            unit_of_measure='g',
            user=self.user,
            expiration_date='2025-12-01'
        )
        data = {
            'product': self.product.id,
            'amount_consumed': '200',
            'meal_type': 'lunch',
            'inventory_item_id': preferred.id,
        }
        response = self.client.post('/macros/daily-logs/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)
        # Preferred item (60g) fully consumed -> deleted
        self.assertFalse(InventoryItem.objects.filter(id=preferred.id).exists())
        # Remaining 140g cascaded to other item: 300 - 140 = 160
        other.refresh_from_db()
        self.assertEqual(other.quantity, Decimal('160'))

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_daily_log_consumed_values(self):
        """Test that consumed values are calculated correctly"""
        response = self.client.get(f'/macros/daily-logs/{self.daily_log.id}/')
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        # 150g consumed, nutriments are per 100g
        # calories: (200/100) * 150 = 300
        self.assertEqual(response.data['consumed_calories'], 300.0)
        # protein: (20/100) * 150 = 30
        self.assertEqual(response.data['consumed_protein'], 30.0)

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_delete_daily_log(self):
        """Test deleting a daily log"""
        response = self.client.delete(f'/macros/daily-logs/{self.daily_log.id}/')
        self.assertEqual(response.status_code, status.HTTP_204_NO_CONTENT)
        self.assertEqual(DailyLog.objects.count(), 0)


class LogRecipeTestCase(APITestCase):
    """Tests for POST /daily-logs/log-recipe/"""

    def setUp(self):
        self.user = User.objects.create(
            username='testuser',
            email='test@test.com',
            keycloak_id='test-keycloak-id'
        )
        self.gram_unit = Unit.objects.create(name='gram', abbreviation='g', is_base_unit=True)
        self.tbsp_unit = Unit.objects.create(name='tablespoon', abbreviation='tbsp', is_base_unit=False)

        self.product_rice = Product.objects.create(name='Rice', brand='Generic', barcode='111')
        Nutriments.objects.create(
            product=self.product_rice,
            calories=Decimal('130'), protein=Decimal('2.7'),
            carbohydrates=Decimal('28'), fat=Decimal('0.3'),
        )

        self.product_oil = Product.objects.create(name='Olive Oil', brand='Generic', barcode='222')
        Nutriments.objects.create(
            product=self.product_oil,
            calories=Decimal('884'), protein=Decimal('0'),
            carbohydrates=Decimal('0'), fat=Decimal('100'),
        )
        # 1 tbsp olive oil = 14g
        ProductUnitConversion.objects.create(
            product=self.product_oil, unit=self.tbsp_unit, weight=Decimal('14')
        )

        self.recipe = Recipe.objects.create(
            name='Simple Rice', description='Easy rice', cook_time_minutes=20,
            servings=2, created_by=self.user
        )
        # 200g rice
        self.ingredient_rice = Ingredient.objects.create(
            amount=Decimal('200'), unit=self.gram_unit, product=self.product_rice
        )
        IngredientRecipe.objects.create(
            ingredient=self.ingredient_rice, recipe=self.recipe, instructions='Cook rice'
        )
        # 2 tbsp olive oil
        self.ingredient_oil = Ingredient.objects.create(
            amount=Decimal('2'), unit=self.tbsp_unit, product=self.product_oil
        )
        IngredientRecipe.objects.create(
            ingredient=self.ingredient_oil, recipe=self.recipe, instructions='Add oil'
        )

        self.client = APIClient()

    @patch('macros.views.get_user_from_request', mock_get_user)
    @patch('macros.services.get_user_from_request', mock_get_user)
    def test_log_recipe_creates_daily_logs(self):
        """Test that logging a recipe creates DailyLog entries for each ingredient"""
        data = {
            'recipe_id': self.recipe.id,
            'servings_consumed': '1',
            'meal_type': 'lunch',
            'deduct_from_inventory': False,
        }
        response = self.client.post('/macros/daily-logs/log-recipe/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)
        self.assertEqual(len(response.data['data']), 2)
        self.assertEqual(DailyLog.objects.filter(user=self.user, meal_type='lunch').count(), 2)

    @patch('macros.views.get_user_from_request', mock_get_user)
    @patch('macros.services.get_user_from_request', mock_get_user)
    def test_log_recipe_calculates_amounts_correctly(self):
        """Test amount calculation: 1 serving out of 2 = ratio 0.5"""
        data = {
            'recipe_id': self.recipe.id,
            'servings_consumed': '1',
            'meal_type': 'lunch',
            'deduct_from_inventory': False,
        }
        response = self.client.post('/macros/daily-logs/log-recipe/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)

        # ratio = 1/2 = 0.5
        # rice: 200g * 0.5 = 100g
        rice_log = DailyLog.objects.get(product=self.product_rice)
        self.assertEqual(rice_log.amount_consumed, Decimal('100.00'))

        # oil: 2 tbsp * 14g/tbsp = 28g, 28g * 0.5 = 14g
        oil_log = DailyLog.objects.get(product=self.product_oil)
        self.assertEqual(oil_log.amount_consumed, Decimal('14.00'))

    @patch('macros.views.get_user_from_request', mock_get_user)
    @patch('macros.services.get_user_from_request', mock_get_user)
    def test_log_recipe_with_inventory_deduction(self):
        """Test that logging a recipe deducts from inventory"""
        inventory = Inventory.objects.create(name='Pantry', user=self.user)
        rice_item = InventoryItem.objects.create(
            inventory=inventory, product=self.product_rice,
            quantity=Decimal('500'), unit_of_measure='g', user=self.user,
            expiration_date='2025-12-31'
        )
        oil_item = InventoryItem.objects.create(
            inventory=inventory, product=self.product_oil,
            quantity=Decimal('100'), unit_of_measure='g', user=self.user,
            expiration_date='2025-12-31'
        )

        data = {
            'recipe_id': self.recipe.id,
            'servings_consumed': '2',
            'meal_type': 'dinner',
            'deduct_from_inventory': True,
        }
        response = self.client.post('/macros/daily-logs/log-recipe/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)

        # ratio = 2/2 = 1.0
        # rice: 200g deducted from 500g -> 300g left
        rice_item.refresh_from_db()
        self.assertEqual(rice_item.quantity, Decimal('300.00'))

        # oil: 2 tbsp * 14g = 28g deducted from 100g -> 72g left
        oil_item.refresh_from_db()
        self.assertEqual(oil_item.quantity, Decimal('72.00'))

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_log_recipe_not_found(self):
        """Test 404 when recipe doesn't exist"""
        data = {
            'recipe_id': 99999,
            'servings_consumed': '1',
            'meal_type': 'lunch',
        }
        response = self.client.post('/macros/daily-logs/log-recipe/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_404_NOT_FOUND)
        self.assertEqual(response.data['error_code'], 'RECIPE_NOT_FOUND')

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_log_recipe_invalid_meal_type(self):
        """Test validation error for invalid meal type"""
        data = {
            'recipe_id': self.recipe.id,
            'servings_consumed': '1',
            'meal_type': 'brunch',
        }
        response = self.client.post('/macros/daily-logs/log-recipe/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_400_BAD_REQUEST)
        self.assertEqual(response.data['error_code'], 'VALIDATION_ERROR')

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_log_recipe_creates_full_day_log(self):
        """Test that logging a recipe creates FullDayLog for today if not exists"""
        today = timezone.now().date()
        self.assertFalse(FullDayLog.objects.filter(user=self.user, date=today).exists())

        data = {
            'recipe_id': self.recipe.id,
            'servings_consumed': '1',
            'meal_type': 'breakfast',
            'deduct_from_inventory': False,
        }
        response = self.client.post('/macros/daily-logs/log-recipe/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)
        self.assertTrue(FullDayLog.objects.filter(user=self.user, date=today).exists())


class FullDayLogTestCase(APITestCase):
    """Tests for FullDayLog API"""

    def setUp(self):
        self.user = User.objects.create(
            username='testuser',
            email='test@test.com',
            keycloak_id='test-keycloak-id'
        )
        self.product = Product.objects.create(
            name='Test Product',
            brand='Test Brand',
            barcode='123456789'
        )
        self.nutriments = Nutriments.objects.create(
            product=self.product,
            calories=Decimal('100'),
            protein=Decimal('10'),
            carbohydrates=Decimal('20'),
            fat=Decimal('5'),
            sugar=Decimal('5'),
            saturated_fat=Decimal('2'),
            fiber=Decimal('1'),
            salt=Decimal('0.5')
        )
        self.full_day_log = FullDayLog.objects.create(
            user=self.user,
            date='2024-01-15'
        )
        # Create two daily logs for the same day
        self.daily_log1 = DailyLog.objects.create(
            user=self.user,
            product=self.product,
            amount_consumed=Decimal('100'),  # 100g
            meal_type='breakfast',
            full_day_log=self.full_day_log
        )
        self.daily_log2 = DailyLog.objects.create(
            user=self.user,
            product=self.product,
            amount_consumed=Decimal('200'),  # 200g
            meal_type='lunch',
            full_day_log=self.full_day_log
        )
        self.client = APIClient()

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_list_full_day_logs(self):
        """Test listing full day logs"""
        response = self.client.get('/macros/full-daily-log/')
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertEqual(len(response.data), 1)

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_full_day_log_totals(self):
        """Test that total values are calculated correctly"""
        response = self.client.get(f'/macros/full-daily-log/{self.full_day_log.id}/')
        self.assertEqual(response.status_code, status.HTTP_200_OK)

        # Total consumed: 100g + 200g = 300g
        # Per 100g: calories=100, protein=10, carbs=20, fat=5
        # Log1 (100g): cal=100, prot=10, carbs=20, fat=5
        # Log2 (200g): cal=200, prot=20, carbs=40, fat=10
        # Total: cal=300, prot=30, carbs=60, fat=15
        self.assertEqual(response.data['total_calories'], 300)
        self.assertEqual(response.data['total_protein'], 30)
        self.assertEqual(response.data['total_carbohydrates'], 60)
        self.assertEqual(response.data['total_fats'], 15)

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_get_day_log_action(self):
        """Test get_day_log action endpoint"""
        response = self.client.get('/macros/full-daily-log/day-log/2024-01-15/')
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertIn('data', response.data)

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_get_day_log_not_found(self):
        """Test get_day_log action returns 404 for non-existent date"""
        response = self.client.get('/macros/full-daily-log/day-log/2024-12-31/')
        self.assertEqual(response.status_code, status.HTTP_404_NOT_FOUND)
        self.assertEqual(response.data['error_code'], 'DAY_LOG_NOT_FOUND')

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_get_from_to_action(self):
        """Test from-to date range endpoint"""
        FullDayLog.objects.create(user=self.user, date='2024-01-16')
        response = self.client.get('/macros/full-daily-log/from/2024-01-14/to/2024-01-17/')
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertIn('data', response.data)
        self.assertEqual(len(response.data['data']), 2)

    @patch('macros.views.get_user_from_request', mock_get_user)
    def test_get_from_to_not_found(self):
        """Test from-to returns 404 for empty date range"""
        response = self.client.get('/macros/full-daily-log/from/2025-01-01/to/2025-01-31/')
        self.assertEqual(response.status_code, status.HTTP_404_NOT_FOUND)
        self.assertEqual(response.data['error_code'], 'DAY_LOGS_NOT_FOUND')


class DailyLogModelTestCase(TestCase):
    """Tests for DailyLog model properties"""

    def setUp(self):
        self.user = User.objects.create(
            username='testuser',
            email='test@test.com',
            keycloak_id='test-keycloak-id'
        )
        self.product = Product.objects.create(
            name='Test Product',
            brand='Test Brand',
            barcode='123456789'
        )
        self.nutriments = Nutriments.objects.create(
            product=self.product,
            calories=Decimal('250'),
            protein=Decimal('25'),
            carbohydrates=Decimal('40'),
            fat=Decimal('12'),
            sugar=Decimal('8'),
            saturated_fat=Decimal('4'),
            fiber=Decimal('3'),
            salt=Decimal('1.5')
        )

    def test_consumed_calories_calculation(self):
        """Test consumed_calories property calculation"""
        log = DailyLog.objects.create(
            user=self.user,
            product=self.product,
            amount_consumed=Decimal('200'),
            meal_type='dinner'
        )
        # (250 / 100) * 200 = 500
        self.assertEqual(log.consumed_calories, 500)

    def test_consumed_protein_calculation(self):
        """Test consumed_protein property calculation"""
        log = DailyLog.objects.create(
            user=self.user,
            product=self.product,
            amount_consumed=Decimal('150'),
            meal_type='lunch'
        )
        # (25 / 100) * 150 = 37.5
        self.assertEqual(log.consumed_protein, Decimal('37.5'))

    def test_consumed_values_without_nutriments(self):
        """Test consumed values return 0 when product has no nutriments"""
        product_without_nutriments = Product.objects.create(
            name='No Nutriments Product',
            brand='Test',
            barcode='987654321'
        )
        log = DailyLog.objects.create(
            user=self.user,
            product=product_without_nutriments,
            amount_consumed=Decimal('100'),
            meal_type='snack'
        )
        self.assertEqual(log.consumed_calories, 0)
        self.assertEqual(log.consumed_protein, 0)
        self.assertEqual(log.consumed_carbohydrates, 0)
        self.assertEqual(log.consumed_fat, 0)


class ServiceTestCase(TestCase):
    """Tests for macros/services.py functions"""

    def setUp(self):
        self.user = User.objects.create(
            username='testuser', email='test@test.com', keycloak_id='test-kc-id'
        )
        self.gram_unit = Unit.objects.create(name='gram', abbreviation='g', is_base_unit=True)
        self.tbsp_unit = Unit.objects.create(name='tablespoon', abbreviation='tbsp', is_base_unit=False)
        self.product = Product.objects.create(name='Flour', brand='Generic', barcode='333')
        Nutriments.objects.create(
            product=self.product,
            calories=Decimal('364'), protein=Decimal('10'),
            carbohydrates=Decimal('76'), fat=Decimal('1'),
        )

    def test_get_ingredient_amount_base_unit(self):
        """Test that base unit returns raw amount"""
        ingredient = Ingredient.objects.create(
            amount=Decimal('250'), unit=self.gram_unit, product=self.product
        )
        result = get_ingredient_amount_in_grams(ingredient)
        self.assertEqual(result, Decimal('250'))

    def test_get_ingredient_amount_with_conversion(self):
        """Test that non-base unit uses ProductUnitConversion"""
        ProductUnitConversion.objects.create(
            product=self.product, unit=self.tbsp_unit, weight=Decimal('8')
        )
        ingredient = Ingredient.objects.create(
            amount=Decimal('3'), unit=self.tbsp_unit, product=self.product
        )
        result = get_ingredient_amount_in_grams(ingredient)
        self.assertEqual(result, Decimal('24'))  # 3 * 8 = 24g

    def test_get_ingredient_amount_no_conversion(self):
        """Test fallback: non-base unit without conversion returns raw amount"""
        ingredient = Ingredient.objects.create(
            amount=Decimal('5'), unit=self.tbsp_unit, product=self.product
        )
        result = get_ingredient_amount_in_grams(ingredient)
        self.assertEqual(result, Decimal('5'))

    def test_get_ingredient_amount_null_unit(self):
        """Test that null unit returns raw amount"""
        ingredient = Ingredient.objects.create(
            amount=Decimal('100'), unit=None, product=self.product
        )
        result = get_ingredient_amount_in_grams(ingredient)
        self.assertEqual(result, Decimal('100'))

    def test_deduct_from_inventory_fefo(self):
        """Test FEFO deduction: shortest expiry first"""
        inventory = Inventory.objects.create(name='Pantry', user=self.user)
        item1 = InventoryItem.objects.create(
            inventory=inventory, product=self.product,
            quantity=Decimal('50'), unit_of_measure='g', user=self.user,
            expiration_date='2025-06-01'
        )
        item2 = InventoryItem.objects.create(
            inventory=inventory, product=self.product,
            quantity=Decimal('200'), unit_of_measure='g', user=self.user,
            expiration_date='2025-12-01'
        )

        deduct_from_inventory(self.user, self.product, Decimal('80'))

        # item1 (50g, earlier expiry) should be fully consumed and deleted
        self.assertFalse(InventoryItem.objects.filter(id=item1.id).exists())
        # item2 should have 200 - 30 = 170g remaining
        item2.refresh_from_db()
        self.assertEqual(item2.quantity, Decimal('170'))

    def test_deduct_from_inventory_exact_amount(self):
        """Test deduction of exact inventory amount deletes item"""
        inventory = Inventory.objects.create(name='Pantry', user=self.user)
        item = InventoryItem.objects.create(
            inventory=inventory, product=self.product,
            quantity=Decimal('100'), unit_of_measure='g', user=self.user,
        )
        deduct_from_inventory(self.user, self.product, Decimal('100'))
        self.assertFalse(InventoryItem.objects.filter(id=item.id).exists())

    def test_deduct_with_preferred_item_cascades(self):
        """Test that preferred_item_id is used first, then cascades to FEFO"""
        inventory = Inventory.objects.create(name='Pantry', user=self.user)
        # Item with later expiry but chosen as preferred
        preferred = InventoryItem.objects.create(
            inventory=inventory, product=self.product,
            quantity=Decimal('30'), unit_of_measure='g', user=self.user,
            expiration_date='2025-12-01'
        )
        # Item with earlier expiry (FEFO would pick this first normally)
        earlier = InventoryItem.objects.create(
            inventory=inventory, product=self.product,
            quantity=Decimal('100'), unit_of_measure='g', user=self.user,
            expiration_date='2025-06-01'
        )

        deduct_from_inventory(self.user, self.product, Decimal('50'), preferred_item_id=preferred.id)

        # Preferred (30g) fully consumed -> deleted
        self.assertFalse(InventoryItem.objects.filter(id=preferred.id).exists())
        # Remaining 20g cascaded to earlier expiry item: 100 - 20 = 80
        earlier.refresh_from_db()
        self.assertEqual(earlier.quantity, Decimal('80'))

    def test_deduct_preferred_item_sufficient(self):
        """Test that when preferred item has enough, no cascade happens"""
        inventory = Inventory.objects.create(name='Pantry', user=self.user)
        preferred = InventoryItem.objects.create(
            inventory=inventory, product=self.product,
            quantity=Decimal('200'), unit_of_measure='g', user=self.user,
        )
        other = InventoryItem.objects.create(
            inventory=inventory, product=self.product,
            quantity=Decimal('100'), unit_of_measure='g', user=self.user,
        )

        deduct_from_inventory(self.user, self.product, Decimal('50'), preferred_item_id=preferred.id)

        preferred.refresh_from_db()
        self.assertEqual(preferred.quantity, Decimal('150'))
        other.refresh_from_db()
        self.assertEqual(other.quantity, Decimal('100'))  # untouched

    def test_deduct_cascades_across_three_items(self):
        """Test cascade across 3 items when amount exceeds all individual items"""
        inventory = Inventory.objects.create(name='Pantry', user=self.user)
        item1 = InventoryItem.objects.create(
            inventory=inventory, product=self.product,
            quantity=Decimal('30'), unit_of_measure='g', user=self.user,
            expiration_date='2025-03-01'
        )
        item2 = InventoryItem.objects.create(
            inventory=inventory, product=self.product,
            quantity=Decimal('40'), unit_of_measure='g', user=self.user,
            expiration_date='2025-06-01'
        )
        item3 = InventoryItem.objects.create(
            inventory=inventory, product=self.product,
            quantity=Decimal('100'), unit_of_measure='g', user=self.user,
            expiration_date='2025-12-01'
        )

        deduct_from_inventory(self.user, self.product, Decimal('90'))

        # item1 (30g) -> deleted
        self.assertFalse(InventoryItem.objects.filter(id=item1.id).exists())
        # item2 (40g) -> deleted (30+40=70, remaining 20)
        self.assertFalse(InventoryItem.objects.filter(id=item2.id).exists())
        # item3: 100 - 20 = 80
        item3.refresh_from_db()
        self.assertEqual(item3.quantity, Decimal('80'))

    def test_log_recipe_as_meal_not_found(self):
        """Test that non-existent recipe returns error"""
        logs, error = log_recipe_as_meal(self.user, 99999, Decimal('1'), 'lunch')
        self.assertIsNone(logs)
        self.assertEqual(error, 'RECIPE_NOT_FOUND')

    def test_log_recipe_as_meal_creates_logs(self):
        """Test that log_recipe_as_meal creates correct DailyLog entries"""
        recipe = Recipe.objects.create(
            name='Test Recipe', description='Test', cook_time_minutes=10,
            servings=1, created_by=self.user
        )
        ingredient = Ingredient.objects.create(
            amount=Decimal('100'), unit=self.gram_unit, product=self.product
        )
        IngredientRecipe.objects.create(
            ingredient=ingredient, recipe=recipe, instructions='Mix'
        )

        logs, error = log_recipe_as_meal(
            self.user, recipe.id, Decimal('1'), 'dinner', deduct_inventory=False
        )
        self.assertIsNone(error)
        self.assertEqual(len(logs), 1)
        self.assertEqual(logs[0].amount_consumed, Decimal('100'))
        self.assertEqual(logs[0].meal_type, 'dinner')


class LogRecipeSerializerTestCase(TestCase):
    """Tests for LogRecipeRequestSerializer"""

    def test_valid_data(self):
        from macros.serializers import LogRecipeRequestSerializer
        data = {
            'recipe_id': 1,
            'servings_consumed': '2.5',
            'meal_type': 'lunch',
            'deduct_from_inventory': True,
        }
        serializer = LogRecipeRequestSerializer(data=data)
        self.assertTrue(serializer.is_valid())

    def test_invalid_meal_type(self):
        from macros.serializers import LogRecipeRequestSerializer
        data = {
            'recipe_id': 1,
            'servings_consumed': '1',
            'meal_type': 'brunch',
        }
        serializer = LogRecipeRequestSerializer(data=data)
        self.assertFalse(serializer.is_valid())
        self.assertIn('meal_type', serializer.errors)

    def test_missing_required_fields(self):
        from macros.serializers import LogRecipeRequestSerializer
        serializer = LogRecipeRequestSerializer(data={})
        self.assertFalse(serializer.is_valid())
        self.assertIn('recipe_id', serializer.errors)
        self.assertIn('servings_consumed', serializer.errors)
        self.assertIn('meal_type', serializer.errors)

    def test_default_deduct_from_inventory(self):
        from macros.serializers import LogRecipeRequestSerializer
        data = {
            'recipe_id': 1,
            'servings_consumed': '1',
            'meal_type': 'breakfast',
        }
        serializer = LogRecipeRequestSerializer(data=data)
        self.assertTrue(serializer.is_valid())
        self.assertTrue(serializer.validated_data['deduct_from_inventory'])
