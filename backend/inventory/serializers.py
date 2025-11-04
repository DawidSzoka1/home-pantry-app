from rest_framework import serializers

from . import models
from products.serializers import ProductSerializer


class InventorySerializer(serializers.ModelSerializer):
    class Meta:
        model = models.Inventory
        fields = ['name', 'description', 'created_at']
        read_only_fields = ['created_at']


class InventoryItemSerializer(serializers.ModelSerializer):
    product = serializers.SerializerMethodField()

    class Meta:
        model = models.InventoryItem
        fields = '__all__'

    def get_product(self, obj):
        product = ProductSerializer(obj.product, many=False).data
        return product
