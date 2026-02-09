"""
Recipe Recommendation Service

This service provides recipe recommendations using a hybrid approach:
1. Content-based filtering - similarity based on ingredients, category, tags
2. User preference filtering - respecting likes/dislikes, dietary restrictions
3. Collaborative filtering - recipes liked by similar users
4. Popularity-based - trending and highly rated recipes

Usage:
    from recipe.recommendation_service import RecommendationService

    service = RecommendationService(user)
    recommended = service.get_recommendations(limit=10)
    similar = service.get_similar_recipes(recipe, limit=5)
"""

from collections import defaultdict
from decimal import Decimal
from typing import List, Set, Dict, Optional
from django.db.models import Q, Count, Avg, F
from django.utils import timezone
from datetime import timedelta

from recipe.models import (
    Recipe, Ingredient, IngredientRecipe,
    UserRecipeInteraction, UserProductPreference,
    UserCategoryPreference, UserTagPreference,
    UserAllergenPreference, UserDietaryProfile,
    RecipeCategory, RecipeTag
)


class RecommendationService:
    """
    Hybrid recommendation engine for recipes.

    Scoring weights (configurable):
    - Content similarity: 0.3
    - User preferences: 0.25
    - Collaborative: 0.25
    - Popularity: 0.2
    """

    # Scoring weights
    WEIGHT_CONTENT = 0.30
    WEIGHT_PREFERENCES = 0.25
    WEIGHT_COLLABORATIVE = 0.25
    WEIGHT_POPULARITY = 0.20

    # Interaction scores for collaborative filtering
    INTERACTION_SCORES = {
        'like': 1.0,
        'cook': 0.8,
        'save': 0.6,
        'view': 0.2,
        'dislike': -1.0,
    }

    def __init__(self, user):
        self.user = user
        self._cache = {}
        self._load_user_preferences()

    def _load_user_preferences(self):
        """Load all user preferences into memory for fast access."""
        # Products user dislikes or is allergic to
        self.disliked_products = set(
            UserProductPreference.objects.filter(
                user=self.user,
                preference__in=['dislike', 'allergic']
            ).values_list('product_id', flat=True)
        )

        # Products user likes
        self.liked_products = set(
            UserProductPreference.objects.filter(
                user=self.user,
                preference='like'
            ).values_list('product_id', flat=True)
        )

        # Allergens to avoid
        self.avoided_allergens = set(
            UserAllergenPreference.objects.filter(
                user=self.user
            ).values_list('allergen_id', flat=True)
        )

        # Category preferences (category_id -> weight)
        self.category_weights = dict(
            UserCategoryPreference.objects.filter(
                user=self.user
            ).values_list('category_id', 'weight')
        )

        # Tag preferences (tag_id -> weight)
        self.tag_weights = dict(
            UserTagPreference.objects.filter(
                user=self.user
            ).values_list('tag_id', 'weight')
        )

        # Recipes user has interacted with
        self.user_interactions = dict(
            UserRecipeInteraction.objects.filter(
                user=self.user
            ).values_list('recipe_id', 'interaction_type')
        )

        # Dietary profile
        try:
            self.dietary_profile = UserDietaryProfile.objects.get(user=self.user)
        except UserDietaryProfile.DoesNotExist:
            self.dietary_profile = None

    def get_recommendations(self, limit: int = 10, exclude_cooked: bool = True) -> List[Recipe]:
        """
        Get personalized recipe recommendations for the user.

        Args:
            limit: Maximum number of recipes to return
            exclude_cooked: Whether to exclude recipes user has already cooked

        Returns:
            List of recommended Recipe objects, sorted by score
        """
        # Get candidate recipes
        candidates = self._get_candidate_recipes(exclude_cooked)

        if not candidates:
            # Fallback to popular recipes
            return self._get_popular_recipes(limit)

        # Score each candidate
        scored_recipes = []
        for recipe in candidates:
            score = self._calculate_recommendation_score(recipe)
            if score > 0:
                scored_recipes.append((recipe, score))

        # Sort by score descending
        scored_recipes.sort(key=lambda x: x[1], reverse=True)

        # Return top recipes
        return [recipe for recipe, score in scored_recipes[:limit]]

    def get_similar_recipes(self, recipe: Recipe, limit: int = 5) -> List[Recipe]:
        """
        Find recipes similar to a given recipe.

        Similarity is based on:
        - Shared ingredients (Jaccard similarity)
        - Same category
        - Shared tags
        - Similar cook time
        - Similar nutritional profile

        Args:
            recipe: The recipe to find similar ones for
            limit: Maximum number of similar recipes to return

        Returns:
            List of similar Recipe objects, sorted by similarity score
        """
        # Get recipe's ingredients
        recipe_products = self._get_recipe_products(recipe)
        recipe_tags = set(recipe.tags.values_list('id', flat=True))

        # Get candidate recipes (same category or shared tags)
        candidates = Recipe.objects.filter(
            Q(is_public=True) | Q(created_by=self.user)
        ).exclude(
            id=recipe.id
        ).prefetch_related('tags', 'ingredients__product')

        # Score each candidate
        scored_recipes = []
        for candidate in candidates:
            similarity = self._calculate_similarity(
                recipe, candidate, recipe_products, recipe_tags
            )
            if similarity > 0:
                scored_recipes.append((candidate, similarity))

        # Sort by similarity descending
        scored_recipes.sort(key=lambda x: x[1], reverse=True)

        return [r for r, score in scored_recipes[:limit]]

    def _get_candidate_recipes(self, exclude_cooked: bool) -> List[Recipe]:
        """Get candidate recipes for recommendations."""
        queryset = Recipe.objects.filter(
            Q(is_public=True) | Q(created_by=self.user)
        ).prefetch_related(
            'tags', 'category', 'ingredients__product__allergens__allergen'
        )

        # Exclude recipes user has cooked
        if exclude_cooked:
            cooked_ids = UserRecipeInteraction.objects.filter(
                user=self.user,
                interaction_type='cook'
            ).values_list('recipe_id', flat=True)
            queryset = queryset.exclude(id__in=cooked_ids)

        # Exclude recipes user disliked
        disliked_ids = UserRecipeInteraction.objects.filter(
            user=self.user,
            interaction_type='dislike'
        ).values_list('recipe_id', flat=True)
        queryset = queryset.exclude(id__in=disliked_ids)

        # Apply dietary filters
        if self.dietary_profile:
            if self.dietary_profile.preferred_cook_time_max:
                queryset = queryset.filter(
                    cook_time_minutes__lte=self.dietary_profile.preferred_cook_time_max
                )
            if self.dietary_profile.preferred_difficulty:
                queryset = queryset.filter(
                    difficulty=self.dietary_profile.preferred_difficulty
                )

        return list(queryset[:100])  # Limit candidates for performance

    def _calculate_recommendation_score(self, recipe: Recipe) -> float:
        """Calculate overall recommendation score for a recipe."""
        # Check if recipe contains disliked products or allergens
        if self._contains_disliked_ingredients(recipe):
            return 0.0

        # Calculate component scores
        content_score = self._calculate_content_score(recipe)
        preference_score = self._calculate_preference_score(recipe)
        collaborative_score = self._calculate_collaborative_score(recipe)
        popularity_score = self._calculate_popularity_score(recipe)

        # Weighted combination
        total_score = (
            self.WEIGHT_CONTENT * content_score +
            self.WEIGHT_PREFERENCES * preference_score +
            self.WEIGHT_COLLABORATIVE * collaborative_score +
            self.WEIGHT_POPULARITY * popularity_score
        )

        return total_score

    def _contains_disliked_ingredients(self, recipe: Recipe) -> bool:
        """Check if recipe contains disliked products or allergens."""
        recipe_products = self._get_recipe_products(recipe)

        # Check disliked products
        if recipe_products & self.disliked_products:
            return True

        # Check allergens
        if self.avoided_allergens:
            for ingredient in recipe.ingredients.all():
                product_allergens = set(
                    ingredient.product.allergens.values_list('allergen_id', flat=True)
                )
                if product_allergens & self.avoided_allergens:
                    return True

        return False

    def _calculate_content_score(self, recipe: Recipe) -> float:
        """Score based on recipe content matching user's liked ingredients."""
        if not self.liked_products:
            return 0.5  # Neutral if no preferences

        recipe_products = self._get_recipe_products(recipe)
        if not recipe_products:
            return 0.0

        # Jaccard-like score: liked ingredients in recipe / total ingredients
        liked_in_recipe = len(recipe_products & self.liked_products)
        total_ingredients = len(recipe_products)

        return liked_in_recipe / total_ingredients if total_ingredients > 0 else 0.0

    def _calculate_preference_score(self, recipe: Recipe) -> float:
        """Score based on category and tag preferences."""
        score = 0.5  # Base score

        # Category preference
        if recipe.category_id and recipe.category_id in self.category_weights:
            score += (self.category_weights[recipe.category_id] - 1.0) * 0.3

        # Tag preferences
        recipe_tag_ids = set(recipe.tags.values_list('id', flat=True))
        for tag_id in recipe_tag_ids:
            if tag_id in self.tag_weights:
                score += (self.tag_weights[tag_id] - 1.0) * 0.1

        # Dietary profile matching
        if self.dietary_profile:
            dietary_score = self._calculate_dietary_match(recipe)
            score += dietary_score * 0.2

        return max(0.0, min(1.0, score))  # Clamp to [0, 1]

    def _calculate_dietary_match(self, recipe: Recipe) -> float:
        """Calculate how well recipe matches dietary preferences."""
        if not self.dietary_profile:
            return 0.5

        score = 0.5
        recipe_tags = set(recipe.tags.values_list('name', flat=True))

        # Check dietary restrictions
        if self.dietary_profile.is_vegetarian:
            if 'vegetarian' in recipe_tags or 'wegetarianski' in recipe_tags:
                score += 0.2
            elif 'meat' in recipe_tags or 'mieso' in recipe_tags:
                score -= 0.3

        if self.dietary_profile.is_vegan:
            if 'vegan' in recipe_tags or 'weganski' in recipe_tags:
                score += 0.2

        if self.dietary_profile.is_low_carb:
            if recipe.total_carbs and recipe.total_carbs < 30:
                score += 0.1

        if self.dietary_profile.is_high_protein:
            if recipe.total_protein and recipe.total_protein > 30:
                score += 0.1

        return max(0.0, min(1.0, score))

    def _calculate_collaborative_score(self, recipe: Recipe) -> float:
        """Score based on what similar users liked."""
        # Find users with similar taste (liked same recipes)
        user_liked = set(
            UserRecipeInteraction.objects.filter(
                user=self.user,
                interaction_type='like'
            ).values_list('recipe_id', flat=True)
        )

        if not user_liked:
            return 0.5  # Neutral if no likes

        # Find users who liked same recipes
        similar_users = UserRecipeInteraction.objects.filter(
            recipe_id__in=user_liked,
            interaction_type='like'
        ).exclude(
            user=self.user
        ).values_list('user_id', flat=True).distinct()[:50]

        if not similar_users:
            return 0.5

        # Count how many similar users interacted positively with this recipe
        positive_interactions = UserRecipeInteraction.objects.filter(
            user_id__in=similar_users,
            recipe=recipe,
            interaction_type__in=['like', 'cook', 'save']
        ).count()

        # Normalize by number of similar users
        return min(1.0, positive_interactions / len(similar_users) * 2)

    def _calculate_popularity_score(self, recipe: Recipe) -> float:
        """Score based on recipe popularity."""
        # Get interaction counts
        interactions = UserRecipeInteraction.objects.filter(
            recipe=recipe
        ).values('interaction_type').annotate(count=Count('id'))

        interaction_counts = {i['interaction_type']: i['count'] for i in interactions}

        # Weighted popularity score
        score = 0.0
        for interaction_type, weight in self.INTERACTION_SCORES.items():
            count = interaction_counts.get(interaction_type, 0)
            score += count * weight

        # Also consider usage count
        score += recipe.usage * 0.1

        # Normalize (assuming max score of ~100)
        return min(1.0, score / 100)

    def _calculate_similarity(
        self,
        recipe1: Recipe,
        recipe2: Recipe,
        recipe1_products: Set[int],
        recipe1_tags: Set[int]
    ) -> float:
        """Calculate similarity between two recipes."""
        score = 0.0

        # Ingredient similarity (Jaccard)
        recipe2_products = self._get_recipe_products(recipe2)
        if recipe1_products and recipe2_products:
            intersection = len(recipe1_products & recipe2_products)
            union = len(recipe1_products | recipe2_products)
            score += 0.4 * (intersection / union if union > 0 else 0)

        # Category similarity
        if recipe1.category_id and recipe1.category_id == recipe2.category_id:
            score += 0.2

        # Tag similarity (Jaccard)
        recipe2_tags = set(recipe2.tags.values_list('id', flat=True))
        if recipe1_tags and recipe2_tags:
            intersection = len(recipe1_tags & recipe2_tags)
            union = len(recipe1_tags | recipe2_tags)
            score += 0.2 * (intersection / union if union > 0 else 0)

        # Cook time similarity
        time_diff = abs(recipe1.cook_time_minutes - recipe2.cook_time_minutes)
        time_similarity = max(0, 1 - time_diff / 60)  # Within 60 min difference
        score += 0.1 * time_similarity

        # Difficulty similarity
        if recipe1.difficulty == recipe2.difficulty:
            score += 0.1

        return score

    def _get_recipe_products(self, recipe: Recipe) -> Set[int]:
        """Get set of product IDs used in recipe."""
        cache_key = f'recipe_products_{recipe.id}'
        if cache_key not in self._cache:
            self._cache[cache_key] = set(
                recipe.ingredients.values_list('product_id', flat=True)
            )
        return self._cache[cache_key]

    def _get_popular_recipes(self, limit: int) -> List[Recipe]:
        """Fallback: get popular recipes."""
        return list(
            Recipe.objects.filter(
                is_public=True
            ).annotate(
                like_count=Count(
                    'interactions',
                    filter=Q(interactions__interaction_type='like')
                )
            ).order_by('-like_count', '-usage')[:limit]
        )

    def record_interaction(
        self,
        recipe: Recipe,
        interaction_type: str,
        rating: Optional[int] = None
    ) -> UserRecipeInteraction:
        """
        Record a user interaction with a recipe.

        Args:
            recipe: The recipe interacted with
            interaction_type: One of 'view', 'like', 'dislike', 'cook', 'save'
            rating: Optional 1-5 star rating

        Returns:
            The created/updated UserRecipeInteraction object
        """
        interaction, created = UserRecipeInteraction.objects.update_or_create(
            user=self.user,
            recipe=recipe,
            interaction_type=interaction_type,
            defaults={'rating': rating}
        )

        # Update recipe usage count if cooked
        if interaction_type == 'cook':
            recipe.usage = F('usage') + 1
            recipe.save(update_fields=['usage', 'last_used_at'])

        # Update user preferences based on interaction
        self._update_preferences_from_interaction(recipe, interaction_type)

        return interaction

    def _update_preferences_from_interaction(self, recipe: Recipe, interaction_type: str):
        """Auto-update user preferences based on interactions."""
        if interaction_type not in ['like', 'dislike', 'cook']:
            return

        weight_delta = 0.1 if interaction_type in ['like', 'cook'] else -0.1

        # Update category preference
        if recipe.category_id:
            pref, _ = UserCategoryPreference.objects.get_or_create(
                user=self.user,
                category_id=recipe.category_id,
                defaults={'weight': 1.0}
            )
            pref.weight = max(0.0, min(2.0, pref.weight + weight_delta))
            pref.save()

        # Update tag preferences
        for tag in recipe.tags.all():
            pref, _ = UserTagPreference.objects.get_or_create(
                user=self.user,
                tag=tag,
                defaults={'weight': 1.0}
            )
            pref.weight = max(0.0, min(2.0, pref.weight + weight_delta))
            pref.save()


def recommend(user, limit: int = 10) -> List[Recipe]:
    """
    Convenience function for getting recommendations.

    Args:
        user: User to get recommendations for
        limit: Number of recommendations

    Returns:
        List of recommended Recipe objects
    """
    service = RecommendationService(user)
    return service.get_recommendations(limit=limit)


def similar_to(user, recipe: Recipe, limit: int = 5) -> List[Recipe]:
    """
    Convenience function for getting similar recipes.

    Args:
        user: Current user (for filtering)
        recipe: Recipe to find similar ones for
        limit: Number of similar recipes

    Returns:
        List of similar Recipe objects
    """
    service = RecommendationService(user)
    return service.get_similar_recipes(recipe, limit=limit)
