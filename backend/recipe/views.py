import random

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
from .availability_service import (
    check_recipes_availability_batch,
    build_inventory_map_for_inventories,
    compute_coverage_score,
    build_expiring_soon_product_ids,
    compute_expiry_bonus,
)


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
        ).prefetch_related('tags', 'category', 'ingredients__product', 'ingredients__unit')

    def perform_create(self, serializer):
        user = get_user_from_request(self.request)
        recipe = serializer.save(created_by=user)
        update_recipe_cached_totals(recipe)

    def perform_update(self, serializer):
        recipe = serializer.save()
        update_recipe_cached_totals(recipe)

    def list(self, request, *args, **kwargs):
        queryset = self.filter_queryset(self.get_queryset())
        user = get_user_from_request(request)

        can_make_filter = getattr(request, '_can_make_filter', None)

        if can_make_filter is not None:
            # Must compute availability for all recipes to filter before pagination
            all_recipes = list(queryset)
            availability_map = check_recipes_availability_batch(all_recipes, user)

            if can_make_filter:
                filtered_ids = [rid for rid, data in availability_map.items() if data['can_make']]
            else:
                filtered_ids = [rid for rid, data in availability_map.items() if not data['can_make']]
            queryset = queryset.filter(id__in=filtered_ids)

        page = self.paginate_queryset(queryset)
        recipes_on_page = page if page is not None else list(queryset)

        if can_make_filter is None:
            availability_map = check_recipes_availability_batch(recipes_on_page, user)

        serializer = self.get_serializer(
            recipes_on_page, many=True,
            context={**self.get_serializer_context(), 'availability_map': availability_map}
        )

        if page is not None:
            return self.get_paginated_response(serializer.data)
        return Response(serializer.data)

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

        availability_map = check_recipes_availability_batch(recipes, user)
        return Response({
            'data': serializers.RecipeListSerializer(
                recipes, many=True,
                context={'request': request, 'availability_map': availability_map}
            ).data
        })

    @action(detail=False, methods=['POST'], url_path='generate')
    def generate(self, request):
        """
        Generate a ranked list of recipes based on selected inventories.

        Body:
        - inventory_ids: list of inventory IDs to use (empty = all user inventories)
        - count: number of recipes to generate (1-5, default 2)
        """
        from inventory.models import Inventory as InventoryModel

        user = get_user_from_request(request)

        inventory_ids = request.data.get('inventory_ids', [])
        count = request.data.get('count', 2)
        include_partial = bool(request.data.get('include_partial', False))

        if not isinstance(count, int) or count < 1 or count > 5:
            return Response(
                {'error_code': 'INVALID_COUNT', 'message': 'count must be between 1 and 5'},
                status=status.HTTP_400_BAD_REQUEST
            )

        # Validate inventory IDs belong to the user
        if inventory_ids:
            inventory_ids = list(
                InventoryModel.objects.filter(user=user, id__in=inventory_ids)
                .values_list('id', flat=True)
            )

        # Build product availability map (expired items are excluded automatically)
        inventory_map = build_inventory_map_for_inventories(user, inventory_ids)

        # Product IDs expiring within 7 days – used to boost relevant recipes
        expiring_product_ids = build_expiring_soon_product_ids(user, inventory_ids or None)

        # Get candidate recipes (public or own, not disliked by user)
        disliked_ids = models.UserRecipeInteraction.objects.filter(
            user=user, interaction_type='dislike'
        ).values_list('recipe_id', flat=True)

        candidates = models.Recipe.objects.filter(
            Q(is_public=True) | Q(created_by=user)
        ).exclude(
            id__in=disliked_ids
        ).prefetch_related('tags', 'category', 'ingredients__product', 'ingredients__unit')

        all_recipes = list(candidates)
        total_candidates = len(all_recipes)

        # Score each recipe
        service = RecommendationService(user)
        scored = []

        for recipe in all_recipes:
            # Skip recipes with disliked or allergenic ingredients
            if service._contains_disliked_ingredients(recipe):
                continue

            # Coverage score: fraction of ingredients whose required quantity is available
            coverage_score = compute_coverage_score(recipe, inventory_map)

            # By default only include recipes that can be fully made
            if not include_partial and coverage_score < 1.0:
                continue

            # Preference score from recommendation service
            preference_score = service._calculate_preference_score(recipe)

            # Expiry bonus: prioritise recipes that use soon-to-expire products
            expiry_bonus = compute_expiry_bonus(recipe, expiring_product_ids)

            # 55% coverage + 30% preference + 15% expiry urgency
            final_score = 0.55 * coverage_score + 0.30 * preference_score + 0.15 * expiry_bonus
            scored.append((recipe, final_score))

        # Sort by score descending to build a quality pool
        scored.sort(key=lambda x: x[1], reverse=True)

        # Take a pool of the best candidates (4× count, at least 12).
        # Adding random jitter to scores before the final selection means each
        # generation picks differently from the pool while still favouring
        # recipes the user is likely to enjoy.
        JITTER_STD = 0.15
        pool_size = min(max(count * 4, 12), len(scored))
        pool = scored[:pool_size]

        jittered = [
            (recipe, score + random.gauss(0, JITTER_STD))
            for recipe, score in pool
        ]
        jittered.sort(key=lambda x: x[1], reverse=True)
        top_recipes = [r for r, _ in jittered[:count]]

        availability_map = check_recipes_availability_batch(top_recipes, user)

        return Response({
            'recipes': serializers.RecipeListSerializer(
                top_recipes, many=True,
                context={'request': request, 'availability_map': availability_map}
            ).data,
            'inventory_product_count': len(inventory_map),
            'total_candidates': total_candidates,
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

        availability_map = check_recipes_availability_batch(similar, user)
        return Response({
            'data': serializers.RecipeListSerializer(
                similar, many=True,
                context={'request': request, 'availability_map': availability_map}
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
