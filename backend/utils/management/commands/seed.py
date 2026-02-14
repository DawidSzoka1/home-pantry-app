from datetime import date, timedelta
from decimal import Decimal

from django.core.management.base import BaseCommand
from django.db import transaction
from django.contrib.auth import get_user_model
import random

from users.keycloak_global_objects import KEYCLOAK_ADMIN
from inventory.models import Inventory, InventoryItem
from products.models import Allergen, Unit, Product, Nutriments, ProductUnitConversion
from macros.models import UserMacroGoals, FullDayLog, DailyLog
from recipe.models import (
    Recipe, RecipeCategory, RecipeTag, Ingredient, IngredientRecipe,
    UserRecipeInteraction, UserProductPreference,
    UserCategoryPreference, UserTagPreference,
    UserAllergenPreference, UserDietaryProfile
)

User = get_user_model()

SEED_USERNAME = "testuser7"
SEED_EMAIL = "testuser7@example.com"
SEED_PASSWORD = "Test123!"

# ── Realistic product catalog ──────────────────────────────────────────────
# name, brand, quantity_label, nutriments_per_100g, per-unit conversions {unit_abbr: grams}
PRODUCT_CATALOG = [
    {
        'name': 'Mleko 3.2%', 'brand': 'Mlekovita', 'quantity': '1l',
        'nutriments': {
            'calories': 64, 'protein': 3.2, 'fat': 3.2, 'carbohydrates': 4.7,
            'sugar': 4.7, 'saturated_fat': 2.0, 'fiber': 0, 'salt': 0.1,
            'nutriscore_grade': 'b', 'nova_group': 1,
        },
        'conversions': {'szt': 1000, 'op': 1000, 'szkl': 250, 'łyżka': 15, 'łyżeczka': 5, 'l': 1000, 'kg': 1000},
    },
    {
        'name': 'Chleb żytni', 'brand': 'Putka', 'quantity': '500g',
        'nutriments': {
            'calories': 250, 'protein': 8.5, 'fat': 1.2, 'carbohydrates': 49,
            'sugar': 3.0, 'saturated_fat': 0.2, 'fiber': 6.0, 'salt': 1.2,
            'nutriscore_grade': 'a', 'nova_group': 2,
        },
        'conversions': {'szt': 500, 'op': 500, 'plaster': 30, 'kg': 1000},
    },
    {
        'name': 'Jogurt Naturalny', 'brand': 'Zott', 'quantity': '400g',
        'nutriments': {
            'calories': 61, 'protein': 4.0, 'fat': 3.2, 'carbohydrates': 4.5,
            'sugar': 4.5, 'saturated_fat': 2.1, 'fiber': 0, 'salt': 0.13,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'szt': 400, 'op': 400, 'szkl': 200, 'łyżka': 15, 'łyżeczka': 5, 'kg': 1000},
    },
    {
        'name': 'Szynka parmeńska', 'brand': 'Krakus', 'quantity': '100g',
        'nutriments': {
            'calories': 195, 'protein': 26, 'fat': 10, 'carbohydrates': 0.5,
            'sugar': 0, 'saturated_fat': 3.5, 'fiber': 0, 'salt': 5.5,
            'nutriscore_grade': 'd', 'nova_group': 3,
        },
        'conversions': {'szt': 100, 'op': 100, 'plaster': 15, 'kg': 1000},
    },
    {
        'name': 'Ryż biały', 'brand': 'Kupiec', 'quantity': '1kg',
        'nutriments': {
            'calories': 350, 'protein': 7.0, 'fat': 0.6, 'carbohydrates': 78,
            'sugar': 0.1, 'saturated_fat': 0.2, 'fiber': 1.3, 'salt': 0.01,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'op': 1000, 'szkl': 180, 'łyżka': 15, 'łyżeczka': 5, 'kg': 1000},
    },
    {
        'name': 'Jajka', 'brand': 'Ferma', 'quantity': '10 szt',
        'nutriments': {
            'calories': 155, 'protein': 13, 'fat': 11, 'carbohydrates': 1.1,
            'sugar': 1.1, 'saturated_fat': 3.3, 'fiber': 0, 'salt': 0.35,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'szt': 60, 'op': 600, 'kg': 1000},
    },
    {
        'name': 'Masło', 'brand': 'Łaciate', 'quantity': '200g',
        'nutriments': {
            'calories': 735, 'protein': 0.5, 'fat': 82, 'carbohydrates': 0.6,
            'sugar': 0.6, 'saturated_fat': 52, 'fiber': 0, 'salt': 0.03,
            'nutriscore_grade': 'e', 'nova_group': 2,
        },
        'conversions': {'szt': 200, 'op': 200, 'łyżka': 15, 'łyżeczka': 5, 'kg': 1000},
    },
    {
        'name': 'Makaron penne', 'brand': 'Lubella', 'quantity': '500g',
        'nutriments': {
            'calories': 355, 'protein': 12, 'fat': 1.5, 'carbohydrates': 72,
            'sugar': 3.0, 'saturated_fat': 0.3, 'fiber': 3.0, 'salt': 0.01,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'op': 500, 'szkl': 100, 'kg': 1000},
    },
    {
        'name': 'Pierś z kurczaka', 'brand': 'Indykpol', 'quantity': '500g',
        'nutriments': {
            'calories': 110, 'protein': 23, 'fat': 1.2, 'carbohydrates': 0,
            'sugar': 0, 'saturated_fat': 0.3, 'fiber': 0, 'salt': 0.1,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'szt': 200, 'op': 500, 'kg': 1000},
    },
    {
        'name': 'Pomidory', 'brand': 'Biedronka', 'quantity': '1kg',
        'nutriments': {
            'calories': 18, 'protein': 0.9, 'fat': 0.2, 'carbohydrates': 3.9,
            'sugar': 2.6, 'saturated_fat': 0, 'fiber': 1.2, 'salt': 0.01,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'szt': 150, 'kg': 1000},
    },
    {
        'name': 'Cebula', 'brand': 'Polski Ogród', 'quantity': '1kg',
        'nutriments': {
            'calories': 40, 'protein': 1.1, 'fat': 0.1, 'carbohydrates': 9.3,
            'sugar': 4.2, 'saturated_fat': 0, 'fiber': 1.7, 'salt': 0.01,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'szt': 110, 'kg': 1000},
    },
    {
        'name': 'Ser żółty Gouda', 'brand': 'Hochland', 'quantity': '300g',
        'nutriments': {
            'calories': 356, 'protein': 25, 'fat': 27, 'carbohydrates': 2.0,
            'sugar': 0, 'saturated_fat': 17, 'fiber': 0, 'salt': 2.0,
            'nutriscore_grade': 'd', 'nova_group': 3,
        },
        'conversions': {'szt': 300, 'op': 300, 'plaster': 20, 'kg': 1000},
    },
    {
        'name': 'Oliwa z oliwek', 'brand': 'Bertolli', 'quantity': '500ml',
        'nutriments': {
            'calories': 884, 'protein': 0, 'fat': 100, 'carbohydrates': 0,
            'sugar': 0, 'saturated_fat': 14, 'fiber': 0, 'salt': 0,
            'nutriscore_grade': 'c', 'nova_group': 2,
        },
        'conversions': {'op': 500, 'łyżka': 14, 'łyżeczka': 5, 'l': 920, 'kg': 1000},
    },
    {
        'name': 'Mąka pszenna', 'brand': 'Polskapol', 'quantity': '1kg',
        'nutriments': {
            'calories': 340, 'protein': 10, 'fat': 1.0, 'carbohydrates': 72,
            'sugar': 0.3, 'saturated_fat': 0.2, 'fiber': 2.7, 'salt': 0.01,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'op': 1000, 'szkl': 130, 'łyżka': 10, 'łyżeczka': 3, 'kg': 1000},
    },
    {
        'name': 'Banan', 'brand': 'Chiquita', 'quantity': '1 szt',
        'nutriments': {
            'calories': 89, 'protein': 1.1, 'fat': 0.3, 'carbohydrates': 23,
            'sugar': 12, 'saturated_fat': 0.1, 'fiber': 2.6, 'salt': 0,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'szt': 120, 'kg': 1000},
    },
    {
        'name': 'Płatki owsiane', 'brand': 'Melvit', 'quantity': '500g',
        'nutriments': {
            'calories': 375, 'protein': 13, 'fat': 6.5, 'carbohydrates': 60,
            'sugar': 1.0, 'saturated_fat': 1.1, 'fiber': 10, 'salt': 0.01,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'op': 500, 'szkl': 90, 'łyżka': 10, 'łyżeczka': 3, 'kg': 1000},
    },
    {
        'name': 'Czosnek', 'brand': 'Polski Ogród', 'quantity': '1 szt',
        'nutriments': {
            'calories': 149, 'protein': 6.4, 'fat': 0.5, 'carbohydrates': 33,
            'sugar': 1.0, 'saturated_fat': 0.1, 'fiber': 2.1, 'salt': 0.02,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'szt': 40, 'łyżeczka': 3, 'kg': 1000},
    },
    {
        'name': 'Passata pomidorowa', 'brand': 'Mutti', 'quantity': '700g',
        'nutriments': {
            'calories': 26, 'protein': 1.2, 'fat': 0.1, 'carbohydrates': 4.5,
            'sugar': 4.0, 'saturated_fat': 0, 'fiber': 1.0, 'salt': 0.3,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'szt': 700, 'op': 700, 'szkl': 250, 'łyżka': 15, 'kg': 1000},
    },
    {
        'name': 'Śmietana 18%', 'brand': 'Łaciate', 'quantity': '200ml',
        'nutriments': {
            'calories': 182, 'protein': 2.6, 'fat': 18, 'carbohydrates': 3.4,
            'sugar': 3.4, 'saturated_fat': 11, 'fiber': 0, 'salt': 0.08,
            'nutriscore_grade': 'c', 'nova_group': 2,
        },
        'conversions': {'szt': 200, 'op': 200, 'szkl': 200, 'łyżka': 15, 'łyżeczka': 5, 'kg': 1000},
    },
    {
        'name': 'Ziemniaki', 'brand': 'Polski Ogród', 'quantity': '2kg',
        'nutriments': {
            'calories': 77, 'protein': 2.0, 'fat': 0.1, 'carbohydrates': 17,
            'sugar': 0.8, 'saturated_fat': 0, 'fiber': 2.2, 'salt': 0.01,
            'nutriscore_grade': 'a', 'nova_group': 1,
        },
        'conversions': {'szt': 130, 'kg': 1000, 'op': 2000},
    },
]

