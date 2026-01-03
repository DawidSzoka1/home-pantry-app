from rest_framework.decorators import action
from rest_framework.response import Response

from . import models
from . import serializers
from . import filters
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.filters import OrderingFilter, SearchFilter
from rest_framework import viewsets
import requests
from .serializers import ProductSerializer
from .services import ProductService
import openfoodfacts

# Create your views here.


class ProductViewSet(viewsets.ModelViewSet):
    authentication_classes = []
    queryset = models.Product.objects.all()
    serializer_class = serializers.ProductSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    filterset_class = filters.ProductFilter
    ordering_fields = ('name', 'brand', 'quantity', 'protein')
    ordering = ('name', 'brand')
    search_fields = ['name', 'brand']

    def get_queryset(self):
        return (models.Product.objects.all().select_related('nutriments')
        .prefetch_related(
            'product_allergens__allergen',
            'conversions__unit'
        ))

    @action(detail=False, methods=['GET'], url_path='find-product/(?P<barcode>[0-9]+)')
    def get_product_by_barcode(self, request, barcode=None):
        product = models.Product.objects.filter(barcode=barcode)
        if product:
            return Response({'product': ProductSerializer(product.first(), many=False).data})
        api = openfoodfacts.API(user_agent="MyFoodManagerApp/1.0")
        data = api.product.get(barcode)
        print(data)
        if not data or data.get('status') == 0:
            return Response({'product': None})

        product = ProductService.create_product(data, barcode)
        return Response({'product': ProductSerializer(product, many=False).data})

