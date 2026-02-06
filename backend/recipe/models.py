from django.db import models
from django.contrib.auth import get_user_model
from products.models import Product, Unit
from utils.images import get_recipe_image_path

user = get_user_model()

# Create your models here.


class Recipe(models.Model):
    name = models.CharField(max_length=100)
    description = models.TextField()
    cook_time_minutes = models.IntegerField()
    usage = models.IntegerField(default=0)
    created_at = models.DateTimeField(auto_now_add=True)
    last_used_at = models.DateTimeField(auto_now=True)
    ingredients = models.ManyToManyField('Ingredient', through='IngredientRecipe', related_name='recipes')
    created_by = models.ForeignKey(user, on_delete=models.SET_NULL, db_index=True, null=True)
    is_public = models.BooleanField(default=False)
    image = models.ImageField(upload_to=get_recipe_image_path, null=True, blank=True)
    servings = models.IntegerField(default=1, null=True, blank=True)


class Ingredient(models.Model):
    amount = models.DecimalField(max_digits=10, decimal_places=2)
    unit = models.ForeignKey(Unit, on_delete=models.PROTECT, null=True)
    product = models.ForeignKey(Product, on_delete=models.CASCADE)


class IngredientRecipe(models.Model):
    ingredient = models.ForeignKey(Ingredient, on_delete=models.CASCADE)
    recipe = models.ForeignKey(Recipe, on_delete=models.CASCADE)
    instructions = models.TextField()