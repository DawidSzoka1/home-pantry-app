from django.db import models

from products.models import Product


# Create your models here.

class Recipe(models.Model):
    name = models.CharField(max_length=100)
    description = models.TextField()
    cook_time_minutes = models.IntegerField()
    usage = models.IntegerField()
    created_at = models.DateTimeField(auto_now_add=True)
    last_used_at = models.DateTimeField(auto_now=True)
    ingredients = models.ManyToManyField('Ingredient', through='IngredientRecipe')


class Ingredient(models.Model):
    recipe = models.ManyToManyField('Recipe', through='IngredientRecipe')
    amount = models.DecimalField(max_digits=10, decimal_places=2)
    unit_of_measure = models.CharField(max_length=100)
    product = models.ForeignKey(Product, on_delete=models.CASCADE)


class IngredientRecipe(models.Model):
    ingredient = models.ForeignKey(Ingredient, on_delete=models.CASCADE)
    recipe = models.ForeignKey(Recipe, on_delete=models.CASCADE)
    instructions = models.TextField()