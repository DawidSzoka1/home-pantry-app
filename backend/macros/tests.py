from decimal import Decimal
from unittest.mock import patch
from django.test import TestCase
from django.urls import reverse
from rest_framework.test import APITestCase, APIClient
from rest_framework import status

from users.models import User
from products.models import Product, Nutriments
from macros.models import UserMacroGoals, DailyLog, FullDayLog


class MockUser:
    """Helper to mock user authentication"""
    pass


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
        """Test creating a new daily log"""
        data = {
            'product': self.product.id,
            'amount_consumed': '200',
            'meal_type': 'lunch',
            'full_day_log': self.full_day_log.id
        }
        response = self.client.post('/macros/daily-logs/', data, format='json')
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)
        self.assertEqual(DailyLog.objects.count(), 2)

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
        # Create another full day log for a different date
        full_day_log2 = FullDayLog.objects.create(
            user=self.user,
            date='2024-01-16'
        )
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
