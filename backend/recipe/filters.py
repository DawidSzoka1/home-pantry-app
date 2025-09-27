from django_filters import rest_framework as filters

from . import models


class IngredientFilter(filters.FilterSet):
    class Meta:
        model = models.Ingredient
        fields = {
            'product__name': ['contains'],
        }


class RecipeFilter(filters.FilterSet):
    class Meta:
        model = models.Recipe
        fields = {
            'name': ['icontains'],
            'ingredient__product__name': ['icontains'],
            'ingredient__product__protein': ['gte']
        }
