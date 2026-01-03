from rest_framework import serializers

from . import models
from products.serializers import ProductSerializer, ProductListSerializer


class InventorySerializer(serializers.ModelSerializer):
    class Meta:
        model = models.Inventory
        fields = '__all__'
        read_only_fields = ['created_at', 'id', 'user']


class InventoryItemSerializer(serializers.ModelSerializer):
    product = serializers.SerializerMethodField()

    class Meta:
        model = models.InventoryItem
        fields = '__all__'

    def get_product(self, obj):
        product = ProductSerializer(obj.product, many=False).data
        return product


class InventoryItemListSerializer(serializers.ModelSerializer):
    product = serializers.SerializerMethodField()

    class Meta:
        model = models.InventoryItem
        exclude = ('user',)

    def get_product(self, obj):
        product = ProductListSerializer(obj.product, many=False).data
        return product
