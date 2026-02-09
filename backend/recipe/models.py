from django.db import models
from django.contrib.auth import get_user_model
from products.models import Product, Unit, Allergen
from utils.images import get_recipe_image_path

user = get_user_model()

# Create your models here.


class RecipeCategory(models.Model):
    """Categories for recipes (breakfast, lunch, dinner, dessert, etc.)"""
    name = models.CharField(max_length=50, unique=True)
    name_pl = models.CharField(max_length=50, blank=True)  # Polish name
    icon = models.CharField(max_length=50, default='restaurant')

    class Meta:
        verbose_name_plural = 'Recipe Categories'

    def __str__(self):
        return self.name


class RecipeTag(models.Model):
    """Tags for recipes (vegetarian, vegan, quick, easy, etc.)"""
    name = models.CharField(max_length=50, unique=True)
    name_pl = models.CharField(max_length=50, blank=True)

    def __str__(self):
        return self.name


class Recipe(models.Model):
    name = models.CharField(max_length=100)
    description = models.TextField()
    cook_time_minutes = models.IntegerField()
    usage = models.IntegerField(default=0)
    created_at = models.DateTimeField(auto_now_add=True)
    last_used_at = models.DateTimeField(auto_now=True)
    ingredients = models.ManyToManyField('Ingredient', through='IngredientRecipe', related_name='recipes')
    created_by = models.ForeignKey(user, on_delete=models.SET_NULL, db_index=True, null=True)
    is_public = models.BooleanField(default=False)
    image = models.ImageField(upload_to=get_recipe_image_path, null=True, blank=True)
    servings = models.IntegerField(default=1, null=True, blank=True)

    # New fields for recommendations
    category = models.ForeignKey(RecipeCategory, on_delete=models.SET_NULL, null=True, blank=True, related_name='recipes')
    tags = models.ManyToManyField(RecipeTag, blank=True, related_name='recipes')
    difficulty = models.CharField(
        max_length=10,
        choices=[('easy', 'Easy'), ('medium', 'Medium'), ('hard', 'Hard')],
        default='medium'
    )

    # Cached nutritional values (calculated from ingredients)
    total_calories = models.DecimalField(max_digits=10, decimal_places=2, default=0)
    total_protein = models.DecimalField(max_digits=10, decimal_places=2, default=0)
    total_carbs = models.DecimalField(max_digits=10, decimal_places=2, default=0)
    total_fat = models.DecimalField(max_digits=10, decimal_places=2, default=0)


class Ingredient(models.Model):
    amount = models.DecimalField(max_digits=10, decimal_places=2)
    unit = models.ForeignKey(Unit, on_delete=models.PROTECT, null=True)
    product = models.ForeignKey(Product, on_delete=models.CASCADE)


class IngredientRecipe(models.Model):
    ingredient = models.ForeignKey(Ingredient, on_delete=models.CASCADE)
    recipe = models.ForeignKey(Recipe, on_delete=models.CASCADE)
    instructions = models.TextField()


# ============== RECOMMENDATION MODELS ==============

class UserRecipeInteraction(models.Model):
    """Tracks user interactions with recipes for recommendation system"""
    INTERACTION_TYPES = [
        ('view', 'Viewed'),
        ('like', 'Liked'),
        ('dislike', 'Disliked'),
        ('cook', 'Cooked'),
        ('save', 'Saved'),
    ]

    user = models.ForeignKey(user, on_delete=models.CASCADE, related_name='recipe_interactions')
    recipe = models.ForeignKey(Recipe, on_delete=models.CASCADE, related_name='interactions')
    interaction_type = models.CharField(max_length=10, choices=INTERACTION_TYPES)
    rating = models.PositiveSmallIntegerField(null=True, blank=True)  # 1-5 stars
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        unique_together = ('user', 'recipe', 'interaction_type')
        indexes = [
            models.Index(fields=['user', 'interaction_type']),
            models.Index(fields=['recipe', 'interaction_type']),
        ]

    def __str__(self):
        return f"{self.user.username} {self.interaction_type} {self.recipe.name}"


class UserProductPreference(models.Model):
    """User preferences for specific products (likes/dislikes ingredients)"""
    PREFERENCE_CHOICES = [
        ('like', 'Like'),
        ('dislike', 'Dislike'),
        ('allergic', 'Allergic'),
    ]

    user = models.ForeignKey(user, on_delete=models.CASCADE, related_name='product_preferences')
    product = models.ForeignKey(Product, on_delete=models.CASCADE, related_name='user_preferences')
    preference = models.CharField(max_length=10, choices=PREFERENCE_CHOICES)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        unique_together = ('user', 'product')

    def __str__(self):
        return f"{self.user.username} {self.preference} {self.product.name}"


class UserCategoryPreference(models.Model):
    """User preferences for recipe categories"""
    user = models.ForeignKey(user, on_delete=models.CASCADE, related_name='category_preferences')
    category = models.ForeignKey(RecipeCategory, on_delete=models.CASCADE, related_name='user_preferences')
    weight = models.FloatField(default=1.0)  # Higher = more preferred (0.0 - 2.0)
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        unique_together = ('user', 'category')


class UserTagPreference(models.Model):
    """User preferences for recipe tags"""
    user = models.ForeignKey(user, on_delete=models.CASCADE, related_name='tag_preferences')
    tag = models.ForeignKey(RecipeTag, on_delete=models.CASCADE, related_name='user_preferences')
    weight = models.FloatField(default=1.0)  # Higher = more preferred
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        unique_together = ('user', 'tag')


class UserAllergenPreference(models.Model):
    """Allergens that user wants to avoid"""
    user = models.ForeignKey(user, on_delete=models.CASCADE, related_name='allergen_preferences')
    allergen = models.ForeignKey(Allergen, on_delete=models.CASCADE, related_name='user_preferences')
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        unique_together = ('user', 'allergen')


class UserDietaryProfile(models.Model):
    """User's dietary preferences and restrictions"""
    user = models.OneToOneField(user, on_delete=models.CASCADE, related_name='dietary_profile')

    # Dietary preferences
    is_vegetarian = models.BooleanField(default=False)
    is_vegan = models.BooleanField(default=False)
    is_gluten_free = models.BooleanField(default=False)
    is_dairy_free = models.BooleanField(default=False)
    is_low_carb = models.BooleanField(default=False)
    is_high_protein = models.BooleanField(default=False)

    # Preferences
    preferred_cook_time_max = models.IntegerField(null=True, blank=True)  # max minutes
    preferred_difficulty = models.CharField(
        max_length=10,
        choices=[('easy', 'Easy'), ('medium', 'Medium'), ('hard', 'Hard')],
        null=True, blank=True
    )

    # Calorie targets
    target_calories_min = models.IntegerField(null=True, blank=True)
    target_calories_max = models.IntegerField(null=True, blank=True)

    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    def __str__(self):
        return f"Dietary profile for {self.user.username}"