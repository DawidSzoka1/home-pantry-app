from rest_framework import serializers

from . import models
from products.serializers import ProductSerializer, ProductListSerializer, ProductUnitConversionSerializer
from products.models import ProductUnitConversion


class InventorySerializer(serializers.ModelSerializer):
    class Meta:
        model = models.Inventory
        fields = '__all__'
        read_only_fields = ['created_at', 'id', 'user']


class InventoryItemWriteSerializer(serializers.ModelSerializer):
    """Serializer used for create/update – accepts product as FK id."""

    class Meta:
        model = models.InventoryItem
        fields = '__all__'
        read_only_fields = ['user']


class InventoryItemSerializer(serializers.ModelSerializer):
    """Serializer used for read – returns rich nested product data."""
    product = serializers.SerializerMethodField()
    available_units = serializers.SerializerMethodField()

    class Meta:
        model = models.InventoryItem
        fields = '__all__'

    def get_product(self, obj):
        if obj.product is None:
            return None
        return ProductSerializer(obj.product, many=False, context=self.context).data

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
        if obj.product is None:
            return None
        from products.serializers import ProductMealSerializer
        return ProductMealSerializer(obj.product, many=False, context=self.context).data


class InventoryItemListSerializer(serializers.ModelSerializer):
    product = serializers.SerializerMethodField()

    class Meta:
        model = models.InventoryItem
        exclude = ('user',)

    def get_product(self, obj):
        if obj.product is None:
            return None
        return ProductListSerializer(obj.product, many=False, context=self.context).data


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


# ---- Inventory Stats serializers ----

class _TopProductSerializer(serializers.Serializer):
    product_id = serializers.IntegerField()
    product_name = serializers.CharField()
    item_count = serializers.IntegerField()
    total_quantity = serializers.DecimalField(max_digits=12, decimal_places=2)
    unit = serializers.CharField()


class _SummarySerializer(serializers.Serializer):
    total_items = serializers.IntegerField()
    unique_products = serializers.IntegerField()
    expired_count = serializers.IntegerField()
    expiring_soon_count = serializers.IntegerField()
    earliest_expiration = serializers.DateField(allow_null=True)
    nearest_expiring_product = serializers.CharField(allow_null=True)


class _NutritionEstimateSerializer(serializers.Serializer):
    total_calories = serializers.DecimalField(max_digits=12, decimal_places=1, allow_null=True)
    total_protein = serializers.DecimalField(max_digits=12, decimal_places=1, allow_null=True)
    total_fat = serializers.DecimalField(max_digits=12, decimal_places=1, allow_null=True)
    total_carbohydrates = serializers.DecimalField(max_digits=12, decimal_places=1, allow_null=True)


class _ActivitySerializer(serializers.Serializer):
    items_added_last_30_days = serializers.IntegerField()
    items_removed_last_30_days = serializers.IntegerField()
    recipes_used_last_30_days = serializers.IntegerField()
    last_activity_date = serializers.DateTimeField(allow_null=True)


class InventoryStatsSerializer(serializers.Serializer):
    summary = _SummarySerializer()
    nutrition_estimate = _NutritionEstimateSerializer()
    top_products = _TopProductSerializer(many=True)
    activity = _ActivitySerializer()
    nutriscore_distribution = serializers.DictField(child=serializers.IntegerField())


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
