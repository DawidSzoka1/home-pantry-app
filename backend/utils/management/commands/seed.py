from django.core.management.base import BaseCommand
from django.db import transaction
from django.contrib.auth import get_user_model

from users.keycloak_global_objects import KEYCLOAK_ADMIN
from inventory.factories import InventoryFactory, InventoryItemFactory
from products.factories import (
    ProductFactory, NutrimentsFactory, AllergenFactory, UnitFactory
)
from recipe.factories import RecipeFactory, IngredientFactory, IngredientRecipeFactory

User = get_user_model()

# Default seed user credentials
SEED_USERNAME = "testuser7"
SEED_EMAIL = "testuser7@example.com"
SEED_PASSWORD = "Test123!"


class Command(BaseCommand):
    help = "Seed database with test user and sample data"

    def add_arguments(self, parser):
        parser.add_argument(
            '--username',
            type=str,
            default=SEED_USERNAME,
            help=f'Username for seed user (default: {SEED_USERNAME})'
        )
        parser.add_argument(
            '--email',
            type=str,
            default=SEED_EMAIL,
            help=f'Email for seed user (default: {SEED_EMAIL})'
        )
        parser.add_argument(
            '--password',
            type=str,
            default=SEED_PASSWORD,
            help=f'Password for seed user (default: {SEED_PASSWORD})'
        )
        parser.add_argument(
            '--inventories',
            type=int,
            default=3,
            help='Number of inventories to create (default: 3)'
        )
        parser.add_argument(
            '--items-per-inventory',
            type=int,
            default=5,
            help='Number of items per inventory (default: 5)'
        )
        parser.add_argument(
            '--recipes',
            type=int,
            default=5,
            help='Number of recipes to create (default: 5)'
        )

    def handle(self, *args, **options):
        username = options['username']
        email = options['email']
        password = options['password']
        num_inventories = options['inventories']
        items_per_inventory = options['items_per_inventory']
        num_recipes = options['recipes']

        # Check if user already exists
        if User.objects.filter(username=username).exists():
            self.stdout.write(
                self.style.WARNING(f'User "{username}" already exists. Skipping seed.')
            )
            return

        try:
            with transaction.atomic():
                self.stdout.write('Creating user in Keycloak...')
                try:
                    keycloak_id = KEYCLOAK_ADMIN.create_user(username, password, email)
                    self.stdout.write('Creating local user...')
                    user = User.objects.create(
                        username=username,
                        email=email,
                        keycloak_id=keycloak_id
                    )
                except:
                    user = User.objects.filter(username=username).first()


                self.stdout.write('Creating base units...')
                self._create_base_units()

                self.stdout.write('Creating allergens...')
                self._create_allergens()

                self.stdout.write(f'Creating {num_inventories} inventories with {items_per_inventory} items each...')
                self._create_inventories(user, num_inventories, items_per_inventory)

                self.stdout.write(f'Creating {num_recipes} recipes...')
                self._create_recipes(user, num_recipes)

                self.stdout.write(self.style.SUCCESS(
                    f'\nSeed completed successfully!\n'
                    f'Login credentials:\n'
                    f'  Username: {username}\n'
                    f'  Password: {password}\n'
                    f'  Email: {email}'
                ))

        except Exception as e:
            self.stdout.write(
                self.style.ERROR(f'Seed failed: {str(e)}')
            )
            raise

    def _create_base_units(self):
        """Create base measurement units."""
        units_data = [
            ('Gram', 'g', True),
            ('Kilogram', 'kg', False),
            ('Sztuka', 'szt', False),
            ('Mililitr', 'ml', True),
            ('Litr', 'l', False),
            ('Opakowanie', 'op', False),
            ('Łyżka', 'łyżka', False),
            ('Łyżeczka', 'łyżeczka', False),
        ]
        for name, abbr, is_base in units_data:
            UnitFactory(name=name, abbreviation=abbr, is_base_unit=is_base)

    def _create_allergens(self):
        """Create common allergens."""
        allergens_data = [
            ('en:gluten', 'Gluten'),
            ('en:milk', 'Milk'),
            ('en:eggs', 'Eggs'),
            ('en:nuts', 'Nuts'),
            ('en:peanuts', 'Peanuts'),
            ('en:sesame-seeds', 'Sesame'),
            ('en:soybeans', 'Soy'),
            ('en:fish', 'Fish'),
        ]
        for code, name in allergens_data:
            AllergenFactory(code=code, name=name)

    def _create_inventories(self, user, num_inventories, items_per_inventory):
        """Create inventories with items for the user."""
        inventory_names = ['Lodówka', 'Spiżarnia', 'Zamrażarka', 'Szafka kuchenna', 'Piwnica']

        for i in range(num_inventories):
            name = inventory_names[i] if i < len(inventory_names) else f'Magazyn {i + 1}'
            inventory = InventoryFactory(user=user, name=name)

            for _ in range(items_per_inventory):
                product = ProductFactory()
                NutrimentsFactory(product=product)
                InventoryItemFactory(
                    inventory=inventory,
                    product=product,
                    user=user
                )

    def _create_recipes(self, user, num_recipes):
        """Create recipes with ingredients for the user."""
        for i in range(num_recipes):
            recipe = RecipeFactory(created_by=user, is_public=True)

            # Add 3-6 ingredients per recipe
            num_ingredients = 3 + (i % 4)
            for _ in range(num_ingredients):
                product = ProductFactory()
                NutrimentsFactory(product=product)
                ingredient = IngredientFactory(product=product)
                IngredientRecipeFactory(recipe=recipe, ingredient=ingredient)
