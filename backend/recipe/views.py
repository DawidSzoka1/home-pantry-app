from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.filters import OrderingFilter, SearchFilter
from rest_framework.decorators import action
from rest_framework.response import Response
from rest_framework.parsers import MultiPartParser, FormParser, JSONParser
from rest_framework import viewsets, status
from django.db.models import Q

from users.tools import get_user_from_request
from . import models
from . import serializers
from . import filters
from .recommendation_service import RecommendationService
from .nutrition_service import update_recipe_cached_totals


class RecipeViewSet(viewsets.ModelViewSet):
    queryset = models.Recipe.objects.all()
    serializer_class = serializers.RecipeSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    filterset_class = filters.RecipeFilter
    ordering_fields = ('name', 'cook_time_minutes', 'last_used_at', 'usage')
    ordering = ('name',)
    search_fields = ['name', 'description']

    def get_serializer_class(self):
        if self.action == 'list':
            return serializers.RecipeListSerializer
        elif self.action == 'retrieve':
            return serializers.RecipeSerializer
        return self.serializer_class

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return super().get_queryset().filter(
            Q(is_public=True) | Q(created_by=user)
        ).prefetch_related('tags', 'category')

    def perform_create(self, serializer):
        user = get_user_from_request(self.request)
        recipe = serializer.save(created_by=user)
        update_recipe_cached_totals(recipe)

    def perform_update(self, serializer):
        recipe = serializer.save()
        update_recipe_cached_totals(recipe)

    @action(detail=True, methods=['POST'], url_path='recalculate-nutrition')
    def recalculate_nutrition(self, request, pk=None):
        """Recalculate cached nutritional totals from ingredients."""
        recipe = self.get_object()
        update_recipe_cached_totals(recipe)
        recipe.refresh_from_db()
        return Response({
            'message': 'Nutrition recalculated',
            'total_calories': recipe.total_calories,
            'total_protein': recipe.total_protein,
            'total_carbs': recipe.total_carbs,
            'total_fat': recipe.total_fat,
        })

    @action(detail=True, methods=['POST'], url_path='upload-image')
    def upload_image(self, request, pk=None):
        """Upload or update recipe image."""
        recipe = self.get_object()
        image = request.FILES.get('image')

        if not image:
            return Response(
                {'error_code': 'IMAGE_REQUIRED', 'message': 'Image file is required'},
                status=status.HTTP_400_BAD_REQUEST
            )

        if recipe.image:
            recipe.image.delete(save=False)

        serializer = self.get_serializer(recipe, data={'image': image}, partial=True)
        serializer.is_valid(raise_exception=True)
        serializer.save()

        return Response({
            'message': 'Image uploaded successfully',
            'image_url': serializer.data.get('image_url')
        })

    @action(detail=True, methods=['DELETE'], url_path='delete-image')
    def delete_image(self, request, pk=None):
        """Delete recipe image."""
        recipe = self.get_object()

        if recipe.image:
            recipe.image.delete(save=True)
            return Response({'message': 'Image deleted successfully'})

        return Response(
            {'error_code': 'NO_IMAGE', 'message': 'Recipe has no image'},
            status=status.HTTP_404_NOT_FOUND
        )

    # ============== RECOMMENDATION ENDPOINTS ==============

    @action(detail=False, methods=['GET'], url_path='recommend')
    def recommend(self, request):
        """
        Get personalized recipe recommendations for the current user.

        Query params:
        - limit: number of recipes (default 10, max 50)
        - exclude_cooked: exclude already cooked recipes (default true)
        """
        user = get_user_from_request(request)

        # Parse parameters
        param_serializer = serializers.RecommendationRequestSerializer(data=request.query_params)
        param_serializer.is_valid(raise_exception=True)
        params = param_serializer.validated_data

        # Get recommendations
        service = RecommendationService(user)
        recipes = service.get_recommendations(
            limit=params['limit'],
            exclude_cooked=params['exclude_cooked']
        )

        return Response({
            'data': serializers.RecipeListSerializer(
                recipes, many=True, context={'request': request}
            ).data
        })

    @action(detail=True, methods=['GET'], url_path='similar')
    def similar_recipes(self, request, pk=None):
        """
        Get recipes similar to the specified recipe.

        Query params:
        - limit: number of similar recipes (default 5, max 20)
        """
        user = get_user_from_request(request)
        recipe = self.get_object()

        # Parse parameters
        param_serializer = serializers.SimilarRecipesRequestSerializer(data=request.query_params)
        param_serializer.is_valid(raise_exception=True)
        params = param_serializer.validated_data

        # Get similar recipes
        service = RecommendationService(user)
        similar = service.get_similar_recipes(recipe, limit=params['limit'])

        return Response({
            'data': serializers.RecipeListSerializer(
                similar, many=True, context={'request': request}
            ).data
        })

    @action(detail=True, methods=['POST'], url_path='interact')
    def interact(self, request, pk=None):
        """
        Record user interaction with a recipe.

        Body:
        - interaction_type: 'view', 'like', 'dislike', 'cook', 'save'
        - rating: optional 1-5 star rating
        """
        user = get_user_from_request(request)
        recipe = self.get_object()

        serializer = serializers.RecipeInteractionCreateSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)

        service = RecommendationService(user)
        interaction = service.record_interaction(
            recipe=recipe,
            interaction_type=serializer.validated_data['interaction_type'],
            rating=serializer.validated_data.get('rating')
        )

        return Response({
            'message': f"Interaction '{interaction.interaction_type}' recorded",
            'data': serializers.UserRecipeInteractionSerializer(interaction).data
        }, status=status.HTTP_201_CREATED)

    @action(detail=True, methods=['DELETE'], url_path='interact/(?P<interaction_type>\\w+)')
    def remove_interaction(self, request, pk=None, interaction_type=None):
        """Remove a specific interaction type from a recipe."""
        user = get_user_from_request(request)
        recipe = self.get_object()

        deleted, _ = models.UserRecipeInteraction.objects.filter(
            user=user,
            recipe=recipe,
            interaction_type=interaction_type
        ).delete()

        if deleted:
            return Response({'message': f"Interaction '{interaction_type}' removed"})

        return Response(
            {'error_code': 'INTERACTION_NOT_FOUND', 'message': 'Interaction not found'},
            status=status.HTTP_404_NOT_FOUND
        )


