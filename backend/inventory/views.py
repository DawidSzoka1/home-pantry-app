from django.shortcuts import render

from . import models
from rest_framework import status, viewsets
from django_filters.rest_framework import DjangoFilterBackend
from users.tools import get_user_from_request
from rest_framework.filters import OrderingFilter, SearchFilter
from . import serializers
from . import filters


# Create your views here.

class InventoryItemViewSet(viewsets.ModelViewSet):
    queryset = models.InventoryItem.objects.all().select_related('product', 'inventory')
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    filterset_class = filters.InventoryItemFilter
    ordering_fields = ('product__name', 'updated_at', 'expiration_date')
    ordering = ('updated_at', 'product__name', 'quantity')
    search_fields = ['product__name', 'product__barcode', 'inventory__name']

    def get_serializer_class(self):
        if self.action == 'list':
            if self.request.query_params.get('for_meal') == 'true':
                return serializers.InventoryItemMealSerializer
            return serializers.InventoryItemListSerializer

        return serializers.InventoryItemSerializer

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return super().get_queryset().filter(user=user)

    def perform_create(self, serializer):
        user = get_user_from_request(self.request)
        serializer.save(user=user)


class InventoryViewSet(viewsets.ModelViewSet):
    queryset = models.Inventory.objects.all()
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    serializer_class = serializers.InventorySerializer
    filterset_class = filters.InventoryFilter
    search_fields = ['name', 'description']
    ordering_fields = ('name', 'created_at')
    ordering = ('name', 'created_at')

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return super().get_queryset().filter(user=user)

    def perform_create(self, serializer):
        user = get_user_from_request(self.request)
        serializer.save(user=user)
