from . import models
from rest_framework import serializers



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

    class Meta:
        model = models.Product
        fields = '__all__'


    def get_allergens(self, obj):
        allergens = [pa.allergen for pa in obj.allergens.all()]
        return AllergenSerializer(allergens, many=True).data

    def get_conversions(self, obj):
        conversions = models.ProductUnitConversion.objects.filter(product=obj)
        return {c.unit.name: c.weight for c in conversions}