# ── Realistic recipe definitions ───────────────────────────────────────────
# ingredients: list of (product_name, amount, unit_abbr)
RECIPE_CATALOG = [
    {
        'name': 'Spaghetti Bolognese', 'category': 'lunch', 'difficulty': 'medium',
        'cook_time': 45, 'servings': 4,
        'tags': ['italian', 'comfort-food'],
        'ingredients': [
            ('Makaron penne', 400, 'g'),
            ('Pierś z kurczaka', 300, 'g'),
            ('Passata pomidorowa', 1, 'op'),
            ('Cebula', 1, 'szt'),
            ('Czosnek', 2, 'łyżeczka'),
            ('Oliwa z oliwek', 2, 'łyżka'),
        ],
    },
    {
        'name': 'Jajecznica na maśle', 'category': 'breakfast', 'difficulty': 'easy',
        'cook_time': 10, 'servings': 2,
        'tags': ['quick', 'easy', 'vegetarian', 'high-protein'],
        'ingredients': [
            ('Jajka', 4, 'szt'),
            ('Masło', 1, 'łyżka'),
            ('Chleb żytni', 2, 'plaster'),
        ],
    },
    {
        'name': 'Owsianka z bananem', 'category': 'breakfast', 'difficulty': 'easy',
        'cook_time': 10, 'servings': 1,
        'tags': ['healthy', 'vegetarian', 'quick'],
        'ingredients': [
            ('Płatki owsiane', 1, 'szkl'),
            ('Mleko 3.2%', 1, 'szkl'),
            ('Banan', 1, 'szt'),
        ],
    },
    {
        'name': 'Kurczak Curry', 'category': 'dinner', 'difficulty': 'medium',
        'cook_time': 50, 'servings': 4,
        'tags': ['asian', 'high-protein'],
        'ingredients': [
            ('Pierś z kurczaka', 2, 'szt'),
            ('Ryż biały', 2, 'szkl'),
            ('Cebula', 1, 'szt'),
            ('Czosnek', 1, 'łyżeczka'),
            ('Śmietana 18%', 1, 'op'),
            ('Oliwa z oliwek', 1, 'łyżka'),
        ],
    },
    {
        'name': 'Zupa pomidorowa', 'category': 'soup', 'difficulty': 'easy',
        'cook_time': 40, 'servings': 6,
        'tags': ['polish', 'vegetarian', 'comfort-food'],
        'ingredients': [
            ('Passata pomidorowa', 1, 'op'),
            ('Śmietana 18%', 3, 'łyżka'),
            ('Cebula', 1, 'szt'),
            ('Czosnek', 1, 'łyżeczka'),
            ('Makaron penne', 200, 'g'),
        ],
    },
    {
        'name': 'Sałatka z kurczakiem', 'category': 'salad', 'difficulty': 'easy',
        'cook_time': 20, 'servings': 2,
        'tags': ['healthy', 'quick', 'high-protein'],
        'ingredients': [
            ('Pierś z kurczaka', 1, 'szt'),
            ('Pomidory', 2, 'szt'),
            ('Ser żółty Gouda', 3, 'plaster'),
            ('Oliwa z oliwek', 1, 'łyżka'),
        ],
    },
    {
        'name': 'Placki ziemniaczane', 'category': 'lunch', 'difficulty': 'easy',
        'cook_time': 30, 'servings': 3,
        'tags': ['polish', 'vegetarian', 'budget-friendly'],
        'ingredients': [
            ('Ziemniaki', 6, 'szt'),
            ('Jajka', 2, 'szt'),
            ('Mąka pszenna', 3, 'łyżka'),
            ('Cebula', 1, 'szt'),
            ('Oliwa z oliwek', 3, 'łyżka'),
        ],
    },
    {
        'name': 'Risotto z kurczakiem', 'category': 'dinner', 'difficulty': 'hard',
        'cook_time': 60, 'servings': 4,
        'tags': ['italian'],
        'ingredients': [
            ('Ryż biały', 2, 'szkl'),
            ('Pierś z kurczaka', 1, 'szt'),
            ('Cebula', 1, 'szt'),
            ('Ser żółty Gouda', 5, 'plaster'),
            ('Masło', 2, 'łyżka'),
            ('Czosnek', 2, 'łyżeczka'),
        ],
    },
    {
        'name': 'Naleśniki', 'category': 'breakfast', 'difficulty': 'easy',
        'cook_time': 30, 'servings': 4,
        'tags': ['vegetarian', 'easy'],
        'ingredients': [
            ('Mąka pszenna', 1, 'szkl'),
            ('Mleko 3.2%', 1, 'szkl'),
            ('Jajka', 2, 'szt'),
            ('Masło', 1, 'łyżka'),
        ],
    },
    {
        'name': 'Kanapki z szynką', 'category': 'breakfast', 'difficulty': 'easy',
        'cook_time': 5, 'servings': 2,
        'tags': ['quick', 'easy', 'high-protein'],
        'ingredients': [
            ('Chleb żytni', 4, 'plaster'),
            ('Szynka parmeńska', 4, 'plaster'),
            ('Ser żółty Gouda', 4, 'plaster'),
            ('Masło', 1, 'łyżka'),
        ],
    },
    {
        'name': 'Kotlet z piersi kurczaka', 'category': 'lunch', 'difficulty': 'medium',
        'cook_time': 30, 'servings': 2,
        'tags': ['polish', 'high-protein'],
        'ingredients': [
            ('Pierś z kurczaka', 2, 'szt'),
            ('Jajka', 2, 'szt'),
            ('Mąka pszenna', 3, 'łyżka'),
            ('Oliwa z oliwek', 3, 'łyżka'),
        ],
    },
    {
        'name': 'Makaron z sosem pomidorowym', 'category': 'lunch', 'difficulty': 'easy',
        'cook_time': 25, 'servings': 3,
        'tags': ['italian', 'vegetarian', 'budget-friendly'],
        'ingredients': [
            ('Makaron penne', 1, 'op'),
            ('Passata pomidorowa', 1, 'op'),
            ('Cebula', 1, 'szt'),
            ('Czosnek', 2, 'łyżeczka'),
            ('Oliwa z oliwek', 2, 'łyżka'),
            ('Ser żółty Gouda', 4, 'plaster'),
        ],
    },
    {
        'name': 'Smoothie bananowe', 'category': 'drink', 'difficulty': 'easy',
        'cook_time': 5, 'servings': 1,
        'tags': ['vegetarian', 'healthy', 'quick'],
        'ingredients': [
            ('Banan', 1, 'szt'),
            ('Mleko 3.2%', 1, 'szkl'),
            ('Jogurt Naturalny', 3, 'łyżka'),
            ('Płatki owsiane', 2, 'łyżka'),
        ],
    },
    {
        'name': 'Ziemniaki z kurczakiem', 'category': 'dinner', 'difficulty': 'medium',
        'cook_time': 45, 'servings': 3,
        'tags': ['polish', 'high-protein', 'comfort-food'],
        'ingredients': [
            ('Ziemniaki', 5, 'szt'),
            ('Pierś z kurczaka', 1, 'szt'),
            ('Cebula', 1, 'szt'),
            ('Oliwa z oliwek', 2, 'łyżka'),
            ('Czosnek', 1, 'łyżeczka'),
        ],
    },
    {
        'name': 'Jogurt z płatkami i bananem', 'category': 'snack', 'difficulty': 'easy',
        'cook_time': 5, 'servings': 1,
        'tags': ['healthy', 'quick', 'vegetarian'],
        'ingredients': [
            ('Jogurt Naturalny', 1, 'szkl'),
            ('Płatki owsiane', 3, 'łyżka'),
            ('Banan', 1, 'szt'),
        ],
    },
]

