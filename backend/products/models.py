from django.db import models

from backend.settings import MAX_DIGITS, DECIMAL_PLACES
from utils.images import get_product_image_path


# Create your models here.

class ProductImage(models.Model):
    class ImageType(models.TextChoices):
        FRONT = 'front', 'Front'
        BACK = 'back', 'Back'
        NUTRITION = 'nutrition', 'Nutrition'
        LABEL = 'label', 'Label'
        OTHER = 'other', 'Other'

    product = models.ForeignKey('Product', on_delete=models.CASCADE, related_name='additional_images')
    image = models.ImageField(upload_to=get_product_image_path)
    image_type = models.CharField(max_length=20, choices=ImageType.choices, default=ImageType.OTHER)
    order = models.PositiveIntegerField(default=0)

    class Meta:
        ordering = ['order']


class Product(models.Model):
    name = models.CharField(max_length=100)
    brand = models.CharField(max_length=100)
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)
    barcode = models.CharField(max_length=100)
    quantity = models.CharField(max_length=60, default="unknown")
    servingSize = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    servingSize_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    image = models.ImageField(upload_to=get_product_image_path, null=True, blank=True)

    def __str__(self):
        return self.name


class Allergen(models.Model):
    code = models.CharField(max_length=100)
    name = models.CharField(max_length=100)


class ProductAllergen(models.Model):
    allergen = models.ForeignKey(Allergen, on_delete=models.CASCADE)
    product = models.ForeignKey(Product, on_delete=models.CASCADE, related_name='allergens')

    class Meta:
        unique_together = ('product', 'allergen')


class Nutriments(models.Model):
    # Relacja 1:1 - każdy produkt ma jeden zestaw makro,
    # a każdy zestaw makro należy do jednego produktu.
    product = models.OneToOneField(
        Product,
        on_delete=models.CASCADE,
        related_name='nutriments'
    )

    # Wszystkie wartości na 100g / 100ml
    calories = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    carbohydrates = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    protein = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    sugar = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    fat = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    saturated_fat = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    fiber = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    salt = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    cholesterol = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    caffeine = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    sodium = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, default=0)
    nutriscore_grade = models.CharField(max_length=1, null=True, blank=True) # a, b, c, d, e
    nova_group = models.IntegerField(null=True, blank=True)


class Unit(models.Model):
    name = models.CharField(max_length=100)
    abbreviation = models.CharField(max_length=10)
    is_base_unit = models.BooleanField(default=False)


class ProductUnitConversion(models.Model):
    product = models.ForeignKey(Product, on_delete=models.CASCADE)
    unit = models.ForeignKey(Unit, on_delete=models.CASCADE)
    weight = models.DecimalField(max_digits=10, decimal_places=2)

    class Meta:
        unique_together = ('product', 'unit')
