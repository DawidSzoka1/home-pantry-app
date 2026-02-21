"""
Seed command – tworzy kompletnego użytkownika demo z realistycznymi danymi.
Produkty pobierane są z Open Food Facts (openfoodfacts-python), z hardcodowanym
fallbackiem gdy API jest niedostępne lub barcode nie istnieje w OFF.

Użycie:
  python manage.py seed
  python manage.py seed --skip-off        # pomiń pobieranie z OFF
  python manage.py seed --skip-keycloak   # utwórz użytkownika bez Keycloak
  python manage.py seed --username demo --password Demo123!
"""
from datetime import date, timedelta
from decimal import Decimal
import random

from django.core.management.base import BaseCommand
from django.db import transaction
from django.contrib.auth import get_user_model
from django.utils import timezone

from users.keycloak_global_objects import KEYCLOAK_ADMIN
from inventory.models import Inventory, InventoryItem
from products.models import Allergen, Unit, Product, Nutriments, ProductUnitConversion
from products.services import ProductService
from macros.models import UserMacroGoals, FullDayLog, DailyLog
from recipe.models import (
    Recipe, RecipeCategory, RecipeTag, Ingredient, IngredientRecipe,
    UserRecipeInteraction, UserProductPreference,
    UserCategoryPreference, UserTagPreference,
    UserAllergenPreference, UserDietaryProfile,
)
from notifications.models import Notification
from support.models import Question, Answer

User = get_user_model()

SEED_USERNAME = "demo"
SEED_EMAIL = "demo@example.com"
SEED_PASSWORD = "Demo123!"

# ---------------------------------------------------------------------------
# OFF barcodes – popularne europejskie produkty z dobrym pokryciem w OFF
# ---------------------------------------------------------------------------
OFF_BARCODES = [
    "3017620422003",  # Nutella 400 g
    "5449000000996",  # Coca-Cola Classic 330 ml
    "7622210449283",  # Milka Alpine Milk 100 g
    "8000500310427",  # Ferrero Rocher 200 g
    "5010677013004",  # Kellogg's Corn Flakes 750 g
    "8001250131003",  # Barilla Spaghetti n.5 500 g
    "3045320094084",  # Président Beurre doux 250 g
    "0070038643890",  # Philadelphia Original 200 g
    "5000168090706",  # Heinz Tomato Ketchup 570 g
    "4009900531399",  # Kinder Bueno 43 g
    "8001250138408",  # Barilla Penne Rigate 500 g
    "3228857002329",  # Danone Activia Nature 4x125 g
    "3574660001501",  # Bonduelle Mais Très Fin 285 g
    "5010029015087",  # Quaker Oats 1 kg
    "4056489003817",  # some Lidl product
    "5000054012355",  # Fanta Orange 330 ml
    "3046920028651",  # Kinder Surprise
    "8076809513418",  # Panzani Fusilli 500 g
    "3274080005003",  # Activia drink
    "7613034626844",  # Nestlé product
]

