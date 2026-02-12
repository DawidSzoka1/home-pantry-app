from rest_framework import serializers

from . import models
from products.serializers import ProductSerializer, ProductListSerializer, ProductUnitConversionSerializer
from products.models import ProductUnitConversion


class InventorySerializer(serializers.ModelSerializer):
    class Meta:
        model = models.Inventory
        fields = '__all__'
        read_only_fields = ['created_at', 'id', 'user']


class InventoryItemSerializer(serializers.ModelSerializer):
    product = serializers.SerializerMethodField()
    available_units = serializers.SerializerMethodField()

    class Meta:
        model = models.InventoryItem
        fields = '__all__'

    def get_product(self, obj):
        product = ProductSerializer(obj.product, many=False).data
        return product

    def get_available_units(self, obj):
        if obj.product:
            conversions = ProductUnitConversion.objects.filter(
                product=obj.product
            ).select_related('unit')
            return ProductUnitConversionSerializer(conversions, many=True).data
        return []


class InventoryItemMealSerializer(serializers.ModelSerializer):
    product = serializers.SerializerMethodField()

    class Meta:
        model = models.InventoryItem
        exclude = ('user',)

    def get_product(self, obj):
        from products.serializers import ProductMealSerializer
        return ProductMealSerializer(obj.product, many=False).data


class InventoryItemListSerializer(serializers.ModelSerializer):
    product = serializers.SerializerMethodField()

    class Meta:
        model = models.InventoryItem
        exclude = ('user',)

    def get_product(self, obj):
        product = ProductListSerializer(obj.product, many=False).data
        return product
