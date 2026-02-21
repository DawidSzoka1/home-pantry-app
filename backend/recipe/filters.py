from django_filters import rest_framework as filters

from . import models


class IngredientFilter(filters.FilterSet):
    class Meta:
        model = models.Ingredient
        fields = {
            'product__name': ['contains'],
        }


class RecipeFilter(filters.FilterSet):
    can_make = filters.BooleanFilter(method='filter_can_make')

    class Meta:
        model = models.Recipe
        fields = {
            'name': ['icontains'],
        }

    def filter_can_make(self, queryset, name, value):
        if value is None:
            return queryset
        # Store on request for the viewset to handle after availability computation
        self.request._can_make_filter = value
        return queryset