# Realistic amounts per unit for inventory items
_INVENTORY_AMOUNTS = {
    'g': (200, 2000),
    'kg': (0.5, 5),
    'szt': (1, 10),
    'op': (1, 4),
    'l': (0.5, 3),
}

# Which inventory units make sense per product
_PRODUCT_INVENTORY_UNITS = {
    'Mleko 3.2%': ['szt', 'l'],
    'Chleb żytni': ['szt', 'op'],
    'Jogurt Naturalny': ['szt', 'op'],
    'Szynka parmeńska': ['op', 'g'],
    'Ryż biały': ['op', 'kg'],
    'Jajka': ['szt', 'op'],
    'Masło': ['szt', 'op'],
    'Makaron penne': ['op', 'g'],
    'Pierś z kurczaka': ['szt', 'kg', 'g'],
    'Pomidory': ['szt', 'kg'],
    'Cebula': ['szt', 'kg'],
    'Ser żółty Gouda': ['op', 'g'],
    'Oliwa z oliwek': ['szt', 'op'],
    'Mąka pszenna': ['op', 'kg'],
    'Banan': ['szt', 'kg'],
    'Płatki owsiane': ['op', 'g'],
    'Czosnek': ['szt'],
    'Passata pomidorowa': ['szt', 'op'],
    'Śmietana 18%': ['szt', 'op'],
    'Ziemniaki': ['kg', 'szt'],
}


