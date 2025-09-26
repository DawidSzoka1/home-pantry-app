from django_filters import rest_framework as filters

from . import models
import django_filters


class InventoryItemFilter(filters.FilterSet):
    product_name = filters.CharFilter(field_name='product__name', lookup_expr='icontains')
    product_brand = filters.CharFilter(field_name='product__brand', lookup_expr='icontains')
    inventory_name = filters.CharFilter(field_name='inventory__name', lookup_expr='icontains')

    class Meta:
        model = models.InventoryItem
        fields = {}
        exclude = "id"


class InventoryFilter(filters.FilterSet):
    class Meta:
        model = models.Inventory
        fields = {
            'name': ['icontains']
        }
        exclude = "id"