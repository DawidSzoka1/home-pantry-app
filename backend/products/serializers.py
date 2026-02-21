from . import models
from rest_framework import serializers
from utils.images import compress_image
from utils.serializers import ImageSerializer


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


class ProductUnitConversionSerializer(serializers.ModelSerializer):
    unit = UnitSerializer(read_only=True)
    unit_id = serializers.PrimaryKeyRelatedField(
        queryset=models.Unit.objects.all(),
        source='unit',
        write_only=True
    )

    class Meta:
        model = models.ProductUnitConversion
        fields = ['id', 'product', 'unit', 'unit_id', 'weight']
        read_only_fields = ['id']


class ProductImageSerializer(serializers.ModelSerializer):
    image_url = serializers.SerializerMethodField()

    class Meta:
        model = models.ProductImage
        fields = ['id', 'image', 'image_type', 'order', 'image_url']
        read_only_fields = ['id']

    def get_image_url(self, obj):
        request = self.context.get('request')
        if obj.image:
            if request:
                return request.build_absolute_uri(obj.image.url)
            return obj.image.url
        return None


class ProductSerializer(ImageSerializer):
    nutriments = NutrimentsSerializer(read_only=True)
    allergens = serializers.SerializerMethodField()
    conversions = serializers.SerializerMethodField()
    additional_images = ProductImageSerializer(many=True, read_only=True)

    class Meta:
        model = models.Product
        fields = '__all__'

    def get_allergens(self, obj):
        allergens = [pa.allergen for pa in obj.allergens.all()]
        return AllergenSerializer(allergens, many=True).data

    def get_conversions(self, obj):
        conversions = models.ProductUnitConversion.objects.filter(product=obj)
        return {c.unit.name: c.weight for c in conversions}

    def validate_image(self, value):
        if value:
            return compress_image(value)
        return value


class ProductMealSerializer(ImageSerializer):
    nutriments = NutrimentsSerializer(read_only=True)
    conversions = serializers.SerializerMethodField()
    additional_images = ProductImageSerializer(many=True, read_only=True)

    class Meta:
        model = models.Product
        fields = ['id', 'name', 'brand', 'barcode', 'quantity', 'image', 'image_url',
                  'additional_images', 'nutriments', 'servingSize', 'servingSize_unit', 'conversions']

    def get_conversions(self, obj):
        conversions = models.ProductUnitConversion.objects.filter(product=obj)
        return {c.unit.name: c.weight for c in conversions}


class ProductListSerializer(ImageSerializer):
    class Meta:
        model = models.Product
        fields = ['id', 'name', 'quantity', 'image', 'image_url']
