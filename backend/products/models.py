from django.db import models

from backend.settings import MAX_DIGITS, DECIMAL_PLACES


# Create your models here.

class Product(models.Model):
    name = models.CharField(max_length=100)
    brand = models.CharField(max_length=100)
    country = models.CharField(max_length=100)
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)
    barcode = models.CharField(max_length=100)
    quantity = models.IntegerField()
    calories = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    calories_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    carbohydrates = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    carbohydrates_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    protein = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    protein_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    sugar = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    sugar_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    fat = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    fat_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    saturated_fat = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    saturated_fat_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    fiber = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    fiber_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    salt = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    salt_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    cholesterol = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    cholesterol_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    caffeine = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    caffeine_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    sodium = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    sodium_unit = models.CharField(max_length=MAX_DIGITS, null=True)
    servingSize = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES, null=True)
    servingSize_unit = models.CharField(max_length=MAX_DIGITS, null=True)

    def __str__(self):
        return self.name