class IngredientViewSet(viewsets.ModelViewSet):
    queryset = models.Ingredient.objects.all()
    serializer_class = serializers.IngredientSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    filterset_class = filters.IngredientFilter
    ordering_fields = ('product__name',)
    ordering = ('amount',)
    search_fields = ['product__name', 'product__brand']

    def _recalculate_related_recipes(self, ingredient):
        for recipe in ingredient.recipes.all():
            update_recipe_cached_totals(recipe)

    def perform_create(self, serializer):
        ingredient = serializer.save()
        self._recalculate_related_recipes(ingredient)

    def perform_update(self, serializer):
        ingredient = serializer.save()
        self._recalculate_related_recipes(ingredient)

    def perform_destroy(self, instance):
        recipes = list(instance.recipes.all())
        instance.delete()
        for recipe in recipes:
            update_recipe_cached_totals(recipe)


class RecipeCategoryViewSet(viewsets.ModelViewSet):
    """Manage recipe categories"""
    queryset = models.RecipeCategory.objects.all()
    serializer_class = serializers.RecipeCategorySerializer
    filter_backends = (SearchFilter,)
    search_fields = ['name', 'name_pl']


class RecipeTagViewSet(viewsets.ModelViewSet):
    """Manage recipe tags"""
    queryset = models.RecipeTag.objects.all()
    serializer_class = serializers.RecipeTagSerializer
    filter_backends = (SearchFilter,)
    search_fields = ['name', 'name_pl']


# ============== USER PREFERENCE VIEWS ==============

class UserRecipeInteractionViewSet(viewsets.ModelViewSet):
    """View and manage user's recipe interactions (likes, saves, etc.)"""
    serializer_class = serializers.UserRecipeInteractionSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter)
    filterset_fields = ['interaction_type', 'recipe']
    ordering_fields = ('created_at', 'updated_at')
    ordering = ('-created_at',)

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return models.UserRecipeInteraction.objects.filter(user=user).select_related('recipe')

    @action(detail=False, methods=['GET'], url_path='liked')
    def liked_recipes(self, request):
        """Get all recipes user has liked"""
        user = get_user_from_request(request)
        interactions = models.UserRecipeInteraction.objects.filter(
            user=user, interaction_type='like'
        ).select_related('recipe')
        return Response({
            'data': serializers.UserRecipeInteractionSerializer(interactions, many=True).data
        })

    @action(detail=False, methods=['GET'], url_path='saved')
    def saved_recipes(self, request):
        """Get all recipes user has saved"""
        user = get_user_from_request(request)
        interactions = models.UserRecipeInteraction.objects.filter(
            user=user, interaction_type='save'
        ).select_related('recipe')
        return Response({
            'data': serializers.UserRecipeInteractionSerializer(interactions, many=True).data
        })

    @action(detail=False, methods=['GET'], url_path='cooked')
    def cooked_recipes(self, request):
        """Get all recipes user has cooked"""
        user = get_user_from_request(request)
        interactions = models.UserRecipeInteraction.objects.filter(
            user=user, interaction_type='cook'
        ).select_related('recipe')
        return Response({
            'data': serializers.UserRecipeInteractionSerializer(interactions, many=True).data
        })


