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


# ---- Lightweight inline serializers for InventoryLog ----

class _LogProductSerializer(serializers.Serializer):
    id = serializers.IntegerField()
    name = serializers.CharField()
    image_url = serializers.SerializerMethodField()

    def get_image_url(self, obj):
        if obj.image:
            request = self.context.get('request')
            if request:
                return request.build_absolute_uri(obj.image.url)
            return obj.image.url
        return None


class _LogInventorySerializer(serializers.Serializer):
    id = serializers.IntegerField()
    name = serializers.CharField()
    icon_name = serializers.CharField()


class _LogRecipeSerializer(serializers.Serializer):
    id = serializers.IntegerField()
    name = serializers.CharField()


class InventoryLogSerializer(serializers.ModelSerializer):
    product = _LogProductSerializer(read_only=True)
    inventory = _LogInventorySerializer(read_only=True)
    recipe = _LogRecipeSerializer(read_only=True)

    class Meta:
        model = models.InventoryLog
        fields = (
            'id', 'change_type', 'product', 'inventory', 'recipe',
            'quantity_change', 'quantity_after', 'unit_of_measure', 'created_at',
        )
