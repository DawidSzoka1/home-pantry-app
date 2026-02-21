from utils.serializers import ImageSerializer
from . import models
from rest_framework import serializers
from utils.images import compress_image
from products.serializers import UnitSerializer, ProductListSerializer
from products.models import Unit
from .nutrition_service import calculate_recipe_nutrition


# ============== RECIPE SERIALIZERS ==============

class RecipeCategorySerializer(serializers.ModelSerializer):
    class Meta:
        model = models.RecipeCategory
        fields = '__all__'


class RecipeTagSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.RecipeTag
        fields = '__all__'


class RecipeSerializer(ImageSerializer):
    ingredients = serializers.SerializerMethodField()
    nutrition = serializers.SerializerMethodField()
    availability = serializers.SerializerMethodField()
    category = RecipeCategorySerializer(read_only=True)
    category_id = serializers.PrimaryKeyRelatedField(
        queryset=models.RecipeCategory.objects.all(),
        source='category',
        write_only=True,
        required=False,
        allow_null=True
    )
    tags = RecipeTagSerializer(many=True, read_only=True)
    tag_ids = serializers.PrimaryKeyRelatedField(
        queryset=models.RecipeTag.objects.all(),
        source='tags',
        write_only=True,
        many=True,
        required=False
    )

    class Meta:
        model = models.Recipe
        fields = '__all__'

    def get_ingredients(self, obj):
        ingredients = obj.ingredients.all()
        return IngredientSerializer(ingredients, many=True, context=self.context).data

    def get_nutrition(self, obj):
        return calculate_recipe_nutrition(obj)

    def get_availability(self, obj):
        request = self.context.get('request')
        if not request or not request.user or not request.user.is_authenticated:
            return None
        from .availability_service import build_user_inventory_map, check_recipe_availability
        from users.tools import get_user_from_request
        user = get_user_from_request(request)
        inventory_map = build_user_inventory_map(user)
        return check_recipe_availability(obj, inventory_map)

    def validate_image(self, value):
        if value:
            return compress_image(value)
        return value


class RecipeListSerializer(ImageSerializer):
    category = RecipeCategorySerializer(read_only=True)
    tags = RecipeTagSerializer(many=True, read_only=True)
    can_make = serializers.SerializerMethodField()
    missing_ingredients_count = serializers.SerializerMethodField()

    class Meta:
        model = models.Recipe
        fields = [
            'id', 'name', 'image', 'description', 'image_url',
            'cook_time_minutes', 'servings', 'difficulty',
            'category', 'tags', 'total_calories', 'total_protein',
            'total_carbs', 'total_fat',
            'can_make', 'missing_ingredients_count',
        ]

    def get_can_make(self, obj):
        availability = self.context.get('availability_map', {})
        data = availability.get(obj.id)
        return data['can_make'] if data else None

    def get_missing_ingredients_count(self, obj):
        availability = self.context.get('availability_map', {})
        data = availability.get(obj.id)
        return data['missing_ingredients_count'] if data else None


class IngredientSerializer(serializers.ModelSerializer):
    unit = UnitSerializer(read_only=True)
    unit_id = serializers.PrimaryKeyRelatedField(
        queryset=Unit.objects.all(),
        source='unit',
        write_only=True
    )
    product_details = ProductListSerializer(source='product', read_only=True)

    class Meta:
        model = models.Ingredient
        fields = ['id', 'amount', 'unit', 'unit_id', 'product', 'product_details']


# ============== RECOMMENDATION SERIALIZERS ==============

class UserRecipeInteractionSerializer(serializers.ModelSerializer):
    recipe_details = RecipeListSerializer(source='recipe', read_only=True)

    class Meta:
        model = models.UserRecipeInteraction
        fields = ['id', 'recipe', 'recipe_details', 'interaction_type', 'rating', 'created_at', 'updated_at']
        read_only_fields = ['id', 'created_at', 'updated_at']


class RecipeInteractionCreateSerializer(serializers.Serializer):
    """Serializer for creating/updating recipe interactions"""
    interaction_type = serializers.ChoiceField(
        choices=['view', 'like', 'dislike', 'cook', 'save']
    )
    rating = serializers.IntegerField(min_value=1, max_value=5, required=False, allow_null=True)


class UserProductPreferenceSerializer(serializers.ModelSerializer):
    product_details = ProductListSerializer(source='product', read_only=True)

    class Meta:
        model = models.UserProductPreference
        fields = ['id', 'product', 'product_details', 'preference', 'created_at']
        read_only_fields = ['id', 'created_at']


class UserCategoryPreferenceSerializer(serializers.ModelSerializer):
    category_details = RecipeCategorySerializer(source='category', read_only=True)

    class Meta:
        model = models.UserCategoryPreference
        fields = ['id', 'category', 'category_details', 'weight', 'created_at', 'updated_at']
        read_only_fields = ['id', 'created_at', 'updated_at']


class UserTagPreferenceSerializer(serializers.ModelSerializer):
    tag_details = RecipeTagSerializer(source='tag', read_only=True)

    class Meta:
        model = models.UserTagPreference
        fields = ['id', 'tag', 'tag_details', 'weight', 'created_at', 'updated_at']
        read_only_fields = ['id', 'created_at', 'updated_at']


class UserAllergenPreferenceSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.UserAllergenPreference
        fields = ['id', 'allergen', 'created_at']
        read_only_fields = ['id', 'created_at']


class UserDietaryProfileSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.UserDietaryProfile
        fields = [
            'id',
            'is_vegetarian', 'is_vegan', 'is_gluten_free',
            'is_dairy_free', 'is_low_carb', 'is_high_protein',
            'preferred_cook_time_max', 'preferred_difficulty',
            'target_calories_min', 'target_calories_max',
            'created_at', 'updated_at'
        ]
        read_only_fields = ['id', 'created_at', 'updated_at']


class RecommendationRequestSerializer(serializers.Serializer):
    """Serializer for recommendation request parameters"""
    limit = serializers.IntegerField(min_value=1, max_value=50, default=10)
    exclude_cooked = serializers.BooleanField(default=True)


class SimilarRecipesRequestSerializer(serializers.Serializer):
    """Serializer for similar recipes request parameters"""
    limit = serializers.IntegerField(min_value=1, max_value=20, default=5)
