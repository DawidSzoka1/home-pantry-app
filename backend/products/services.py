import io
import logging

import requests
from django.db import transaction

from utils.images import compress_image
from .models import Product, Nutriments, Allergen, ProductAllergen, Unit, ProductUnitConversion, ProductImage

logger = logging.getLogger(__name__)


class ProductService:
    @staticmethod
    def standard_unit(product, default_unit):
        # default unit
        unit, _ = Unit.objects.get_or_create(name=default_unit, is_base_unit=True)
        ProductUnitConversion.objects.get_or_create(
            product=product, unit=unit, weight=1
        )
        standard_units = [
            ("łyżeczka", 5.0),
            ("łyżka", 15.0),
            ("szklanka", 250.0)
        ]
        for unit, value in standard_units:
            unit, _ = Unit.objects.get_or_create(name=unit)
            ProductUnitConversion.objects.get_or_create(product=product, unit=unit, weight=value)

    @staticmethod
    def get_allergen_name(value):
        separate = value.split(':')
        name = value.split(':')[-1]
        return name.replace('-', '').replace('_', '').strip().capitalize()

    @staticmethod
    def add_allergen(product, allergen_data):
        if not allergen_data:
            return
        for tag in allergen_data:
            tag = tag.strip()
            if not tag: continue
            allergen, _ = Allergen.objects.get_or_create(code=tag, name=ProductService.get_allergen_name(tag))
            ProductAllergen.objects.get_or_create(allergen=allergen, product=product)

    @staticmethod
    def add_nutriments(product, nutriments_data, nutriscore_grade, nova_group, nutrition_data_per):
        def get_100g(key):
            val = nutriments_data.get(f'{key}_{nutrition_data_per}')
            return float(val) if val is not None else 0.0
        nova_group = nova_group if nova_group else nutriments_data.get("nova-group")
        Nutriments.objects.create(
            product=product,
            calories=get_100g('energy-kcal'),
            carbohydrates=get_100g('carbohydrates'),
            protein=get_100g('proteins'),
            sugar=get_100g('sugars'),
            fat=get_100g('fat'),
            saturated_fat=get_100g('saturated-fat'),
            fiber=get_100g('fiber'),
            salt=get_100g('salt'),
            sodium=get_100g('sodium'),
            caffeine=get_100g('caffeine'),
            cholesterol=get_100g('cholesterol'),
            nutriscore_grade=nutriscore_grade,
            nova_group=nova_group,
        )

    @staticmethod
    def _download_and_compress(url):
        """Download image from URL and return compressed InMemoryUploadedFile, or None on failure."""
        try:
            resp = requests.get(url, timeout=10)
            resp.raise_for_status()
            return compress_image(io.BytesIO(resp.content))
        except Exception as e:
            logger.warning("Nie udało się pobrać zdjęcia (%s): %s", url, e)
            return None

    @staticmethod
    def fetch_product_image(data):
        """Pobiera główne zdjęcie produktu z Open Food Facts.

        Sprawdza kolejno: image_front_url, image_url, image_front_small_url.
        W razie błędu sieciowego zwraca None — produkt jest tworzony bez zdjęcia.
        """
        image_url = (
            data.get('image_front_url') or
            data.get('image_url') or
            data.get('image_front_small_url')
        )
        if not image_url:
            return None
        return ProductService._download_and_compress(image_url)

    @staticmethod
    def fetch_additional_images(product, data):
        """Pobiera dodatkowe zdjęcia produktu z Open Food Facts (tył, etykieta odżywcza).

        Tworzy rekordy ProductImage dla każdego dostępnego zdjęcia.
        Uruchamiane poza transakcją — błędy HTTP nie przerywają zapisu produktu.
        """
        extra = [
            (data.get('image_back_url') or data.get('image_back_small_url'), ProductImage.ImageType.BACK),
            (data.get('image_nutrition_url') or data.get('image_nutrition_small_url'), ProductImage.ImageType.NUTRITION),
            (data.get('image_ingredients_url'), ProductImage.ImageType.LABEL),
        ]
        order = 0
        for url, image_type in extra:
            if not url:
                continue
            compressed = ProductService._download_and_compress(url)
            if compressed:
                ProductImage.objects.create(
                    product=product,
                    image=compressed,
                    image_type=image_type,
                    order=order,
                )
                order += 1

    @staticmethod
    def create_product(data, barcode):
        """Tworzy produkt na podstawie danych z Open Food Facts"""
        nutriments_data = data.get('nutriments', {})
        allergen_data = data.get('allergens_tags', [])
        allergens_ingredients = data.get('allergens_from_ingredients', "")

        # Tworzymy obiekt - Zapisujemy wartości na 100g (standard OFF)
        default_unit = data.get('serving_quantity_unit')
        with transaction.atomic():
            product = Product.objects.create(
                name=data.get('product_name', 'Unknown Product'),
                brand=data.get('brands', 'Unknown Brand'),
                barcode=barcode,
                quantity=data.get("quantity", "Unknown"),
                servingSize=data.get('serving_quantity'),
                servingSize_unit=default_unit
            )
            ProductService.standard_unit(product, default_unit)
            ProductService.add_nutriments(
                product,
                nutriments_data,
                data.get('nutrition_grade', 0),
                data.get('nova_group'),
                data.get("nutrition_data_per")
            )
            ProductService.add_allergen(product, allergens_ingredients.split(','))
            ProductService.add_allergen(product, allergen_data)

        # Pobieranie zdjęć poza transakcją — żądania HTTP nie blokują połączenia z DB
        image = ProductService.fetch_product_image(data)
        if image:
            product.image = image
            product.save(update_fields=['image'])

        ProductService.fetch_additional_images(product, data)

        return product
