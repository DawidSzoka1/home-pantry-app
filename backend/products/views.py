from rest_framework.decorators import action
from rest_framework.response import Response

from . import models
from . import serializers
from . import filters
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.filters import OrderingFilter
from rest_framework import viewsets
import requests
from .serializers import ProductSerializer


# Create your views here.


class ProductViewSet(viewsets.ModelViewSet):
    authentication_classes = []
    queryset = models.Product.objects.all()
    serializer_class = serializers.ProductSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter)
    filterset_class = filters.ProductFilter
    ordering_fields = ('name', 'brand', 'quantity', 'protein')
    ordering = ('name', 'brand')

    def create_product(self, data, barcode):
        product = models.Product()
        product.name = data.get('product_name')
        product.brand = data.get('brands')
        product.barcode = barcode
        product.quantity = int(data.get('product_quantity'))
        product_nutriments = data.get('nutriments', {})
        product.caffeine = product_nutriments.get('caffeine_serving')
        product.caffeine_unit = product_nutriments.get('caffeine_unit')
        product.calories = product_nutriments.get('energy-kcal_serving')
        product.calories_unit = product_nutriments.get('energy-kcal_unit')
        product.carbohydrates = product_nutriments.get('carbohydrates_serving')
        product.carbohydrates_unit = product_nutriments.get('carbohydrates_unit')
        product.protein = product_nutriments.get('proteins_serving')
        product.protein_unit = product_nutriments.get('protein_unit')
        product.sugar = product_nutriments.get('sugar_serving')
        product.sugar_unit = product_nutriments.get('sugar_unit')
        product.saturated_fat = product_nutriments.get('saturated-fat_serving')
        product.saturated_fat_unit = product_nutriments.get('saturated-fat_unit')
        product.fiber = product_nutriments.get('fiber_serving')
        product.fiber_unit = product_nutriments.get('fiber_unit')
        product.fat = product_nutriments.get('fat_serving')
        product.fat_unit = product_nutriments.get('fat_unit')
        product.salt = product_nutriments.get('salt_serving')
        product.salt_unit = product_nutriments.get('salt_unit')
        product.sodium = product_nutriments.get('sodium_serving')
        product.sodium_unit = product_nutriments.get('sodium_unit')
        product.servingSize = data.get('serving_quantity')
        product.servingSize_unit = data.get('serving_quantity_unit')
        product.save()
        return product


    @action(detail=False, methods=['GET'], url_path='find-product/(?P<barcode>[0-9]+)')
    def get_product_by_barcode(self, request, barcode=None):
        product = models.Product.objects.filter(barcode=barcode)
        if product:
            return Response({'product': ProductSerializer(product[0], many=False).data})
        url = f'https://world.openfoodfacts.org/api/v0/product/{barcode}.json'
        response = requests.get(url)
        if response.status_code == 200:
            data = response.json()
            product_found = data.get('status', 0)
            if product_found:
                product = self.create_product(data.get('product', {}), barcode)
                return Response({'product': ProductSerializer(product, many=False).data})
        return Response({'product': None})