# ---------------------------------------------------------------------------
# Hardcoded fallback – używany dla składników przepisów (zawsze tworzone)
# ---------------------------------------------------------------------------
FALLBACK_PRODUCTS = [
    {
        "name": "Mleko 3.2%", "brand": "Mlekovita", "quantity": "1 l",
        "nutriments": {"calories": 64, "protein": 3.2, "fat": 3.2, "carbohydrates": 4.7,
                       "sugar": 4.7, "saturated_fat": 2.0, "fiber": 0, "salt": 0.1,
                       "nutriscore_grade": "b", "nova_group": 1},
        "conversions": {"szt": 1000, "op": 1000, "szkl": 250, "łyżka": 15, "łyżeczka": 5, "l": 1000},
    },
    {
        "name": "Jajka", "brand": "Ferma", "quantity": "10 szt",
        "nutriments": {"calories": 155, "protein": 13, "fat": 11, "carbohydrates": 1.1,
                       "sugar": 1.1, "saturated_fat": 3.3, "fiber": 0, "salt": 0.35,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"szt": 60, "op": 600},
    },
    {
        "name": "Masło", "brand": "Łaciate", "quantity": "200 g",
        "nutriments": {"calories": 735, "protein": 0.5, "fat": 82, "carbohydrates": 0.6,
                       "sugar": 0.6, "saturated_fat": 52, "fiber": 0, "salt": 0.03,
                       "nutriscore_grade": "e", "nova_group": 2},
        "conversions": {"szt": 200, "op": 200, "łyżka": 15, "łyżeczka": 5},
    },
    {
        "name": "Makaron penne", "brand": "Lubella", "quantity": "500 g",
        "nutriments": {"calories": 355, "protein": 12, "fat": 1.5, "carbohydrates": 72,
                       "sugar": 3.0, "saturated_fat": 0.3, "fiber": 3.0, "salt": 0.01,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"op": 500, "szkl": 100},
    },
    {
        "name": "Pierś z kurczaka", "brand": "Indykpol", "quantity": "500 g",
        "nutriments": {"calories": 110, "protein": 23, "fat": 1.2, "carbohydrates": 0,
                       "sugar": 0, "saturated_fat": 0.3, "fiber": 0, "salt": 0.1,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"szt": 200, "op": 500},
    },
    {
        "name": "Ryż biały", "brand": "Kupiec", "quantity": "1 kg",
        "nutriments": {"calories": 350, "protein": 7.0, "fat": 0.6, "carbohydrates": 78,
                       "sugar": 0.1, "saturated_fat": 0.2, "fiber": 1.3, "salt": 0.01,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"op": 1000, "szkl": 180, "łyżka": 15},
    },
    {
        "name": "Passata pomidorowa", "brand": "Mutti", "quantity": "700 g",
        "nutriments": {"calories": 26, "protein": 1.2, "fat": 0.1, "carbohydrates": 4.5,
                       "sugar": 4.0, "saturated_fat": 0, "fiber": 1.0, "salt": 0.3,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"szt": 700, "op": 700, "szkl": 250, "łyżka": 15},
    },
    {
        "name": "Cebula", "brand": "Polski Ogród", "quantity": "1 kg",
        "nutriments": {"calories": 40, "protein": 1.1, "fat": 0.1, "carbohydrates": 9.3,
                       "sugar": 4.2, "saturated_fat": 0, "fiber": 1.7, "salt": 0.01,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"szt": 110},
    },
    {
        "name": "Czosnek", "brand": "Polski Ogród", "quantity": "1 szt",
        "nutriments": {"calories": 149, "protein": 6.4, "fat": 0.5, "carbohydrates": 33,
                       "sugar": 1.0, "saturated_fat": 0.1, "fiber": 2.1, "salt": 0.02,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"szt": 40, "łyżeczka": 3},
    },
    {
        "name": "Oliwa z oliwek", "brand": "Bertolli", "quantity": "500 ml",
        "nutriments": {"calories": 884, "protein": 0, "fat": 100, "carbohydrates": 0,
                       "sugar": 0, "saturated_fat": 14, "fiber": 0, "salt": 0,
                       "nutriscore_grade": "c", "nova_group": 2},
        "conversions": {"op": 500, "łyżka": 14, "łyżeczka": 5, "l": 920},
    },
    {
        "name": "Ser żółty Gouda", "brand": "Hochland", "quantity": "300 g",
        "nutriments": {"calories": 356, "protein": 25, "fat": 27, "carbohydrates": 2.0,
                       "sugar": 0, "saturated_fat": 17, "fiber": 0, "salt": 2.0,
                       "nutriscore_grade": "d", "nova_group": 3},
        "conversions": {"szt": 300, "op": 300, "plaster": 20},
    },
    {
        "name": "Śmietana 18%", "brand": "Łaciate", "quantity": "200 ml",
        "nutriments": {"calories": 182, "protein": 2.6, "fat": 18, "carbohydrates": 3.4,
                       "sugar": 3.4, "saturated_fat": 11, "fiber": 0, "salt": 0.08,
                       "nutriscore_grade": "c", "nova_group": 2},
        "conversions": {"szt": 200, "op": 200, "szkl": 200, "łyżka": 15},
    },
    {
        "name": "Mąka pszenna", "brand": "Polskapol", "quantity": "1 kg",
        "nutriments": {"calories": 340, "protein": 10, "fat": 1.0, "carbohydrates": 72,
                       "sugar": 0.3, "saturated_fat": 0.2, "fiber": 2.7, "salt": 0.01,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"op": 1000, "szkl": 130, "łyżka": 10, "łyżeczka": 3},
    },
    {
        "name": "Płatki owsiane", "brand": "Melvit", "quantity": "500 g",
        "nutriments": {"calories": 375, "protein": 13, "fat": 6.5, "carbohydrates": 60,
                       "sugar": 1.0, "saturated_fat": 1.1, "fiber": 10, "salt": 0.01,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"op": 500, "szkl": 90, "łyżka": 10},
    },
    {
        "name": "Jogurt Naturalny", "brand": "Zott", "quantity": "400 g",
        "nutriments": {"calories": 61, "protein": 4.0, "fat": 3.2, "carbohydrates": 4.5,
                       "sugar": 4.5, "saturated_fat": 2.1, "fiber": 0, "salt": 0.13,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"szt": 400, "op": 400, "szkl": 200, "łyżka": 15},
    },
    {
        "name": "Banan", "brand": "Chiquita", "quantity": "1 szt",
        "nutriments": {"calories": 89, "protein": 1.1, "fat": 0.3, "carbohydrates": 23,
                       "sugar": 12, "saturated_fat": 0.1, "fiber": 2.6, "salt": 0,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"szt": 120},
    },
    {
        "name": "Pomidory", "brand": "Biedronka", "quantity": "1 kg",
        "nutriments": {"calories": 18, "protein": 0.9, "fat": 0.2, "carbohydrates": 3.9,
                       "sugar": 2.6, "saturated_fat": 0, "fiber": 1.2, "salt": 0.01,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"szt": 150},
    },
    {
        "name": "Ziemniaki", "brand": "Polski Ogród", "quantity": "2 kg",
        "nutriments": {"calories": 77, "protein": 2.0, "fat": 0.1, "carbohydrates": 17,
                       "sugar": 0.8, "saturated_fat": 0, "fiber": 2.2, "salt": 0.01,
                       "nutriscore_grade": "a", "nova_group": 1},
        "conversions": {"szt": 130, "op": 2000},
    },
    {
        "name": "Szynka parmeńska", "brand": "Krakus", "quantity": "100 g",
        "nutriments": {"calories": 195, "protein": 26, "fat": 10, "carbohydrates": 0.5,
                       "sugar": 0, "saturated_fat": 3.5, "fiber": 0, "salt": 5.5,
                       "nutriscore_grade": "d", "nova_group": 3},
        "conversions": {"op": 100, "plaster": 15},
    },
    {
        "name": "Chleb żytni", "brand": "Putka", "quantity": "500 g",
        "nutriments": {"calories": 250, "protein": 8.5, "fat": 1.2, "carbohydrates": 49,
                       "sugar": 3.0, "saturated_fat": 0.2, "fiber": 6.0, "salt": 1.2,
                       "nutriscore_grade": "a", "nova_group": 2},
        "conversions": {"szt": 500, "op": 500, "plaster": 30},
    },
]

