from . import models
from rest_framework import serializers
from utils.images import compress_image


class NutrimentsSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.Nutriments
        exclude = ['product']


class AllergenSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.Allergen
        fields = '__all__'


class UnitSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.Unit
        fields = '__all__'


class ProductSerializer(serializers.ModelSerializer):
    nutriments = NutrimentsSerializer(read_only=True)
    allergens = serializers.SerializerMethodField()
    conversions = serializers.SerializerMethodField()
    image_url = serializers.SerializerMethodField()

    class Meta:
        model = models.Product
        fields = '__all__'

    def get_allergens(self, obj):
        allergens = [pa.allergen for pa in obj.allergens.all()]
        return AllergenSerializer(allergens, many=True).data

    def get_conversions(self, obj):
        conversions = models.ProductUnitConversion.objects.filter(product=obj)
        return {c.unit.name: c.weight for c in conversions}

    def get_image_url(self, obj):
        if obj.image:
            request = self.context.get('request')
            if request:
                return request.build_absolute_uri(obj.image.url)
            return obj.image.url
        return None

    def validate_image(self, value):
        if value:
            return compress_image(value)
        return value


class ProductListSerializer(serializers.ModelSerializer):
    image_url = serializers.SerializerMethodField()

    class Meta:
        model = models.Product
        fields = ['id', 'name', 'quantity', 'image', 'image_url']

    def get_image_url(self, obj):
        if obj.image:
            request = self.context.get('request')
            if request:
                return request.build_absolute_uri(obj.image.url)
            return obj.image.url
        return None
