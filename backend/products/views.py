from django.db import transaction
from rest_framework.decorators import action
from rest_framework.response import Response
from rest_framework.parsers import MultiPartParser, FormParser, JSONParser
from rest_framework import viewsets, status

from inventory.models import Inventory, InventoryItem
from inventory.serializers import InventoryItemListSerializer
from inventory.services import log_inventory_change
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
                'productunitconversion_set__unit',
                'additional_images',
            ))

        return models.Product.objects.prefetch_related('additional_images')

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

    @action(detail=True, methods=['POST'], url_path='add-image')
    def add_image(self, request, pk=None):
        """Upload an additional product image (back, nutrition label, etc.)."""
        product = self.get_object()
        image = request.FILES.get('image')
        if not image:
            return Response(
                {'error_code': 'IMAGE_REQUIRED', 'message': 'Image file is required'},
                status=status.HTTP_400_BAD_REQUEST,
            )

        image_type = request.data.get('image_type', models.ProductImage.ImageType.OTHER)
        if image_type not in models.ProductImage.ImageType.values:
            return Response(
                {'error_code': 'INVALID_TYPE',
                 'message': f"image_type must be one of: {', '.join(models.ProductImage.ImageType.values)}"},
                status=status.HTTP_400_BAD_REQUEST,
            )

        from utils.images import compress_image
        compressed = compress_image(image)

        order = models.ProductImage.objects.filter(product=product).count()
        product_image = models.ProductImage.objects.create(
            product=product,
            image=compressed,
            image_type=image_type,
            order=order,
        )

        return Response(
            serializers.ProductImageSerializer(product_image, context={'request': request}).data,
            status=status.HTTP_201_CREATED,
        )

    @action(detail=True, methods=['DELETE'], url_path='remove-image/(?P<image_id>[0-9]+)')
    def remove_image(self, request, pk=None, image_id=None):
        """Delete a specific additional product image by its id."""
        product = self.get_object()
        try:
            product_image = models.ProductImage.objects.get(id=image_id, product=product)
        except models.ProductImage.DoesNotExist:
            return Response(
                {'error_code': 'NOT_FOUND', 'message': 'Image not found'},
                status=status.HTTP_404_NOT_FOUND,
            )
        product_image.image.delete(save=False)
        product_image.delete()
        return Response(status=status.HTTP_204_NO_CONTENT)

    @action(detail=False, methods=['POST'], url_path='create-with-item')
    def create_with_item(self, request):
        """Create a Product with Nutriments and optionally an InventoryItem in one atomic call."""
        user = get_user_from_request(request)
        product_data = request.data.get('product')
        if not product_data or not product_data.get('name'):
            return Response(
                {'error_code': 'VALIDATION_ERROR', 'message': 'product.name is required'},
                status=status.HTTP_400_BAD_REQUEST,
            )

        nutriments_data = request.data.get('nutriments', {})
        item_data = request.data.get('inventory_item')

        # Validate inventory exists and belongs to user before creating anything
        inventory = None
        if item_data:
            inv_id = item_data.get('inventory')
            if not inv_id or not item_data.get('quantity') or not item_data.get('unit_of_measure'):
                return Response(
                    {'error_code': 'VALIDATION_ERROR',
                     'message': 'inventory_item requires: inventory, quantity, unit_of_measure'},
                    status=status.HTTP_400_BAD_REQUEST,
                )
            try:
                inventory = Inventory.objects.get(id=inv_id, user=user)
            except Inventory.DoesNotExist:
                return Response(
                    {'error_code': 'NOT_FOUND', 'message': 'Inventory not found'},
                    status=status.HTTP_404_NOT_FOUND,
                )

        with transaction.atomic():
            # Create Product
            serving_size_unit = product_data.get('serving_size_unit', 'g')
            product = models.Product.objects.create(
                name=product_data['name'],
                brand=product_data.get('brand', ''),
                barcode=product_data.get('barcode', ''),
                quantity=product_data.get('quantity', 'unknown'),
                servingSize=product_data.get('serving_size'),
                servingSize_unit=serving_size_unit,
            )

            # Create Nutriments
            models.Nutriments.objects.create(
                product=product,
                calories=nutriments_data.get('calories', 0),
                protein=nutriments_data.get('protein', 0),
                fat=nutriments_data.get('fat', 0),
                carbohydrates=nutriments_data.get('carbohydrates', 0),
                sugar=nutriments_data.get('sugar', 0),
                saturated_fat=nutriments_data.get('saturated_fat', 0),
                fiber=nutriments_data.get('fiber', 0),
                salt=nutriments_data.get('salt', 0),
                sodium=nutriments_data.get('sodium', 0),
                caffeine=nutriments_data.get('caffeine', 0),
                cholesterol=nutriments_data.get('cholesterol', 0),
                nutriscore_grade=nutriments_data.get('nutriscore_grade'),
                nova_group=nutriments_data.get('nova_group', 0),
            )

            # Create standard unit conversions
            ProductService.standard_unit(product, serving_size_unit or 'g')

            # Create InventoryItem if requested
            inventory_item = None
            if item_data and inventory:
                inventory_item = InventoryItem.objects.create(
                    inventory=inventory,
                    product=product,
                    quantity=item_data['quantity'],
                    unit_of_measure=item_data['unit_of_measure'],
                    expiration_date=item_data.get('expiration_date'),
                    user=user,
                )
                log_inventory_change(
                    user=user,
                    product=product,
                    inventory=inventory,
                    change_type='ADDED',
                    quantity_change=inventory_item.quantity,
                    quantity_after=inventory_item.quantity,
                    unit_of_measure=inventory_item.unit_of_measure,
                )

        response = {
            'product': ProductSerializer(product, context={'request': request}).data,
            'inventory_item': None,
        }
        if inventory_item:
            from inventory.serializers import InventoryItemSerializer
            response['inventory_item'] = InventoryItemSerializer(inventory_item).data

        return Response(response, status=status.HTTP_201_CREATED)

    @action(detail=True, methods=['GET'], url_path='user-product')
    def all_products(self, request, pk=None):
        product = self.get_object()
        user = get_user_from_request(request)
        inventory_items = InventoryItem.objects.filter(product=product, user=user)

        return Response(
            {
                'product': ProductSerializer(product, many=False, context={'request': request}).data,
                'instances': InventoryItemListSerializer(inventory_items, many=True, context={'request': request}).data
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
