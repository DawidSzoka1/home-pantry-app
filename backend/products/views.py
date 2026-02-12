from rest_framework.decorators import action
from rest_framework.response import Response
from rest_framework.parsers import MultiPartParser, FormParser, JSONParser
from rest_framework import viewsets, status

from inventory.models import InventoryItem
from inventory.serializers import InventoryItemListSerializer
from users.tools import get_user_from_request
from . import models
from . import serializers
from . import filters
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.filters import OrderingFilter, SearchFilter
from .serializers import ProductSerializer
from .services import ProductService
import openfoodfacts


class ProductViewSet(viewsets.ModelViewSet):
    queryset = models.Product.objects.all()
    serializer_class = serializers.ProductSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    filterset_class = filters.ProductFilter
    ordering_fields = ('name', 'brand', 'quantity', 'protein')
    ordering = ('name', 'brand')
    search_fields = ['name', 'brand']

    def get_serializer_class(self):
        if self.action == 'list':
            return serializers.ProductListSerializer
        return self.serializer_class

    def get_queryset(self):
        if self.action == 'list':
            return (models.Product.objects.all().select_related('nutriments')
            .prefetch_related(
                'allergens__allergen',
                'productunitconversion_set__unit'
            ))

        return models.Product.objects.all()

    @action(detail=False, methods=['GET'], url_path='find-product/(?P<barcode>[0-9]+)')
    def get_product_by_barcode(self, request, barcode=None):
        product = models.Product.objects.filter(barcode=barcode)
        if product:
            return Response(
                {'product': ProductSerializer(product.first(), many=False, context={'request': request}).data})
        api = openfoodfacts.API(user_agent="MyFoodManagerApp/1.0")
        data = api.product.get(barcode)
        if not data or data.get('status') == 0:
            return Response({'product': None})

        product = ProductService.create_product(data, barcode)
        return Response({'product': ProductSerializer(product, many=False, context={'request': request}).data})

    @action(detail=True, methods=['POST'], url_path='upload-image')
    def upload_image(self, request, pk=None):
        """Upload or update product image."""
        product = self.get_object()
        image = request.FILES.get('image')

        if not image:
            return Response(
                {'error_code': 'IMAGE_REQUIRED', 'message': 'Image file is required'},
                status=status.HTTP_400_BAD_REQUEST
            )

        # Delete old image if exists
        if product.image:
            product.image.delete(save=False)

        serializer = self.get_serializer(product, data={'image': image}, partial=True)
        serializer.is_valid(raise_exception=True)
        serializer.save()

        return Response({
            'message': 'Image uploaded successfully',
            'image_url': serializer.data.get('image_url')
        })

    @action(detail=True, methods=['DELETE'], url_path='delete-image')
    def delete_image(self, request, pk=None):
        """Delete product image."""
        product = self.get_object()

        if product.image:
            product.image.delete(save=True)
            return Response({'message': 'Image deleted successfully'})

        return Response(
            {'error_code': 'NO_IMAGE', 'message': 'Product has no image'},
            status=status.HTTP_404_NOT_FOUND
        )

    @action(detail=True, methods=['GET'], url_path='user-product')
    def all_products(self, request, pk=None):
        product = self.get_object()
        user = get_user_from_request(request)
        inventory_items = InventoryItem.objects.filter(product=product, user=user)

        return Response(
            {
                'product': ProductSerializer(product, many=False).data,
                'instances': InventoryItemListSerializer(inventory_items, many=True).data
            }
        )


class UnitViewSet(viewsets.ReadOnlyModelViewSet):
    """ViewSet for listing units."""
    queryset = models.Unit.objects.all()
    serializer_class = serializers.UnitSerializer


class ProductUnitConversionViewSet(viewsets.ModelViewSet):
    """ViewSet for product unit conversions."""
    queryset = models.ProductUnitConversion.objects.all().select_related('unit')
    serializer_class = serializers.ProductUnitConversionSerializer
    filter_backends = (DjangoFilterBackend,)
    filterset_fields = ['product']
