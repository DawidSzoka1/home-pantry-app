from . import views
from rest_framework import routers

router = routers.DefaultRouter()

# Recipe CRUD
router.register('ingredients', views.IngredientViewSet)
router.register('recipes', views.RecipeViewSet)

# Recipe metadata
router.register('recipe-categories', views.RecipeCategoryViewSet)
router.register('recipe-tags', views.RecipeTagViewSet)

# User preferences for recommendations
router.register('user-interactions', views.UserRecipeInteractionViewSet, basename='user-interactions')
router.register('user-product-preferences', views.UserProductPreferenceViewSet, basename='user-product-preferences')
router.register('user-category-preferences', views.UserCategoryPreferenceViewSet, basename='user-category-preferences')
router.register('user-tag-preferences', views.UserTagPreferenceViewSet, basename='user-tag-preferences')
router.register('user-allergen-preferences', views.UserAllergenPreferenceViewSet, basename='user-allergen-preferences')
router.register('dietary-profile', views.UserDietaryProfileViewSet, basename='dietary-profile')

urlpatterns = router.urls
