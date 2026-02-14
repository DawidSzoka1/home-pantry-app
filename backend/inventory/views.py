from rest_framework import viewsets
from rest_framework.mixins import ListModelMixin, RetrieveModelMixin
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.filters import OrderingFilter, SearchFilter

from . import models, serializers, filters
from .services import log_inventory_change
from users.tools import get_user_from_request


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
        item = serializer.save(user=user)
        log_inventory_change(
            user=user,
            product=item.product,
            inventory=item.inventory,
            change_type='ADDED',
            quantity_change=item.quantity,
            quantity_after=item.quantity,
            unit_of_measure=item.unit_of_measure,
        )

    def perform_update(self, serializer):
        old_quantity = serializer.instance.quantity
        item = serializer.save()
        new_quantity = item.quantity

        if new_quantity != old_quantity:
            diff = new_quantity - old_quantity
            change_type = 'INCREASED' if diff > 0 else 'DECREASED'
            log_inventory_change(
                user=item.user,
                product=item.product,
                inventory=item.inventory,
                change_type=change_type,
                quantity_change=abs(diff),
                quantity_after=new_quantity,
                unit_of_measure=item.unit_of_measure,
            )

    def perform_destroy(self, instance):
        log_inventory_change(
            user=instance.user,
            product=instance.product,
            inventory=instance.inventory,
            change_type='REMOVED',
            quantity_change=instance.quantity,
            quantity_after=None,
            unit_of_measure=instance.unit_of_measure,
        )
        instance.delete()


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


class InventoryLogViewSet(ListModelMixin, RetrieveModelMixin, viewsets.GenericViewSet):
    """Read-only viewset for inventory change history."""
    queryset = models.InventoryLog.objects.all().select_related(
        'product', 'inventory', 'recipe'
    )
    serializer_class = serializers.InventoryLogSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter)
    filterset_class = filters.InventoryLogFilter
    ordering_fields = ('created_at',)
    ordering = ('-created_at',)

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return super().get_queryset().filter(user=user)
