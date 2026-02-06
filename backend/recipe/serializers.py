from utils.serializers import ImageSerializer
from . import models
from rest_framework import serializers
from utils.images import compress_image
from products.serializers import UnitSerializer
from products.models import Unit


class RecipeSerializer(ImageSerializer):
    ingredients = serializers.SerializerMethodField()

    class Meta:
        model = models.Recipe
        fields = '__all__'

    def get_ingredients(self, obj):
        ingredients = obj.ingredients.all()
        return IngredientSerializer(ingredients, many=True).data

    def validate_image(self, value):
        if value:
            return compress_image(value)
        return value


class RecipeListSerializer(ImageSerializer):
    class Meta:
        model = models.Recipe
        fields = ['id', 'name', 'image', 'description', 'image_url', 'cook_time_minutes', 'servings']




class IngredientSerializer(serializers.ModelSerializer):
    unit = UnitSerializer(read_only=True)
    unit_id = serializers.PrimaryKeyRelatedField(
        queryset=Unit.objects.all(),
        source='unit',
        write_only=True
    )

    class Meta:
        model = models.Ingredient
        fields = ['id', 'amount', 'unit', 'unit_id', 'product']
