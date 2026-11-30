from django_filters import rest_framework as filters

from . import models


class InventoryItemFilter(filters.FilterSet):
    product_name = filters.CharFilter(field_name='product__name', lookup_expr='icontains')
    product_brand = filters.CharFilter(field_name='product__brand', lookup_expr='icontains')
    inventory_name = filters.CharFilter(field_name='inventory__name', lookup_expr='icontains')

    class Meta:
        model = models.InventoryItem
        fields = ('product_name', 'product_brand', 'inventory_name', 'inventory')


class InventoryFilter(filters.FilterSet):
    class Meta:
        model = models.Inventory
        fields = {
            'name': ['icontains']
        }


class InventoryLogFilter(filters.FilterSet):
    date_from = filters.DateTimeFilter(field_name='created_at', lookup_expr='gte')
    date_to = filters.DateTimeFilter(field_name='created_at', lookup_expr='lte')

    class Meta:
        model = models.InventoryLog
        fields = ('change_type', 'inventory', 'product', 'recipe', 'date_from', 'date_to')
