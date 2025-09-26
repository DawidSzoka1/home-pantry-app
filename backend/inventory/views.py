from django.shortcuts import render

from . import models
from rest_framework import status, viewsets
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.filters import OrderingFilter
from . import serializers
from . import filters


# Create your views here.

class InventoryItemViewSet(viewsets.ModelViewSet):
    queryset = models.InventoryItem.objects.all()
    serializer_class = serializers.InventoryItemSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter)
    filterset_class = filters.InventoryItemFilter
    ordering_fields = ('product__name', 'updated_at')
    ordering = ('updated_at', 'product__name', 'quantity')


class InventoryViewSet(viewsets.ModelViewSet):
    queryset = models.Inventory.objects.all()
    filter_backends = (DjangoFilterBackend, OrderingFilter)
    serializer_class = serializers.InventorySerializer
    filterset_class = filters.InventoryFilter
    ordering_fields = ('name', 'created_at')
    ordering = ('name', 'created_at')