# ---------------------------------------------------------------------------
# Przepisy (zawsze używają produktów z FALLBACK_PRODUCTS)
# ---------------------------------------------------------------------------
RECIPE_CATALOG = [
    {
        "name": "Spaghetti Bolognese", "category": "lunch", "difficulty": "medium",
        "cook_time": 45, "servings": 4,
        "description": "Klasyczne włoskie spaghetti z sosem mięsnym. Idealne na obiad dla całej rodziny.",
        "tags": ["italian", "comfort-food", "high-protein"],
        "ingredients": [
            ("Makaron penne", 400, "g"),
            ("Pierś z kurczaka", 300, "g"),
            ("Passata pomidorowa", 1, "op"),
            ("Cebula", 1, "szt"),
            ("Czosnek", 2, "łyżeczka"),
            ("Oliwa z oliwek", 2, "łyżka"),
        ],
    },
    {
        "name": "Jajecznica na maśle", "category": "breakfast", "difficulty": "easy",
        "cook_time": 10, "servings": 2,
        "description": "Kremowa jajecznica usmażona na maśle. Klasyczne polskie śniadanie.",
        "tags": ["quick", "easy", "vegetarian", "high-protein"],
        "ingredients": [
            ("Jajka", 4, "szt"),
            ("Masło", 1, "łyżka"),
            ("Chleb żytni", 2, "plaster"),
        ],
    },
    {
        "name": "Owsianka z bananem", "category": "breakfast", "difficulty": "easy",
        "cook_time": 10, "servings": 1,
        "description": "Kremowa owsianka gotowana na mleku z bananem. Pożywne i zdrowe śniadanie.",
        "tags": ["healthy", "vegetarian", "quick"],
        "ingredients": [
            ("Płatki owsiane", 1, "szkl"),
            ("Mleko 3.2%", 1, "szkl"),
            ("Banan", 1, "szt"),
        ],
    },
    {
        "name": "Kurczak Curry", "category": "dinner", "difficulty": "medium",
        "cook_time": 50, "servings": 4,
        "description": "Aromatyczny kurczak w kremowym sosie curry z ryżem basmati.",
        "tags": ["asian", "high-protein"],
        "ingredients": [
            ("Pierś z kurczaka", 2, "szt"),
            ("Ryż biały", 2, "szkl"),
            ("Cebula", 1, "szt"),
            ("Czosnek", 1, "łyżeczka"),
            ("Śmietana 18%", 1, "op"),
            ("Oliwa z oliwek", 1, "łyżka"),
        ],
    },
    {
        "name": "Zupa pomidorowa", "category": "soup", "difficulty": "easy",
        "cook_time": 40, "servings": 6,
        "description": "Klasyczna polska zupa pomidorowa z makaronem i śmietaną.",
        "tags": ["polish", "vegetarian", "comfort-food"],
        "ingredients": [
            ("Passata pomidorowa", 1, "op"),
            ("Śmietana 18%", 3, "łyżka"),
            ("Cebula", 1, "szt"),
            ("Czosnek", 1, "łyżeczka"),
            ("Makaron penne", 200, "g"),
        ],
    },
    {
        "name": "Sałatka z kurczakiem", "category": "salad", "difficulty": "easy",
        "cook_time": 20, "servings": 2,
        "description": "Lekka sałatka z grillowanym kurczakiem, pomidorami i serem.",
        "tags": ["healthy", "quick", "high-protein"],
        "ingredients": [
            ("Pierś z kurczaka", 1, "szt"),
            ("Pomidory", 2, "szt"),
            ("Ser żółty Gouda", 3, "plaster"),
            ("Oliwa z oliwek", 1, "łyżka"),
        ],
    },
    {
        "name": "Placki ziemniaczane", "category": "lunch", "difficulty": "easy",
        "cook_time": 30, "servings": 3,
        "description": "Chrupiące placki ziemniaczane smażone na oleju. Podawane ze śmietaną.",
        "tags": ["polish", "vegetarian", "budget-friendly"],
        "ingredients": [
            ("Ziemniaki", 6, "szt"),
            ("Jajka", 2, "szt"),
            ("Mąka pszenna", 3, "łyżka"),
            ("Cebula", 1, "szt"),
            ("Oliwa z oliwek", 3, "łyżka"),
        ],
    },
    {
        "name": "Risotto z kurczakiem", "category": "dinner", "difficulty": "hard",
        "cook_time": 60, "servings": 4,
        "description": "Kremowe włoskie risotto z kurczakiem i parmezanem.",
        "tags": ["italian"],
        "ingredients": [
            ("Ryż biały", 2, "szkl"),
            ("Pierś z kurczaka", 1, "szt"),
            ("Cebula", 1, "szt"),
            ("Ser żółty Gouda", 5, "plaster"),
            ("Masło", 2, "łyżka"),
            ("Czosnek", 2, "łyżeczka"),
        ],
    },
    {
        "name": "Naleśniki", "category": "breakfast", "difficulty": "easy",
        "cook_time": 30, "servings": 4,
        "description": "Cienkie, delikatne naleśniki. Podawane z dżemem lub Nutellą.",
        "tags": ["vegetarian", "easy"],
        "ingredients": [
            ("Mąka pszenna", 1, "szkl"),
            ("Mleko 3.2%", 1, "szkl"),
            ("Jajka", 2, "szt"),
            ("Masło", 1, "łyżka"),
        ],
    },
    {
        "name": "Kanapki z szynką i serem", "category": "breakfast", "difficulty": "easy",
        "cook_time": 5, "servings": 2,
        "description": "Szybkie kanapki z szynką, serem i masłem. Idealne na szybkie śniadanie.",
        "tags": ["quick", "easy", "high-protein"],
        "ingredients": [
            ("Chleb żytni", 4, "plaster"),
            ("Szynka parmeńska", 4, "plaster"),
            ("Ser żółty Gouda", 4, "plaster"),
            ("Masło", 1, "łyżka"),
        ],
    },
    {
        "name": "Kotlet z piersi kurczaka", "category": "lunch", "difficulty": "medium",
        "cook_time": 30, "servings": 2,
        "description": "Panierowany kotlet z piersi kurczaka smażony na złoto.",
        "tags": ["polish", "high-protein"],
        "ingredients": [
            ("Pierś z kurczaka", 2, "szt"),
            ("Jajka", 2, "szt"),
            ("Mąka pszenna", 3, "łyżka"),
            ("Oliwa z oliwek", 3, "łyżka"),
        ],
    },
    {
        "name": "Makaron z sosem pomidorowym", "category": "lunch", "difficulty": "easy",
        "cook_time": 25, "servings": 3,
        "description": "Prosty makaron z aromatycznym sosem pomidorowym i czosnkiem.",
        "tags": ["italian", "vegetarian", "budget-friendly"],
        "ingredients": [
            ("Makaron penne", 1, "op"),
            ("Passata pomidorowa", 1, "op"),
            ("Cebula", 1, "szt"),
            ("Czosnek", 2, "łyżeczka"),
            ("Oliwa z oliwek", 2, "łyżka"),
            ("Ser żółty Gouda", 4, "plaster"),
        ],
    },
    {
        "name": "Smoothie bananowe", "category": "drink", "difficulty": "easy",
        "cook_time": 5, "servings": 1,
        "description": "Kremowe smoothie z bananem, mlekiem i jogurtem. Idealne po treningu.",
        "tags": ["vegetarian", "healthy", "quick"],
        "ingredients": [
            ("Banan", 1, "szt"),
            ("Mleko 3.2%", 1, "szkl"),
            ("Jogurt Naturalny", 3, "łyżka"),
            ("Płatki owsiane", 2, "łyżka"),
        ],
    },
    {
        "name": "Ziemniaki zapiekane z kurczakiem", "category": "dinner", "difficulty": "medium",
        "cook_time": 55, "servings": 3,
        "description": "Soczyste ziemniaki zapiekane z kurczakiem i czosnkiem.",
        "tags": ["polish", "high-protein", "comfort-food"],
        "ingredients": [
            ("Ziemniaki", 5, "szt"),
            ("Pierś z kurczaka", 1, "szt"),
            ("Cebula", 1, "szt"),
            ("Oliwa z oliwek", 2, "łyżka"),
            ("Czosnek", 1, "łyżeczka"),
        ],
    },
    {
        "name": "Jogurt z płatkami i bananem", "category": "snack", "difficulty": "easy",
        "cook_time": 5, "servings": 1,
        "description": "Szybka zdrowa przekąska z jogurtu, płatków owsianych i banana.",
        "tags": ["healthy", "quick", "vegetarian"],
        "ingredients": [
            ("Jogurt Naturalny", 1, "szkl"),
            ("Płatki owsiane", 3, "łyżka"),
            ("Banan", 1, "szt"),
        ],
    },
]

