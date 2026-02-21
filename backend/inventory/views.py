from datetime import timedelta

from django.db.models import Count, Sum, F, DecimalField
from django.utils import timezone
from rest_framework import viewsets, status
from rest_framework.decorators import action
from rest_framework.mixins import ListModelMixin, RetrieveModelMixin
from rest_framework.response import Response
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
        if self.action in ('create', 'update', 'partial_update'):
            return serializers.InventoryItemWriteSerializer
        if self.action == 'list':
            if self.request.query_params.get('for_meal') == 'true':
                return serializers.InventoryItemMealSerializer
            return serializers.InventoryItemListSerializer

        return serializers.InventoryItemSerializer

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return super().get_queryset().filter(user=user, product__isnull=False)

    def create(self, request, *args, **kwargs):
        write_serializer = self.get_serializer(data=request.data)
        write_serializer.is_valid(raise_exception=True)
        self.perform_create(write_serializer)
        # Return rich response with nested product data
        read_serializer = serializers.InventoryItemSerializer(write_serializer.instance)
        return Response(read_serializer.data, status=status.HTTP_201_CREATED)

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

    def update(self, request, *args, **kwargs):
        partial = kwargs.pop('partial', False)
        instance = self.get_object()
        write_serializer = self.get_serializer(instance, data=request.data, partial=partial)
        write_serializer.is_valid(raise_exception=True)
        self.perform_update(write_serializer)
        read_serializer = serializers.InventoryItemSerializer(write_serializer.instance)
        return Response(read_serializer.data)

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

    @action(detail=True, methods=['GET'], url_path='stats', url_name='stats')
    def stats(self, request, pk=None):
        user = get_user_from_request(request)
        inventory = self.get_object()
        today = timezone.now().date()
        expiring_threshold = today + timedelta(days=3)
        thirty_days_ago = timezone.now() - timedelta(days=30)

        items = models.InventoryItem.objects.filter(
            inventory=inventory, user=user, product__isnull=False
        ).select_related('product__nutriments')

        # --- Summary ---
        total_items = items.count()
        unique_products = items.values('product').distinct().count()

        expired_count = items.filter(
            expiration_date__lt=today
        ).count()

        expiring_soon_count = items.filter(
            expiration_date__gte=today,
            expiration_date__lte=expiring_threshold,
        ).count()

        nearest_item = items.filter(
            expiration_date__gte=today
        ).order_by('expiration_date').select_related('product').first()

        summary = {
            'total_items': total_items,
            'unique_products': unique_products,
            'expired_count': expired_count,
            'expiring_soon_count': expiring_soon_count,
            'earliest_expiration': nearest_item.expiration_date if nearest_item else None,
            'nearest_expiring_product': nearest_item.product.name if nearest_item and nearest_item.product else None,
        }

        # --- Nutrition estimate (items with gram-based units) ---
        gram_units = ('g', 'gram', 'grams', 'ml', 'milliliter')
        nutrition_qs = items.filter(
            unit_of_measure__in=gram_units,
            product__nutriments__isnull=False,
        ).aggregate(
            total_calories=Sum(
                F('quantity') * F('product__nutriments__calories') / 100,
                output_field=DecimalField(max_digits=12, decimal_places=1),
            ),
            total_protein=Sum(
                F('quantity') * F('product__nutriments__protein') / 100,
                output_field=DecimalField(max_digits=12, decimal_places=1),
            ),
            total_fat=Sum(
                F('quantity') * F('product__nutriments__fat') / 100,
                output_field=DecimalField(max_digits=12, decimal_places=1),
            ),
            total_carbohydrates=Sum(
                F('quantity') * F('product__nutriments__carbohydrates') / 100,
                output_field=DecimalField(max_digits=12, decimal_places=1),
            ),
        )

        # --- Top products (by item count, max 5) ---
        top_products_qs = (
            items.values('product__id', 'product__name')
            .annotate(
                item_count=Count('id'),
                total_quantity=Sum('quantity'),
            )
            .order_by('-item_count')[:5]
        )
        top_products = []
        for tp in top_products_qs:
            first_item = items.filter(product_id=tp['product__id']).first()
            top_products.append({
                'product_id': tp['product__id'],
                'product_name': tp['product__name'],
                'item_count': tp['item_count'],
                'total_quantity': tp['total_quantity'],
                'unit': first_item.unit_of_measure if first_item else 'g',
            })

        # --- Activity (last 30 days from InventoryLog) ---
        logs = models.InventoryLog.objects.filter(
            inventory=inventory, user=user,
        )
        recent_logs = logs.filter(created_at__gte=thirty_days_ago)

        activity = {
            'items_added_last_30_days': recent_logs.filter(change_type='ADDED').count(),
            'items_removed_last_30_days': recent_logs.filter(change_type='REMOVED').count(),
            'recipes_used_last_30_days': recent_logs.filter(change_type='RECIPE_USED').count(),
            'last_activity_date': logs.order_by('-created_at').values_list('created_at', flat=True).first(),
        }

        # --- NutriScore distribution ---
        nutriscore_qs = (
            items.values('product__nutriments__nutriscore_grade')
            .annotate(count=Count('id'))
        )
        nutriscore = {'A': 0, 'B': 0, 'C': 0, 'D': 0, 'E': 0, 'unknown': 0}
        for entry in nutriscore_qs:
            grade = entry['product__nutriments__nutriscore_grade']
            if grade and grade.upper() in nutriscore:
                nutriscore[grade.upper()] += entry['count']
            else:
                nutriscore['unknown'] += entry['count']

        data = {
            'summary': summary,
            'nutrition_estimate': nutrition_qs,
            'top_products': top_products,
            'activity': activity,
            'nutriscore_distribution': nutriscore,
        }

        serializer = serializers.InventoryStatsSerializer(data)
        return Response(serializer.data)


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
