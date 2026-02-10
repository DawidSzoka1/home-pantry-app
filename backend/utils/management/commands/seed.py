from datetime import date, timedelta

from django.core.management.base import BaseCommand
from django.db import transaction
from django.contrib.auth import get_user_model
import random

from users.keycloak_global_objects import KEYCLOAK_ADMIN
from inventory.factories import InventoryFactory, InventoryItemFactory
from inventory.models import InventoryItem
from products.factories import (
    ProductFactory, NutrimentsFactory, AllergenFactory, UnitFactory
)
from products.models import Allergen, Unit, Product
from macros.models import UserMacroGoals, FullDayLog, DailyLog
from recipe.factories import (
    RecipeFactory, IngredientFactory, IngredientRecipeFactory,
    RecipeCategoryFactory, RecipeTagFactory,
    UserRecipeInteractionFactory, UserProductPreferenceFactory,
    UserCategoryPreferenceFactory, UserTagPreferenceFactory,
    UserDietaryProfileFactory
)
from recipe.models import (
    Recipe, RecipeCategory, RecipeTag,
    UserRecipeInteraction, UserProductPreference,
    UserCategoryPreference, UserTagPreference,
    UserAllergenPreference, UserDietaryProfile
)

User = get_user_model()

# Default seed user credentials
SEED_USERNAME = "testuser7"
SEED_EMAIL = "testuser7@example.com"
SEED_PASSWORD = "Test123!"