# Jakie ilości w magazynie dla poszczególnych produktów (wystarczające dla przepisów)
INVENTORY_STOCK = {
    # Lodówka
    "Mleko 3.2%": ("Lodówka", 2.0, "l", 8),
    "Jajka": ("Lodówka", 10.0, "szt", 12),
    "Masło": ("Lodówka", 2.0, "szt", 20),
    "Jogurt Naturalny": ("Lodówka", 3.0, "op", 5),       # wygaśnie za 5 dni
    "Ser żółty Gouda": ("Lodówka", 300.0, "g", 14),
    "Śmietana 18%": ("Lodówka", 2.0, "szt", 10),
    "Pierś z kurczaka": ("Lodówka", 800.0, "g", 3),       # wygaśnie za 3 dni!
    "Pomidory": ("Lodówka", 6.0, "szt", 4),               # wygaśnie za 4 dni
    "Szynka parmeńska": ("Lodówka", 2.0, "op", 7),
    # Spiżarnia
    "Makaron penne": ("Spiżarnia", 2.0, "op", 180),
    "Ryż biały": ("Spiżarnia", 2.0, "op", 365),
    "Passata pomidorowa": ("Spiżarnia", 3.0, "op", 365),
    "Mąka pszenna": ("Spiżarnia", 2.0, "op", 180),
    "Płatki owsiane": ("Spiżarnia", 1.0, "op", 180),
    "Chleb żytni": ("Spiżarnia", 1.0, "szt", 6),          # wygaśnie za 6 dni
    # Szafka kuchenna
    "Oliwa z oliwek": ("Szafka kuchenna", 1.0, "op", 365),
    "Czosnek": ("Szafka kuchenna", 3.0, "szt", 60),
    "Cebula": ("Szafka kuchenna", 2.0, "kg", 90),
    # Zamrażarka
    "Ziemniaki": ("Zamrażarka", 3.0, "kg", 120),
    "Banan": ("Lodówka", 6.0, "szt", 7),
}