class UserProductPreferenceViewSet(viewsets.ModelViewSet):
    """Manage user's product preferences (like/dislike ingredients)"""
    serializer_class = serializers.UserProductPreferenceSerializer
    filter_backends = (DjangoFilterBackend,)
    filterset_fields = ['preference', 'product']

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return models.UserProductPreference.objects.filter(user=user).select_related('product')

    def perform_create(self, serializer):
        user = get_user_from_request(self.request)
        serializer.save(user=user)

    @action(detail=False, methods=['POST'], url_path='bulk')
    def bulk_update(self, request):
        """
        Bulk update product preferences.

        Body: { "preferences": [{"product": 1, "preference": "like"}, ...] }
        """
        user = get_user_from_request(request)
        preferences = request.data.get('preferences', [])

        created = []
        for pref in preferences:
            obj, _ = models.UserProductPreference.objects.update_or_create(
                user=user,
                product_id=pref['product'],
                defaults={'preference': pref['preference']}
            )
            created.append(obj)

        return Response({
            'message': f'{len(created)} preferences updated',
            'data': serializers.UserProductPreferenceSerializer(created, many=True).data
        })


class UserCategoryPreferenceViewSet(viewsets.ModelViewSet):
    """Manage user's category preferences"""
    serializer_class = serializers.UserCategoryPreferenceSerializer

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return models.UserCategoryPreference.objects.filter(user=user).select_related('category')

    def perform_create(self, serializer):
        user = get_user_from_request(self.request)
        serializer.save(user=user)


class UserTagPreferenceViewSet(viewsets.ModelViewSet):
    """Manage user's tag preferences"""
    serializer_class = serializers.UserTagPreferenceSerializer

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return models.UserTagPreference.objects.filter(user=user).select_related('tag')

    def perform_create(self, serializer):
        user = get_user_from_request(self.request)
        serializer.save(user=user)


class UserAllergenPreferenceViewSet(viewsets.ModelViewSet):
    """Manage allergens user wants to avoid"""
    serializer_class = serializers.UserAllergenPreferenceSerializer

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return models.UserAllergenPreference.objects.filter(user=user)

    def perform_create(self, serializer):
        user = get_user_from_request(self.request)
        serializer.save(user=user)

    @action(detail=False, methods=['POST'], url_path='bulk')
    def bulk_set(self, request):
        """
        Set all allergens to avoid (replaces existing).

        Body: { "allergen_ids": [1, 2, 3] }
        """
        user = get_user_from_request(request)
        allergen_ids = request.data.get('allergen_ids', [])

        # Delete existing
        models.UserAllergenPreference.objects.filter(user=user).delete()

        # Create new
        created = []
        for allergen_id in allergen_ids:
            obj = models.UserAllergenPreference.objects.create(
                user=user,
                allergen_id=allergen_id
            )
            created.append(obj)

        return Response({
            'message': f'{len(created)} allergens set',
            'data': serializers.UserAllergenPreferenceSerializer(created, many=True).data
        })


class UserDietaryProfileViewSet(viewsets.ModelViewSet):
    """Manage user's dietary profile"""
    serializer_class = serializers.UserDietaryProfileSerializer

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return models.UserDietaryProfile.objects.filter(user=user)

    def get_object(self):
        user = get_user_from_request(self.request)
        obj, _ = models.UserDietaryProfile.objects.get_or_create(user=user)
        return obj

    def list(self, request, *args, **kwargs):
        """Get or create dietary profile"""
        obj = self.get_object()
        serializer = self.get_serializer(obj)
        return Response(serializer.data)

    def create(self, request, *args, **kwargs):
        """Create or update dietary profile"""
        user = get_user_from_request(request)
        obj, created = models.UserDietaryProfile.objects.get_or_create(user=user)

        serializer = self.get_serializer(obj, data=request.data, partial=True)
        serializer.is_valid(raise_exception=True)
        serializer.save()

        return Response(serializer.data, status=status.HTTP_201_CREATED if created else status.HTTP_200_OK)