class Command(BaseCommand):
    help = "Seed database with test user and sample data including recommendation system"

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
            default=15,
            help='Number of recipes to create (default: 15)'
        )
        parser.add_argument(
            '--skip-keycloak',
            action='store_true',
            help='Skip Keycloak user creation (for testing without Keycloak)'
        )

    def handle(self, *args, **options):
        username = options['username']
        email = options['email']
        password = options['password']
        num_inventories = options['inventories']
        items_per_inventory = options['items_per_inventory']
        num_recipes = options['recipes']
        skip_keycloak = options['skip_keycloak']

        # Check if user already exists
        if User.objects.filter(username=username).exists():
            self.stdout.write(
                self.style.WARNING(f'User "{username}" already exists. Using existing user.')
            )
            user = User.objects.get(username=username)
        else:
            user = None

        try:
            with transaction.atomic():
                if not user:
                    if skip_keycloak:
                        self.stdout.write('Creating local user (skipping Keycloak)...')
                        user = User.objects.create(
                            username=username,
                            email=email,
                            keycloak_id=f'local-{username}'
                        )
                    else:
                        self.stdout.write('Creating user in Keycloak...')
                        try:
                            keycloak_id = KEYCLOAK_ADMIN.create_user(username, password, email)
                            self.stdout.write('Creating local user...')
                            user = User.objects.create(
                                username=username,
                                email=email,
                                keycloak_id=keycloak_id
                            )
                        except Exception as e:
                            self.stdout.write(self.style.WARNING(f'Keycloak error: {e}. Using local user.'))
                            user = User.objects.create(
                                username=username,
                                email=email,
                                keycloak_id=f'local-{username}'
                            )

                self.stdout.write('Creating base units...')
                units = self._create_base_units()

                self.stdout.write('Creating allergens...')
                allergens = self._create_allergens()

                self.stdout.write('Creating recipe categories...')
                categories = self._create_categories()

                self.stdout.write('Creating recipe tags...')
                tags = self._create_tags()

                self.stdout.write(f'Creating {num_inventories} inventories with {items_per_inventory} items each...')
                products = self._create_inventories(user, num_inventories, items_per_inventory)

                self.stdout.write(f'Creating {num_recipes} recipes...')
                recipes = self._create_recipes(user, num_recipes, categories, tags, units, products)

                self.stdout.write('Creating user dietary profile...')
                self._create_dietary_profile(user)

                self.stdout.write('Creating user preferences...')
                self._create_user_preferences(user, products, categories, tags, allergens)

                self.stdout.write('Creating user interactions...')
                self._create_user_interactions(user, recipes)

                self.stdout.write('Creating shared inventory items (same product in multiple inventories)...')
                shared_count = self._create_shared_inventory_items(user, products)

                self.stdout.write('Creating macro goals and daily logs...')
                macro_stats = self._create_macros_data(user, products)

                self.stdout.write(self.style.SUCCESS(
                    f'\n{"="*50}\n'
                    f'Seed completed successfully!\n'
                    f'{"="*50}\n'
                    f'Login credentials:\n'
                    f'  Username: {username}\n'
                    f'  Password: {password}\n'
                    f'  Email: {email}\n'
                    f'{"="*50}\n'
                    f'Created:\n'
                    f'  - {len(units)} units\n'
                    f'  - {len(allergens)} allergens\n'
                    f'  - {len(categories)} recipe categories\n'
                    f'  - {len(tags)} recipe tags\n'
                    f'  - {num_inventories} inventories\n'
                    f'  - {len(products)} products\n'
                    f'  - {shared_count} shared inventory items\n'
                    f'  - {len(recipes)} recipes\n'
                    f'  - User dietary profile\n'
                    f'  - User preferences (products, categories, tags)\n'
                    f'  - User recipe interactions\n'
                    f'  - Macro goals (cal: {macro_stats["calorie_goal"]}, '
                    f'prot: {macro_stats["protein_goal"]}g, '
                    f'fat: {macro_stats["fat_goal"]}g, '
                    f'carb: {macro_stats["carbohydrate_goal"]}g)\n'
                    f'  - {macro_stats["full_day_logs"]} full day logs\n'
                    f'  - {macro_stats["daily_logs"]} daily logs\n'
                    f'{"="*50}'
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
            ('Szklanka', 'szkl', False),
            ('Plaster', 'plaster', False),
        ]
        units = []
        for name, abbr, is_base in units_data:
            unit, _ = Unit.objects.get_or_create(
                name=name,
                defaults={'abbreviation': abbr, 'is_base_unit': is_base}
            )
            units.append(unit)
        return units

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
            ('en:crustaceans', 'Crustaceans'),
            ('en:celery', 'Celery'),
            ('en:mustard', 'Mustard'),
            ('en:sulphites', 'Sulphites'),
        ]
        allergens = []
        for code, name in allergens_data:
            allergen, _ = Allergen.objects.get_or_create(code=code, defaults={'name': name})
            allergens.append(allergen)
        return allergens

    def _create_categories(self):
        """Create recipe categories."""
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
            category, _ = RecipeCategory.objects.get_or_create(
                name=name,
                defaults={'name_pl': name_pl, 'icon': icon}
            )
            categories.append(category)
        return categories

    def _create_tags(self):
        """Create recipe tags."""
        tags_data = [
            ('vegetarian', 'Wegetariański'),
            ('vegan', 'Wegański'),
            ('gluten-free', 'Bezglutenowe'),
            ('dairy-free', 'Bez laktozy'),
            ('quick', 'Szybki'),
            ('easy', 'Łatwy'),
            ('healthy', 'Zdrowy'),
            ('comfort-food', 'Comfort food'),
            ('italian', 'Włoski'),
            ('polish', 'Polski'),
            ('asian', 'Azjatycki'),
            ('mexican', 'Meksykański'),
            ('high-protein', 'Wysokobiałkowy'),
            ('low-carb', 'Niskowęglowodanowy'),
            ('budget-friendly', 'Tani'),
        ]
        tags = []
        for name, name_pl in tags_data:
            tag, _ = RecipeTag.objects.get_or_create(
                name=name,
                defaults={'name_pl': name_pl}
            )
            tags.append(tag)
        return tags

    def _create_inventories(self, user, num_inventories, items_per_inventory):
        """Create inventories with items for the user."""
        inventory_names = ['Lodówka', 'Spiżarnia', 'Zamrażarka', 'Szafka kuchenna', 'Piwnica']
        products = []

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
                products.append(product)

        return products

    def _create_recipes(self, user, num_recipes, categories, tags, units, products):
        """Create recipes with ingredients for the user."""
        recipe_data = [
            ('Spaghetti Bolognese', 'lunch', ['italian', 'comfort-food'], 'medium', 45),
            ('Sałatka Cezar', 'dinner', ['healthy', 'quick'], 'easy', 20),
            ('Zupa Pomidorowa', 'lunch', ['polish', 'vegetarian', 'comfort-food'], 'easy', 40),
            ('Naleśniki', 'breakfast', ['vegetarian', 'easy'], 'easy', 30),
            ('Kurczak Curry', 'dinner', ['asian', 'high-protein'], 'medium', 50),
            ('Risotto z grzybami', 'dinner', ['italian', 'vegetarian'], 'hard', 60),
            ('Pierogi ruskie', 'lunch', ['polish', 'vegetarian', 'comfort-food'], 'hard', 90),
            ('Kotlet schabowy', 'lunch', ['polish', 'high-protein'], 'medium', 40),
            ('Lasagne', 'dinner', ['italian', 'comfort-food'], 'hard', 75),
            ('Gulasz węgierski', 'lunch', ['comfort-food', 'high-protein'], 'medium', 90),
            ('Pad Thai', 'dinner', ['asian', 'quick'], 'medium', 35),
            ('Tacos z kurczakiem', 'dinner', ['mexican', 'quick', 'high-protein'], 'easy', 25),
            ('Placki ziemniaczane', 'lunch', ['polish', 'vegetarian', 'budget-friendly'], 'easy', 30),
            ('Jajecznica', 'breakfast', ['quick', 'easy', 'vegetarian', 'high-protein'], 'easy', 10),
            ('Owsianka z owocami', 'breakfast', ['healthy', 'vegetarian', 'quick'], 'easy', 10),
            ('Smoothie Bowl', 'breakfast', ['vegan', 'healthy', 'quick'], 'easy', 10),
            ('Sałatka grecka', 'lunch', ['vegetarian', 'healthy', 'quick'], 'easy', 15),
            ('Zupa krem z dyni', 'lunch', ['vegan', 'healthy', 'comfort-food'], 'easy', 40),
            ('Burger domowy', 'dinner', ['comfort-food', 'high-protein'], 'medium', 35),
            ('Pizza Margherita', 'dinner', ['italian', 'vegetarian'], 'medium', 60),
        ]

        recipes = []
        tag_dict = {t.name: t for t in tags}
        cat_dict = {c.name: c for c in categories}

        for i in range(num_recipes):
            idx = i % len(recipe_data)
            name, cat_name, tag_names, difficulty, cook_time = recipe_data[idx]

            # Make name unique if we have more recipes than data
            if i >= len(recipe_data):
                name = f"{name} #{i // len(recipe_data) + 1}"

            recipe = RecipeFactory(
                created_by=user,
                is_public=True,
                name=name,
                category=cat_dict.get(cat_name),
                difficulty=difficulty,
                cook_time_minutes=cook_time
            )

            # Add tags
            for tag_name in tag_names:
                if tag_name in tag_dict:
                    recipe.tags.add(tag_dict[tag_name])

            # Add 3-6 ingredients per recipe
            num_ingredients = 3 + (i % 4)
            used_products = set()

            for j in range(num_ingredients):
                # Use existing products or create new ones
                if products and random.random() > 0.3:
                    available = [p for p in products if p.id not in used_products]
                    if available:
                        product = random.choice(available)
                    else:
                        product = ProductFactory()
                        NutrimentsFactory(product=product)
                else:
                    product = ProductFactory()
                    NutrimentsFactory(product=product)

                used_products.add(product.id)

                # Create ingredient with unit
                unit = random.choice(units) if units else None
                ingredient = IngredientFactory(product=product, unit=unit)
                IngredientRecipeFactory(recipe=recipe, ingredient=ingredient)

            recipes.append(recipe)

        return recipes

    def _create_dietary_profile(self, user):
        """Create dietary profile for the user."""
        profile, created = UserDietaryProfile.objects.get_or_create(
            user=user,
            defaults={
                'is_vegetarian': False,
                'is_vegan': False,
                'is_gluten_free': False,
                'is_dairy_free': False,
                'is_low_carb': False,
                'is_high_protein': True,
                'preferred_cook_time_max': 60,
                'preferred_difficulty': 'medium',
                'target_calories_min': 400,
                'target_calories_max': 700
            }
        )
        return profile

    def _create_user_preferences(self, user, products, categories, tags, allergens):
        """Create user preferences for products, categories, tags, and allergens."""
        # Product preferences (like some, dislike some)
        if products:
            # Like 40% of products
            liked_products = random.sample(products, k=min(len(products) // 3, 5))
            for product in liked_products:
                UserProductPreference.objects.get_or_create(
                    user=user,
                    product=product,
                    defaults={'preference': 'like'}
                )

            # Dislike 10% of products
            remaining = [p for p in products if p not in liked_products]
            if remaining:
                disliked_products = random.sample(remaining, k=min(len(remaining) // 5, 2))
                for product in disliked_products:
                    UserProductPreference.objects.get_or_create(
                        user=user,
                        product=product,
                        defaults={'preference': 'dislike'}
                    )

        # Category preferences
        category_weights = {
            'lunch': 1.5,
            'dinner': 1.4,
            'breakfast': 1.2,
            'dessert': 0.8,
            'snack': 0.9,
        }
        for category in categories:
            weight = category_weights.get(category.name, 1.0)
            UserCategoryPreference.objects.get_or_create(
                user=user,
                category=category,
                defaults={'weight': weight}
            )

        # Tag preferences
        tag_weights = {
            'quick': 1.4,
            'easy': 1.3,
            'healthy': 1.5,
            'high-protein': 1.4,
            'polish': 1.2,
            'comfort-food': 1.1,
        }
        for tag in tags:
            if tag.name in tag_weights:
                UserTagPreference.objects.get_or_create(
                    user=user,
                    tag=tag,
                    defaults={'weight': tag_weights[tag.name]}
                )

        # Allergen preferences (avoid some allergens)
        # By default, let's say user is allergic to peanuts
        peanut_allergen = next((a for a in allergens if a.code == 'en:peanuts'), None)
        if peanut_allergen:
            UserAllergenPreference.objects.get_or_create(
                user=user,
                allergen=peanut_allergen
            )

    def _create_user_interactions(self, user, recipes):
        """Create user interactions with recipes (likes, views, cooks)."""
        if not recipes:
            return

        # Like 30% of recipes
        liked = random.sample(recipes, k=min(len(recipes) // 3, 5))
        for recipe in liked:
            UserRecipeInteraction.objects.get_or_create(
                user=user,
                recipe=recipe,
                interaction_type='like',
                defaults={'rating': random.choice([4, 5])}
            )

        # Mark some as cooked
        cooked = random.sample(recipes, k=min(len(recipes) // 4, 3))
        for recipe in cooked:
            UserRecipeInteraction.objects.get_or_create(
                user=user,
                recipe=recipe,
                interaction_type='cook',
                defaults={'rating': random.choice([3, 4, 5])}
            )

        # Save some recipes
        remaining = [r for r in recipes if r not in liked and r not in cooked]
        if remaining:
            saved = random.sample(remaining, k=min(len(remaining) // 3, 3))
            for recipe in saved:
                UserRecipeInteraction.objects.get_or_create(
                    user=user,
                    recipe=recipe,
                    interaction_type='save'
                )

        # Dislike 1-2 recipes
        not_liked = [r for r in recipes if r not in liked and r not in cooked]
        if not_liked:
            disliked = random.sample(not_liked, k=min(len(not_liked), 2))
            for recipe in disliked:
                UserRecipeInteraction.objects.get_or_create(
                    user=user,
                    recipe=recipe,
                    interaction_type='dislike'
                )

    def _create_shared_inventory_items(self, user, products):
        """Create the same product in multiple inventories with different dates."""
        from inventory.models import Inventory

        inventories = list(Inventory.objects.filter(user=user))
        if len(inventories) < 2 or len(products) < 3:
            return 0

        # Pick 3 products to share across inventories
        shared_products = random.sample(products, k=min(3, len(products)))
        created = 0
        today = date.today()

        for product in shared_products:
            for inv in inventories:
                # Skip if this product already exists in this inventory
                if InventoryItem.objects.filter(
                    user=user, product=product, inventory=inv
                ).exists():
                    continue

                days_ago = random.randint(1, 90)
                exp_offset = random.randint(7, 180)

                InventoryItem.objects.create(
                    inventory=inv,
                    product=product,
                    user=user,
                    quantity=round(random.uniform(1, 15), 2),
                    unit_of_measure=random.choice(['szt', 'kg', 'opakowanie', 'g']),
                    expiration_date=today + timedelta(days=exp_offset),
                )
                # Override auto_now_add created_at
                item = InventoryItem.objects.filter(
                    user=user, product=product, inventory=inv
                ).last()
                InventoryItem.objects.filter(pk=item.pk).update(
                    created_at=today - timedelta(days=days_ago)
                )
                created += 1

        return created

    def _create_macros_data(self, user, products):
        """Create macro goals, full day logs and daily logs for the last 14 days."""
        # Macro goals
        goals, _ = UserMacroGoals.objects.get_or_create(
            user=user,
            defaults={
                'calorie_goal': 2200,
                'protein_goal': 120,
                'fat_goal': 70,
                'carbohydrate_goal': 280,
            }
        )

        # Products with nutriments for realistic logs
        products_with_nutri = [
            p for p in products if hasattr(p, 'nutriments')
        ]
        # Reload to ensure nutriments relation
        if not products_with_nutri:
            products_with_nutri = list(
                Product.objects.filter(nutriments__isnull=False)[:10]
            )
        if not products_with_nutri:
            return {
                'calorie_goal': goals.calorie_goal,
                'protein_goal': goals.protein_goal,
                'fat_goal': goals.fat_goal,
                'carbohydrate_goal': goals.carbohydrate_goal,
                'full_day_logs': 0,
                'daily_logs': 0,
            }

        today = date.today()
        total_full_day_logs = 0
        total_daily_logs = 0

        meal_types = ['breakfast', 'lunch', 'dinner', 'snack']

        for day_offset in range(14):
            log_date = today - timedelta(days=day_offset)

            full_day_log, created = FullDayLog.objects.get_or_create(
                user=user,
                date=log_date,
            )
            if not created:
                continue

            total_full_day_logs += 1

            # 3-6 meals per day
            num_meals = random.randint(3, 6)
            meals_today = 0

            for meal_type in meal_types:
                # Each meal type gets 1-2 entries (except snack which is optional)
                if meal_type == 'snack' and random.random() < 0.4:
                    continue

                entries = 1 if meal_type == 'snack' else random.randint(1, 2)
                for _ in range(entries):
                    if meals_today >= num_meals:
                        break

                    product = random.choice(products_with_nutri)
                    # Realistic serving sizes (50-400g)
                    amount = round(random.uniform(50, 400), 1)

                    DailyLog.objects.create(
                        user=user,
                        product=product,
                        amount_consumed=amount,
                        meal_type=meal_type,
                        full_day_log=full_day_log,
                    )
                    meals_today += 1
                    total_daily_logs += 1

        return {
            'calorie_goal': goals.calorie_goal,
            'protein_goal': goals.protein_goal,
            'fat_goal': goals.fat_goal,
            'carbohydrate_goal': goals.carbohydrate_goal,
            'full_day_logs': total_full_day_logs,
            'daily_logs': total_daily_logs,
        }