class Command(BaseCommand):
    help = "Seed database with a complete demo user and realistic data (products from Open Food Facts)"

    def add_arguments(self, parser):
        parser.add_argument("--username", type=str, default=SEED_USERNAME)
        parser.add_argument("--email", type=str, default=SEED_EMAIL)
        parser.add_argument("--password", type=str, default=SEED_PASSWORD)
        parser.add_argument("--skip-keycloak", action="store_true")
        parser.add_argument("--skip-off", action="store_true",
                            help="Skip Open Food Facts fetching (offline mode)")

    def handle(self, *args, **options):
        username = options["username"]
        email = options["email"]
        password = options["password"]
        skip_keycloak = options["skip_keycloak"]
        skip_off = options["skip_off"]

        if User.objects.filter(username=username).exists():
            self.stdout.write(self.style.WARNING(
                f'Użytkownik "{username}" już istnieje – używam istniejącego.'
            ))
            user = User.objects.get(username=username)
        else:
            user = None

        try:
            with transaction.atomic():
                if not user:
                    user = self._create_user(username, email, password, skip_keycloak)

                self.stdout.write("Tworzę jednostki...")
                unit_map = self._create_units()

                self.stdout.write("Tworzę alergeny...")
                allergens = self._create_allergens()

                self.stdout.write("Tworzę kategorie i tagi przepisów...")
                categories = self._create_categories()
                tags = self._create_tags()

                # Produkty z OFF (dodatkowe, do magazynów)
                off_products = []
                if not skip_off:
                    self.stdout.write("Pobieranie produktów z Open Food Facts...")
                    off_products = self._fetch_off_products()
                    self.stdout.write(
                        self.style.SUCCESS(f"  Pobrano {len(off_products)} produktów z OFF.")
                    )

                self.stdout.write("Tworzę produkty (fallback / przepisy)...")
                fallback_products, product_map = self._create_fallback_products(unit_map)

                all_products = fallback_products + off_products

                self.stdout.write("Tworzę magazyny z pozycjami...")
                self._create_inventories(user, product_map, off_products)

                self.stdout.write("Tworzę przepisy...")
                recipes = self._create_recipes(user, categories, tags, unit_map, product_map)

                self.stdout.write("Przeliczam wartości odżywcze przepisów...")
                self._recalculate_recipe_nutrition(recipes)

                self.stdout.write("Tworzę profil dietetyczny i preferencje...")
                self._create_dietary_profile(user)
                self._create_user_preferences(user, all_products, categories, tags, allergens)

                self.stdout.write("Tworzę interakcje z przepisami...")
                self._create_user_interactions(user, recipes)

                self.stdout.write("Tworzę cele makro i historię dzienną...")
                macro_stats = self._create_macros_data(user, fallback_products)

                self.stdout.write("Tworzę powiadomienia...")
                self._create_notifications(user)

                self.stdout.write("Tworzę zgłoszenie supportu...")
                self._create_support(user)

        except Exception as e:
            self.stdout.write(self.style.ERROR(f"Seed nie powiódł się: {e}"))
            raise

        self.stdout.write(self.style.SUCCESS(
            f"\n{'=' * 55}\n"
            f"Seed zakończony sukcesem!\n"
            f"{'=' * 55}\n"
            f"Login:    {username}\n"
            f"Hasło:    {password}\n"
            f"{'=' * 55}\n"
            f"Produkty fallback:  {len(fallback_products)}\n"
            f"Produkty OFF:       {len(off_products)}\n"
            f"Przepisy:           {len(recipes)}\n"
            f"Pozycje magazynów:  {InventoryItem.objects.filter(user=user).count()}\n"
            f"Dzienne logi:       {macro_stats['daily_logs']}\n"
            f"Powiadomienia:      {macro_stats.get('notifications', 5)}\n"
            f"{'=' * 55}"
        ))

    # -----------------------------------------------------------------------
    # USER
    # -----------------------------------------------------------------------
    def _create_user(self, username, email, password, skip_keycloak):
        if skip_keycloak:
            self.stdout.write("Tworzę lokalnego użytkownika (bez Keycloak)...")
            return User.objects.create(
                username=username, email=email, keycloak_id=f"local-{username}"
            )
        self.stdout.write("Tworzę użytkownika w Keycloak...")
        try:
            keycloak_id = KEYCLOAK_ADMIN.create_user(username, password, email)
            self.stdout.write(f"  Nowy użytkownik Keycloak: {keycloak_id}")
        except Exception as exc:
            self.stdout.write(self.style.WARNING(
                f"  Keycloak create_user: {exc}. Szukam istniejącego usera..."
            ))
            keycloak_id = KEYCLOAK_ADMIN.get_user_id_by_username(username)
            if keycloak_id:
                self.stdout.write(f"  Znaleziono istniejącego usera: {keycloak_id}. Resetuję hasło...")
                try:
                    KEYCLOAK_ADMIN.change_user_password(keycloak_id, password)
                except Exception as pwd_exc:
                    self.stdout.write(self.style.WARNING(f"  Nie udało się zresetować hasła: {pwd_exc}"))
            else:
                self.stdout.write(self.style.WARNING("  Nie znaleziono usera w Keycloak. Tworzę lokalnie."))
                keycloak_id = f"local-{username}"
        return User.objects.create(
            username=username, email=email, keycloak_id=keycloak_id
        )

    # -----------------------------------------------------------------------
    # UNITS / ALLERGENS / CATEGORIES / TAGS
    # -----------------------------------------------------------------------
    def _create_units(self):
        units_data = [
            ("Gram", "g", True), ("Kilogram", "kg", False),
            ("Sztuka", "szt", False), ("Mililitr", "ml", True),
            ("Litr", "l", False), ("Opakowanie", "op", False),
            ("Łyżka", "łyżka", False), ("Łyżeczka", "łyżeczka", False),
            ("Szklanka", "szkl", False), ("Plaster", "plaster", False),
        ]
        unit_map = {}
        for name, abbr, is_base in units_data:
            unit, _ = Unit.objects.get_or_create(
                name=name, defaults={"abbreviation": abbr, "is_base_unit": is_base}
            )
            unit_map[abbr] = unit
        return unit_map

    def _create_allergens(self):
        data = [
            ("en:gluten", "Gluten"), ("en:milk", "Milk"), ("en:eggs", "Eggs"),
            ("en:nuts", "Nuts"), ("en:peanuts", "Peanuts"), ("en:sesame-seeds", "Sesame"),
            ("en:soybeans", "Soy"), ("en:fish", "Fish"),
        ]
        allergens = []
        for code, name in data:
            allergen, _ = Allergen.objects.get_or_create(code=code, defaults={"name": name})
            allergens.append(allergen)
        return allergens

    def _create_categories(self):
        data = [
            ("breakfast", "Śniadanie", "breakfast_dining"),
            ("lunch", "Obiad", "lunch_dining"),
            ("dinner", "Kolacja", "dinner_dining"),
            ("dessert", "Deser", "cake"),
            ("snack", "Przekąska", "cookie"),
            ("drink", "Napój", "local_cafe"),
            ("soup", "Zupa", "soup_kitchen"),
            ("salad", "Sałatka", "eco"),
        ]
        categories = []
        for name, name_pl, icon in data:
            cat, _ = RecipeCategory.objects.get_or_create(
                name=name, defaults={"name_pl": name_pl, "icon": icon}
            )
            categories.append(cat)
        return categories

    def _create_tags(self):
        data = [
            ("vegetarian", "Wegetariański"), ("vegan", "Wegański"),
            ("gluten-free", "Bezglutenowe"), ("dairy-free", "Bez laktozy"),
            ("quick", "Szybki"), ("easy", "Łatwy"), ("healthy", "Zdrowy"),
            ("comfort-food", "Comfort food"), ("italian", "Włoski"),
            ("polish", "Polski"), ("asian", "Azjatycki"), ("mexican", "Meksykański"),
            ("high-protein", "Wysokobiałkowy"), ("low-carb", "Niskowęglowodanowy"),
            ("budget-friendly", "Tani"),
        ]
        tags = []
        for name, name_pl in data:
            tag, _ = RecipeTag.objects.get_or_create(name=name, defaults={"name_pl": name_pl})
            tags.append(tag)
        return tags

    # -----------------------------------------------------------------------
    # PRODUCTS – Open Food Facts
    # -----------------------------------------------------------------------
    def _fetch_off_products(self):
        """Próbuje pobrać produkty z OFF dla listy barcodes. Pomija błędy i timeouty."""
        try:
            import openfoodfacts
            from requests.exceptions import Timeout, ConnectionError as ConnError
        except ImportError:
            self.stdout.write(self.style.WARNING("  openfoodfacts nie zainstalowany, pomijam OFF."))
            return []

        OFF_TIMEOUT = 4  # sekundy – pomijamy produkty, które odpowiadają za długo

        api = openfoodfacts.API(user_agent="HomePantryApp/1.0 (thesis demo)")
        products = []
        for barcode in OFF_BARCODES:
            # Sprawdź czy już jest w bazie
            existing = Product.objects.filter(barcode=barcode).first()
            if existing:
                products.append(existing)
                self.stdout.write(f"  [{barcode}] już w bazie: {existing.name}")
                continue
            try:
                data = api.product.get(barcode, timeout=OFF_TIMEOUT)
                if not data or data.get("status") == 0:
                    self.stdout.write(f"  [{barcode}] nie znaleziono w OFF")
                    continue
                product = ProductService.create_product(data, barcode)
                products.append(product)
                self.stdout.write(f"  [{barcode}] pobrano: {product.name}")
            except (Timeout, ConnError):
                self.stdout.write(self.style.WARNING(f"  [{barcode}] timeout – pomijam"))
            except Exception as exc:
                self.stdout.write(self.style.WARNING(f"  [{barcode}] błąd OFF: {exc}"))
        return products

    # -----------------------------------------------------------------------
    # PRODUCTS – hardcoded fallback (zawsze tworzone)
    # -----------------------------------------------------------------------
    def _create_fallback_products(self, unit_map):
        products = []
        product_map = {}

        for pdata in FALLBACK_PRODUCTS:
            existing = Product.objects.filter(name=pdata["name"], brand=pdata["brand"]).first()
            if existing:
                products.append(existing)
                product_map[pdata["name"]] = existing
                continue

            product = Product.objects.create(
                name=pdata["name"],
                brand=pdata["brand"],
                barcode=str(random.randint(1_000_000_000_000, 9_999_999_999_999)),
                quantity=pdata["quantity"],
                servingSize=Decimal("100"),
                servingSize_unit="g",
            )
            n = pdata["nutriments"]
            Nutriments.objects.create(
                product=product,
                calories=n["calories"], protein=n["protein"], fat=n["fat"],
                carbohydrates=n["carbohydrates"], sugar=n.get("sugar", 0),
                saturated_fat=n.get("saturated_fat", 0), fiber=n.get("fiber", 0),
                salt=n.get("salt", 0), nutriscore_grade=n.get("nutriscore_grade"),
                nova_group=n.get("nova_group"),
            )
            for abbr, weight in pdata.get("conversions", {}).items():
                unit = unit_map.get(abbr)
                if unit:
                    ProductUnitConversion.objects.get_or_create(
                        product=product, unit=unit,
                        defaults={"weight": Decimal(str(weight))}
                    )
            products.append(product)
            product_map[pdata["name"]] = product

        return products, product_map

    # -----------------------------------------------------------------------
    # INVENTORIES
    # -----------------------------------------------------------------------
    def _create_inventories(self, user, product_map, off_products):
        """4 magazyny: Lodówka, Spiżarnia, Zamrażarka, Szafka kuchenna."""
        today = date.today()

        inventory_defs = [
            ("Lodówka", "kitchen", "Główna lodówka"),
            ("Spiżarnia", "shelf", "Półka z suchymi produktami"),
            ("Zamrażarka", "ac_unit", "Zamrażarka na mięso i warzywa"),
            ("Szafka kuchenna", "home", "Szafka z przyprawami i olejami"),
        ]
        inventory_map = {}
        for name, icon, desc in inventory_defs:
            inv, _ = Inventory.objects.get_or_create(
                user=user, name=name,
                defaults={"description": desc, "icon_name": icon}
            )
            inventory_map[name] = inv

        # Główne pozycje według INVENTORY_STOCK
        for product_name, (inv_name, qty, unit, days_until_expiry) in INVENTORY_STOCK.items():
            product = product_map.get(product_name)
            inventory = inventory_map.get(inv_name)
            if not product or not inventory:
                continue
            if InventoryItem.objects.filter(user=user, product=product, inventory=inventory).exists():
                continue
            exp_date = today + timedelta(days=days_until_expiry)
            InventoryItem.objects.create(
                inventory=inventory, product=product, user=user,
                quantity=Decimal(str(qty)), unit_of_measure=unit,
                expiration_date=exp_date,
            )

        # Produkty z OFF rozdzielone między Lodówkę i Spiżarnię
        fridge = inventory_map["Lodówka"]
        pantry = inventory_map["Spiżarnia"]
        for i, product in enumerate(off_products):
            target_inv = fridge if i % 2 == 0 else pantry
            if InventoryItem.objects.filter(user=user, product=product, inventory=target_inv).exists():
                continue
            exp_days = random.choice([14, 21, 30, 60, 90, 180, 365])
            InventoryItem.objects.create(
                inventory=target_inv, product=product, user=user,
                quantity=Decimal(str(random.randint(1, 3))),
                unit_of_measure="szt",
                expiration_date=today + timedelta(days=exp_days),
            )

    # -----------------------------------------------------------------------
    # RECIPES
    # -----------------------------------------------------------------------
    def _create_recipes(self, user, categories, tags, unit_map, product_map):
        cat_map = {c.name: c for c in categories}
        tag_map = {t.name: t for t in tags}
        recipes = []

        for rdata in RECIPE_CATALOG:
            existing = Recipe.objects.filter(name=rdata["name"], created_by=user).first()
            if existing:
                recipes.append(existing)
                continue

            recipe = Recipe.objects.create(
                name=rdata["name"],
                description=rdata["description"],
                cook_time_minutes=rdata["cook_time"],
                servings=rdata["servings"],
                created_by=user,
                is_public=True,
                difficulty=rdata["difficulty"],
                category=cat_map.get(rdata["category"]),
            )
            for tag_name in rdata.get("tags", []):
                tag = tag_map.get(tag_name)
                if tag:
                    recipe.tags.add(tag)

            for prod_name, amount, unit_abbr in rdata["ingredients"]:
                product = product_map.get(prod_name)
                unit = unit_map.get(unit_abbr)
                if not product:
                    continue
                ingredient = Ingredient.objects.create(
                    amount=Decimal(str(amount)), unit=unit, product=product,
                )
                IngredientRecipe.objects.create(recipe=recipe, ingredient=ingredient, instructions="")

            recipes.append(recipe)

        return recipes

    def _recalculate_recipe_nutrition(self, recipes):
        from recipe.nutrition_service import update_recipe_cached_totals
        for recipe in recipes:
            update_recipe_cached_totals(recipe)

    # -----------------------------------------------------------------------
    # DIETARY PROFILE & PREFERENCES
    # -----------------------------------------------------------------------
    def _create_dietary_profile(self, user):
        UserDietaryProfile.objects.get_or_create(
            user=user,
            defaults={
                "is_vegetarian": False, "is_vegan": False,
                "is_gluten_free": False, "is_dairy_free": False,
                "is_low_carb": False, "is_high_protein": True,
                "preferred_cook_time_max": 60,
                "preferred_difficulty": "medium",
                "target_calories_min": 400,
                "target_calories_max": 700,
            }
        )

    def _create_user_preferences(self, user, products, categories, tags, allergens):
        # Lubi produkty zdrowe
        liked_names = {"Pierś z kurczaka", "Płatki owsiane", "Jogurt Naturalny",
                       "Ryż biały", "Pomidory", "Banan"}
        for product in products:
            if product.name in liked_names:
                UserProductPreference.objects.get_or_create(
                    user=user, product=product, defaults={"preference": "like"}
                )

        cat_weights = {
            "lunch": 1.5, "dinner": 1.4, "breakfast": 1.3,
            "snack": 0.9, "dessert": 0.8, "soup": 1.2,
        }
        for category in categories:
            weight = cat_weights.get(category.name, 1.0)
            UserCategoryPreference.objects.get_or_create(
                user=user, category=category, defaults={"weight": weight}
            )

        tag_weights = {
            "quick": 1.4, "easy": 1.3, "healthy": 1.5,
            "high-protein": 1.4, "polish": 1.2,
        }
        for tag in tags:
            if tag.name in tag_weights:
                UserTagPreference.objects.get_or_create(
                    user=user, tag=tag, defaults={"weight": tag_weights[tag.name]}
                )

        peanut = next((a for a in allergens if a.code == "en:peanuts"), None)
        if peanut:
            UserAllergenPreference.objects.get_or_create(user=user, allergen=peanut)

    # -----------------------------------------------------------------------
    # INTERACTIONS
    # -----------------------------------------------------------------------
    def _create_user_interactions(self, user, recipes):
        if not recipes:
            return

        # Liked
        liked_names = {
            "Jajecznica na maśle", "Owsianka z bananem", "Sałatka z kurczakiem",
            "Smoothie bananowe", "Kotlet z piersi kurczaka",
        }
        liked = [r for r in recipes if r.name in liked_names]
        for recipe in liked:
            UserRecipeInteraction.objects.get_or_create(
                user=user, recipe=recipe, interaction_type="like",
                defaults={"rating": random.choice([4, 5])}
            )

        # Cooked
        cooked_names = {
            "Jajecznica na maśle", "Owsianka z bananem", "Makaron z sosem pomidorowym",
        }
        for recipe in recipes:
            if recipe.name in cooked_names:
                UserRecipeInteraction.objects.get_or_create(
                    user=user, recipe=recipe, interaction_type="cook",
                    defaults={"rating": random.choice([4, 5])}
                )

        # Saved
        saved_names = {
            "Risotto z kurczakiem", "Kurczak Curry", "Naleśniki",
        }
        for recipe in recipes:
            if recipe.name in saved_names:
                UserRecipeInteraction.objects.get_or_create(
                    user=user, recipe=recipe, interaction_type="save"
                )

        # Views
        for recipe in recipes:
            UserRecipeInteraction.objects.get_or_create(
                user=user, recipe=recipe, interaction_type="view"
            )

    # -----------------------------------------------------------------------
    # MACROS & DAILY LOGS
    # -----------------------------------------------------------------------
    def _create_macros_data(self, user, products):
        goals, _ = UserMacroGoals.objects.get_or_create(
            user=user,
            defaults={
                "calorie_goal": 2200,
                "protein_goal": 130,
                "fat_goal": 75,
                "carbohydrate_goal": 270,
                "fiber_goal": 30,
                "sugar_goal": 50,
                "salt_goal": 6,
            }
        )

        products_with_nutri = [
            p for p in products if Nutriments.objects.filter(product=p).exists()
        ]
        if not products_with_nutri:
            return {"daily_logs": 0}

        today = date.today()
        total_logs = 0

        # Breakfast choices
        breakfast_combos = [
            [("Jogurt Naturalny", 200, "breakfast"), ("Płatki owsiane", 80, "breakfast"), ("Banan", 120, "breakfast")],
            [("Jajka", 120, "breakfast"), ("Chleb żytni", 90, "breakfast"), ("Masło", 10, "breakfast")],
            [("Płatki owsiane", 90, "breakfast"), ("Mleko 3.2%", 250, "breakfast")],
        ]
        lunch_combos = [
            [("Makaron penne", 200, "lunch"), ("Passata pomidorowa", 150, "lunch"), ("Ser żółty Gouda", 40, "lunch")],
            [("Ryż biały", 180, "lunch"), ("Pierś z kurczaka", 200, "lunch"), ("Pomidory", 150, "lunch")],
            [("Pierś z kurczaka", 250, "lunch"), ("Ziemniaki", 260, "lunch")],
        ]
        dinner_combos = [
            [("Pierś z kurczaka", 200, "dinner"), ("Ryż biały", 150, "dinner"), ("Oliwa z oliwek", 10, "dinner")],
            [("Makaron penne", 200, "dinner"), ("Śmietana 18%", 50, "dinner"), ("Cebula", 80, "dinner")],
            [("Jajka", 120, "dinner"), ("Ziemniaki", 200, "dinner"), ("Masło", 10, "dinner")],
        ]
        snack_combos = [
            [("Banan", 120, "snack")],
            [("Jogurt Naturalny", 200, "snack")],
            [("Chleb żytni", 60, "snack"), ("Szynka parmeńska", 30, "snack")],
        ]
        product_map = {p.name: p for p in products_with_nutri}

        def add_combo(full_day_log, combo):
            nonlocal total_logs
            for name, amount, meal in combo:
                p = product_map.get(name)
                if p:
                    DailyLog.objects.create(
                        user=user, product=p,
                        amount_consumed=Decimal(str(amount)),
                        meal_type=meal,
                        full_day_log=full_day_log,
                    )
                    total_logs += 1

        for day_offset in range(1, 31):
            log_date = today - timedelta(days=day_offset)
            full_day_log, created = FullDayLog.objects.get_or_create(user=user, date=log_date)
            if not created:
                continue

            add_combo(full_day_log, random.choice(breakfast_combos))
            add_combo(full_day_log, random.choice(lunch_combos))
            add_combo(full_day_log, random.choice(dinner_combos))
            if random.random() > 0.35:
                add_combo(full_day_log, random.choice(snack_combos))

        # Dzisiejszy wpis – częściowo wypełniony (śniadanie + obiad)
        today_log, _ = FullDayLog.objects.get_or_create(user=user, date=today)
        if not DailyLog.objects.filter(full_day_log=today_log).exists():
            add_combo(today_log, random.choice(breakfast_combos))
            add_combo(today_log, random.choice(lunch_combos))

        return {"daily_logs": total_logs}

    # -----------------------------------------------------------------------
    # NOTIFICATIONS
    # -----------------------------------------------------------------------
    def _create_notifications(self, user):
        now = timezone.now()
        notifications = [
            {
                "notification_type": "e",
                "title": "Pierś z kurczaka wygasa za 3 dni!",
                "message": "Pierś z kurczaka (Lodówka) wygaśnie 22 lutego 2026. Użyj jej przed terminem lub zamroź.",
                "received_at": now - timedelta(hours=2),
            },
            {
                "notification_type": "e",
                "title": "Jogurt Naturalny wygasa za 5 dni",
                "message": "Jogurt Naturalny Zott (Lodówka) wygaśnie 24 lutego 2026. Zaplanuj przepis!",
                "received_at": now - timedelta(hours=5),
            },
            {
                "notification_type": "e",
                "title": "Pomidory wygasają za 4 dni",
                "message": "Pomidory (Lodówka) wygasają 23 lutego 2026. Idealnie do zupy pomidorowej.",
                "received_at": now - timedelta(days=1),
            },
            {
                "notification_type": "l",
                "title": "Niski stan: Szynka parmeńska",
                "message": "Masz już tylko 2 op. szynki parmeńskiej w Lodówce. Rozważ uzupełnienie zapasów.",
                "received_at": now - timedelta(days=1, hours=3),
            },
            {
                "notification_type": "g",
                "title": "Osiągnąłeś cel kaloryczny!",
                "message": "Brawo! Wczoraj spożyłeś 2 187 kcal – tuż przy Twoim celu 2 200 kcal. Świetna robota!",
                "received_at": now - timedelta(days=1, hours=8),
            },
            {
                "notification_type": "n",
                "title": "Nowy przepis: Risotto z kurczakiem",
                "message": "Dodano nowy przepis dopasowany do Twoich preferencji. Sprawdź go w sekcji Przepisy!",
                "received_at": now - timedelta(days=3),
            },
            {
                "notification_type": "g",
                "title": "Cel białkowy przekroczony",
                "message": "Spożyłeś 138 g białka – powyżej celu 130 g. Twój trening podziękuje!",
                "received_at": now - timedelta(days=4),
            },
        ]
        for n in notifications:
            Notification.objects.get_or_create(
                user=user,
                title=n["title"],
                defaults={
                    "notification_type": n["notification_type"],
                    "message": n["message"],
                    "received_at": n["received_at"],
                    "sent_at": n["received_at"],
                }
            )

    # -----------------------------------------------------------------------
    # SUPPORT
    # -----------------------------------------------------------------------
    def _create_support(self, user):
        question, created = Question.objects.get_or_create(
            user=user,
            message="Czy planujecie dodać synchronizację z aplikacją fitness, np. Garmin lub Strava? "
                    "Byłoby świetnie, gdyby kalorie z treningu były automatycznie uwzględniane w celach dziennych.",
            defaults={
                "first_name": "Demo",
                "last_name": "User",
                "email": user.email,
                "type": "FEA",
                "status": "REPLIED",
            }
        )
        if created:
            Answer.objects.create(
                question=question,
                admin=user,
                message="Dziękujemy za sugestię! Integracja z urządzeniami fitness jest na naszej mapie drogowej "
                        "na Q3 2026. Śledź aktualizacje w aplikacji. Pozdrawiamy, Zespół Home Pantry.",
            )
            question.status = "REPLIED"
            question.save()