class Command(BaseCommand):
    help = "Seed database with test user and sample data including recommendation system"

    def add_arguments(self, parser):
        parser.add_argument('--username', type=str, default=SEED_USERNAME)
        parser.add_argument('--email', type=str, default=SEED_EMAIL)
        parser.add_argument('--password', type=str, default=SEED_PASSWORD)
        parser.add_argument('--inventories', type=int, default=3)
        parser.add_argument('--recipes', type=int, default=15)
        parser.add_argument('--skip-keycloak', action='store_true')

    def handle(self, *args, **options):
        username = options['username']
        email = options['email']
        password = options['password']
        num_inventories = options['inventories']
        num_recipes = options['recipes']
        skip_keycloak = options['skip_keycloak']

        if User.objects.filter(username=username).exists():
            self.stdout.write(self.style.WARNING(f'User "{username}" already exists. Using existing user.'))
            user = User.objects.get(username=username)
        else:
            user = None

        try:
            with transaction.atomic():
                if not user:
                    user = self._create_user(username, email, password, skip_keycloak)

                self.stdout.write('Creating base units...')
                units = self._create_base_units()
                unit_map = {u.abbreviation: u for u in units}

                self.stdout.write('Creating allergens...')
                allergens = self._create_allergens()

                self.stdout.write('Creating recipe categories...')
                categories = self._create_categories()

                self.stdout.write('Creating recipe tags...')
                tags = self._create_tags()

                self.stdout.write('Creating products with nutriments and unit conversions...')
                products, product_map = self._create_products(unit_map)

                self.stdout.write(f'Creating {num_inventories} inventories with items...')
                self._create_inventories(user, num_inventories, products, product_map)

                self.stdout.write(f'Creating {num_recipes} recipes...')
                recipes = self._create_recipes(
                    user, num_recipes, categories, tags, unit_map, product_map
                )

                self.stdout.write('Recalculating recipe nutrition cache...')
                self._recalculate_recipe_nutrition(recipes)

                self.stdout.write('Creating user dietary profile...')
                self._create_dietary_profile(user)

                self.stdout.write('Creating user preferences...')
                self._create_user_preferences(user, products, categories, tags, allergens)

                self.stdout.write('Creating user interactions...')
                self._create_user_interactions(user, recipes)

                self.stdout.write('Creating macro goals and daily logs...')
                macro_stats = self._create_macros_data(user, products)

                conversions_count = ProductUnitConversion.objects.filter(
                    product__in=products
                ).count()

                self.stdout.write(self.style.SUCCESS(
                    f'\n{"=" * 50}\n'
                    f'Seed completed successfully!\n'
                    f'{"=" * 50}\n'
                    f'Login: {username} / {password}\n'
                    f'{"=" * 50}\n'
                    f'Created:\n'
                    f'  - {len(units)} units\n'
                    f'  - {len(products)} products with nutriments\n'
                    f'  - {conversions_count} unit conversions\n'
                    f'  - {num_inventories} inventories\n'
                    f'  - {InventoryItem.objects.filter(user=user).count()} inventory items\n'
                    f'  - {len(recipes)} recipes\n'
                    f'  - Macro goals + {macro_stats["daily_logs"]} daily logs\n'
                    f'{"=" * 50}'
                ))

        except Exception as e:
            self.stdout.write(self.style.ERROR(f'Seed failed: {str(e)}'))
            raise

    def _create_user(self, username, email, password, skip_keycloak):
        if skip_keycloak:
            self.stdout.write('Creating local user (skipping Keycloak)...')
            return User.objects.create(
                username=username, email=email, keycloak_id=f'local-{username}'
            )
        self.stdout.write('Creating user in Keycloak...')
        try:
            keycloak_id = KEYCLOAK_ADMIN.create_user(username, password, email)
            self.stdout.write('Creating local user...')
            return User.objects.create(
                username=username, email=email, keycloak_id=keycloak_id
            )
        except Exception as e:
            self.stdout.write(self.style.WARNING(f'Keycloak error: {e}. Using local user.'))
            return User.objects.create(
                username=username, email=email, keycloak_id=f'local-{username}'
            )

    def _create_base_units(self):
        units_data = [
            ('Gram', 'g', True),
            ('Kilogram', 'kg', False),
            ('Sztuka', 'szt', False),
            ('Mililitr', 'ml', True),
            ('Litr', 'l', False),
            ('Opakowanie', 'op', False),
            ('Łyżka', 'łyżka', False),
            ('Łyżeczka', 'łyżeczka', False),
            ('Szklanka', 'szkl', False),
            ('Plaster', 'plaster', False),
        ]
        units = []
        for name, abbr, is_base in units_data:
            unit, _ = Unit.objects.get_or_create(
                name=name, defaults={'abbreviation': abbr, 'is_base_unit': is_base}
            )
            units.append(unit)
        return units

    def _create_allergens(self):
        allergens_data = [
            ('en:gluten', 'Gluten'), ('en:milk', 'Milk'), ('en:eggs', 'Eggs'),
            ('en:nuts', 'Nuts'), ('en:peanuts', 'Peanuts'), ('en:sesame-seeds', 'Sesame'),
            ('en:soybeans', 'Soy'), ('en:fish', 'Fish'), ('en:crustaceans', 'Crustaceans'),
            ('en:celery', 'Celery'), ('en:mustard', 'Mustard'), ('en:sulphites', 'Sulphites'),
        ]
        allergens = []
        for code, name in allergens_data:
            allergen, _ = Allergen.objects.get_or_create(code=code, defaults={'name': name})
            allergens.append(allergen)
        return allergens

    def _create_categories(self):
        categories_data = [
            ('breakfast', 'Śniadanie', 'breakfast_dining'),
            ('lunch', 'Obiad', 'lunch_dining'),
            ('dinner', 'Kolacja', 'dinner_dining'),
            ('dessert', 'Deser', 'cake'),
            ('snack', 'Przekąska', 'cookie'),
            ('drink', 'Napój', 'local_cafe'),
            ('soup', 'Zupa', 'soup_kitchen'),
            ('salad', 'Sałatka', 'eco'),
        ]
        categories = []
        for name, name_pl, icon in categories_data:
            cat, _ = RecipeCategory.objects.get_or_create(
                name=name, defaults={'name_pl': name_pl, 'icon': icon}
            )
            categories.append(cat)
        return categories

    def _create_tags(self):
        tags_data = [
            ('vegetarian', 'Wegetariański'), ('vegan', 'Wegański'),
            ('gluten-free', 'Bezglutenowe'), ('dairy-free', 'Bez laktozy'),
            ('quick', 'Szybki'), ('easy', 'Łatwy'), ('healthy', 'Zdrowy'),
            ('comfort-food', 'Comfort food'), ('italian', 'Włoski'),
            ('polish', 'Polski'), ('asian', 'Azjatycki'), ('mexican', 'Meksykański'),
            ('high-protein', 'Wysokobiałkowy'), ('low-carb', 'Niskowęglowodanowy'),
            ('budget-friendly', 'Tani'),
        ]
        tags = []
        for name, name_pl in tags_data:
            tag, _ = RecipeTag.objects.get_or_create(name=name, defaults={'name_pl': name_pl})
            tags.append(tag)
        return tags

    def _create_products(self, unit_map):
        """Create products with realistic nutriments and unit conversions."""
        products = []
        product_map = {}  # name -> Product

        for pdata in PRODUCT_CATALOG:
            # Handle possible duplicates from old seeds
            existing = Product.objects.filter(name=pdata['name'], brand=pdata['brand']).first()
            if existing:
                product = existing
            else:
                product = Product.objects.create(
                    name=pdata['name'],
                    brand=pdata['brand'],
                    barcode=str(random.randint(1000000000000, 9999999999999)),
                    quantity=pdata['quantity'],
                    servingSize=Decimal('100'),
                    servingSize_unit='g',
                )

            # Nutriments
            n = pdata['nutriments']
            Nutriments.objects.get_or_create(
                product=product,
                defaults={
                    'calories': n['calories'],
                    'protein': n['protein'],
                    'fat': n['fat'],
                    'carbohydrates': n['carbohydrates'],
                    'sugar': n.get('sugar', 0),
                    'saturated_fat': n.get('saturated_fat', 0),
                    'fiber': n.get('fiber', 0),
                    'salt': n.get('salt', 0),
                    'nutriscore_grade': n.get('nutriscore_grade'),
                    'nova_group': n.get('nova_group'),
                }
            )

            # Unit conversions
            for unit_abbr, weight_grams in pdata.get('conversions', {}).items():
                unit = unit_map.get(unit_abbr)
                if unit:
                    ProductUnitConversion.objects.get_or_create(
                        product=product,
                        unit=unit,
                        defaults={'weight': Decimal(str(weight_grams))}
                    )

            products.append(product)
            product_map[pdata['name']] = product

        return products, product_map

    def _create_inventories(self, user, num_inventories, products, product_map):
        """Create inventories with realistic items."""
        inventory_names = ['Lodówka', 'Spiżarnia', 'Zamrażarka', 'Szafka kuchenna']
        today = date.today()

        for i in range(num_inventories):
            name = inventory_names[i] if i < len(inventory_names) else f'Magazyn {i + 1}'
            inventory, _ = Inventory.objects.get_or_create(
                user=user, name=name,
                defaults={'description': '', 'icon_name': ['kitchen', 'fridge', 'shelf', 'cabinet'][i % 4]}
            )

            # Each inventory gets a subset of products
            inv_products = random.sample(products, k=min(len(products), random.randint(5, 10)))

            for product in inv_products:
                # Skip if already in this inventory
                if InventoryItem.objects.filter(user=user, product=product, inventory=inventory).exists():
                    continue

                units_for_product = _PRODUCT_INVENTORY_UNITS.get(product.name, ['g', 'szt'])
                chosen_unit = random.choice(units_for_product)
                lo, hi = _INVENTORY_AMOUNTS.get(chosen_unit, (1, 10))
                qty = round(random.uniform(lo, hi), 2)

                exp_offset = random.randint(3, 60)
                InventoryItem.objects.create(
                    inventory=inventory,
                    product=product,
                    user=user,
                    quantity=qty,
                    unit_of_measure=chosen_unit,
                    expiration_date=today + timedelta(days=exp_offset),
                )

    def _create_recipes(self, user, num_recipes, categories, tags, unit_map, product_map):
        """Create recipes with realistic ingredient amounts."""
        cat_map = {c.name: c for c in categories}
        tag_map = {t.name: t for t in tags}
        recipes = []

        for i in range(num_recipes):
            rdata = RECIPE_CATALOG[i % len(RECIPE_CATALOG)]
            name = rdata['name']
            if i >= len(RECIPE_CATALOG):
                name = f"{name} #{i // len(RECIPE_CATALOG) + 1}"

            recipe = Recipe.objects.create(
                name=name,
                description=f'Pyszny przepis na {name.lower()}. Idealny na każdą okazję.',
                cook_time_minutes=rdata['cook_time'],
                servings=rdata['servings'],
                created_by=user,
                is_public=True,
                difficulty=rdata['difficulty'],
                category=cat_map.get(rdata['category']),
            )

            for tag_name in rdata.get('tags', []):
                tag = tag_map.get(tag_name)
                if tag:
                    recipe.tags.add(tag)

            for prod_name, amount, unit_abbr in rdata['ingredients']:
                product = product_map.get(prod_name)
                if not product:
                    continue

                unit = unit_map.get(unit_abbr)
                ingredient = Ingredient.objects.create(
                    amount=Decimal(str(amount)),
                    unit=unit,
                    product=product,
                )
                IngredientRecipe.objects.create(
                    recipe=recipe,
                    ingredient=ingredient,
                    instructions='',
                )

            recipes.append(recipe)

        return recipes

    def _recalculate_recipe_nutrition(self, recipes):
        """Recalculate cached nutrition totals for all recipes."""
        from recipe.nutrition_service import update_recipe_cached_totals
        for recipe in recipes:
            update_recipe_cached_totals(recipe)

    def _create_dietary_profile(self, user):
        UserDietaryProfile.objects.get_or_create(
            user=user,
            defaults={
                'is_vegetarian': False, 'is_vegan': False,
                'is_gluten_free': False, 'is_dairy_free': False,
                'is_low_carb': False, 'is_high_protein': True,
                'preferred_cook_time_max': 60,
                'preferred_difficulty': 'medium',
                'target_calories_min': 400,
                'target_calories_max': 700,
            }
        )

    def _create_user_preferences(self, user, products, categories, tags, allergens):
        liked = random.sample(products, k=min(len(products) // 3, 7))
        for product in liked:
            UserProductPreference.objects.get_or_create(
                user=user, product=product, defaults={'preference': 'like'}
            )

        remaining = [p for p in products if p not in liked]
        if remaining:
            disliked = random.sample(remaining, k=min(len(remaining) // 5, 2))
            for product in disliked:
                UserProductPreference.objects.get_or_create(
                    user=user, product=product, defaults={'preference': 'dislike'}
                )

        cat_weights = {'lunch': 1.5, 'dinner': 1.4, 'breakfast': 1.2, 'dessert': 0.8, 'snack': 0.9}
        for category in categories:
            weight = cat_weights.get(category.name, 1.0)
            UserCategoryPreference.objects.get_or_create(
                user=user, category=category, defaults={'weight': weight}
            )

        tag_weights = {
            'quick': 1.4, 'easy': 1.3, 'healthy': 1.5,
            'high-protein': 1.4, 'polish': 1.2, 'comfort-food': 1.1,
        }
        for tag in tags:
            if tag.name in tag_weights:
                UserTagPreference.objects.get_or_create(
                    user=user, tag=tag, defaults={'weight': tag_weights[tag.name]}
                )

        peanut = next((a for a in allergens if a.code == 'en:peanuts'), None)
        if peanut:
            UserAllergenPreference.objects.get_or_create(user=user, allergen=peanut)

    def _create_user_interactions(self, user, recipes):
        if not recipes:
            return

        liked = random.sample(recipes, k=min(len(recipes) // 3, 5))
        for recipe in liked:
            UserRecipeInteraction.objects.get_or_create(
                user=user, recipe=recipe, interaction_type='like',
                defaults={'rating': random.choice([4, 5])}
            )

        cooked = random.sample(recipes, k=min(len(recipes) // 4, 3))
        for recipe in cooked:
            UserRecipeInteraction.objects.get_or_create(
                user=user, recipe=recipe, interaction_type='cook',
                defaults={'rating': random.choice([3, 4, 5])}
            )

        rest = [r for r in recipes if r not in liked and r not in cooked]
        if rest:
            saved = random.sample(rest, k=min(len(rest) // 3, 3))
            for recipe in saved:
                UserRecipeInteraction.objects.get_or_create(
                    user=user, recipe=recipe, interaction_type='save'
                )

        not_liked = [r for r in recipes if r not in liked and r not in cooked]
        if not_liked:
            disliked = random.sample(not_liked, k=min(len(not_liked), 2))
            for recipe in disliked:
                UserRecipeInteraction.objects.get_or_create(
                    user=user, recipe=recipe, interaction_type='dislike'
                )

    def _create_macros_data(self, user, products):
        goals, _ = UserMacroGoals.objects.get_or_create(
            user=user,
            defaults={
                'calorie_goal': 2200, 'protein_goal': 120,
                'fat_goal': 70, 'carbohydrate_goal': 280,
            }
        )

        products_with_nutri = list(
            Product.objects.filter(
                id__in=[p.id for p in products], nutriments__isnull=False
            )[:15]
        )
        if not products_with_nutri:
            return {
                'calorie_goal': goals.calorie_goal, 'protein_goal': goals.protein_goal,
                'fat_goal': goals.fat_goal, 'carbohydrate_goal': goals.carbohydrate_goal,
                'full_day_logs': 0, 'daily_logs': 0,
            }

        today = date.today()
        total_daily_logs = 0
        meal_types = ['breakfast', 'lunch', 'dinner', 'snack']

        for day_offset in range(14):
            log_date = today - timedelta(days=day_offset)
            full_day_log, created = FullDayLog.objects.get_or_create(
                user=user, date=log_date,
            )
            if not created:
                continue

            for meal_type in meal_types:
                if meal_type == 'snack' and random.random() < 0.4:
                    continue
                entries = 1 if meal_type == 'snack' else random.randint(1, 2)
                for _ in range(entries):
                    product = random.choice(products_with_nutri)
                    amount = round(random.uniform(50, 400), 1)
                    DailyLog.objects.create(
                        user=user, product=product,
                        amount_consumed=amount, meal_type=meal_type,
                        full_day_log=full_day_log,
                    )
                    total_daily_logs += 1

        return {
            'calorie_goal': goals.calorie_goal, 'protein_goal': goals.protein_goal,
            'fat_goal': goals.fat_goal, 'carbohydrate_goal': goals.carbohydrate_goal,
            'full_day_logs': 14, 'daily_logs': total_daily_logs,
        }
