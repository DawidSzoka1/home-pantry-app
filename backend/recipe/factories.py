import factory
from factory.django import DjangoModelFactory
from decimal import Decimal
import random
from .models import (
    Recipe, IngredientRecipe, Ingredient,
    RecipeCategory, RecipeTag,
    UserRecipeInteraction, UserProductPreference,
    UserCategoryPreference, UserTagPreference,
    UserAllergenPreference, UserDietaryProfile
)
from products.factories import ProductFactory


class RecipeCategoryFactory(DjangoModelFactory):
    class Meta:
        model = RecipeCategory
        django_get_or_create = ('name',)

    name = factory.Iterator(['breakfast', 'lunch', 'dinner', 'dessert', 'snack', 'drink'])
    name_pl = factory.Iterator(['śniadanie', 'obiad', 'kolacja', 'deser', 'przekąska', 'napój'])
    icon = factory.Iterator(['breakfast_dining', 'lunch_dining', 'dinner_dining', 'cake', 'cookie', 'local_cafe'])


class RecipeTagFactory(DjangoModelFactory):
    class Meta:
        model = RecipeTag
        django_get_or_create = ('name',)

    name = factory.Iterator([
        'vegetarian', 'vegan', 'gluten-free', 'dairy-free',
        'quick', 'easy', 'healthy', 'comfort-food',
        'italian', 'polish', 'asian', 'mexican'
    ])
    name_pl = factory.Iterator([
        'wegetariański', 'wegański', 'bezglutenowe', 'bez laktozy',
        'szybki', 'łatwy', 'zdrowy', 'comfort food',
        'włoski', 'polski', 'azjatycki', 'meksykański'
    ])


class RecipeFactory(DjangoModelFactory):
    class Meta:
        model = Recipe

    name = factory.Iterator([
        'Spaghetti Bolognese', 'Sałatka Cezar', 'Zupa Pomidorowa',
        'Naleśniki', 'Kurczak Curry', 'Risotto z grzybami',
        'Pierogi ruskie', 'Kotlet schabowy', 'Lasagne',
        'Gulasz węgierski', 'Pad Thai', 'Tacos z kurczakiem',
        'Placki ziemniaczane', 'Jajecznica', 'Owsianka z owocami'
    ])
    description = factory.Faker('paragraph', nb_sentences=3, locale='pl_PL')
    cook_time_minutes = factory.LazyFunction(lambda: random.randint(15, 120))
    usage = factory.LazyFunction(lambda: random.randint(0, 50))
    is_public = True
    servings = factory.LazyFunction(lambda: random.randint(1, 6))
    difficulty = factory.Iterator(['easy', 'medium', 'hard'])
    total_calories = factory.LazyFunction(lambda: Decimal(random.randint(200, 800)))
    total_protein = factory.LazyFunction(lambda: Decimal(random.randint(10, 50)))
    total_carbs = factory.LazyFunction(lambda: Decimal(random.randint(20, 100)))
    total_fat = factory.LazyFunction(lambda: Decimal(random.randint(5, 40)))


class IngredientFactory(DjangoModelFactory):
    class Meta:
        model = Ingredient

    amount = factory.LazyFunction(lambda: Decimal(str(round(random.uniform(0.5, 500.0), 2))))
    product = factory.SubFactory(ProductFactory)


class IngredientRecipeFactory(DjangoModelFactory):
    class Meta:
        model = IngredientRecipe

    ingredient = factory.SubFactory(IngredientFactory)
    recipe = factory.SubFactory(RecipeFactory)
    instructions = factory.Iterator([
        'Pokroić w kostkę',
        'Dodać na samym końcu',
        'Podsmażyć na złoty kolor',
        'Wymieszać z sosem',
        'Gotować 10 minut',
        'Dodać do garnka',
        'Przyprawić solą i pieprzem',
        'Smażyć na średnim ogniu'
    ])


# ============== RECOMMENDATION FACTORIES ==============

class UserRecipeInteractionFactory(DjangoModelFactory):
    class Meta:
        model = UserRecipeInteraction

    interaction_type = factory.Iterator(['view', 'like', 'save', 'cook'])
    rating = factory.LazyFunction(lambda: random.choice([None, 3, 4, 5]))


class UserProductPreferenceFactory(DjangoModelFactory):
    class Meta:
        model = UserProductPreference

    preference = factory.Iterator(['like', 'like', 'like', 'dislike'])  # More likes than dislikes


class UserCategoryPreferenceFactory(DjangoModelFactory):
    class Meta:
        model = UserCategoryPreference

    weight = factory.LazyFunction(lambda: round(random.uniform(0.5, 1.8), 2))


class UserTagPreferenceFactory(DjangoModelFactory):
    class Meta:
        model = UserTagPreference

    weight = factory.LazyFunction(lambda: round(random.uniform(0.5, 1.8), 2))


class UserAllergenPreferenceFactory(DjangoModelFactory):
    class Meta:
        model = UserAllergenPreference


class UserDietaryProfileFactory(DjangoModelFactory):
    class Meta:
        model = UserDietaryProfile

    is_vegetarian = factory.LazyFunction(lambda: random.choice([True, False, False, False]))
    is_vegan = False
    is_gluten_free = factory.LazyFunction(lambda: random.choice([True, False, False, False, False]))
    is_dairy_free = False
    is_low_carb = factory.LazyFunction(lambda: random.choice([True, False, False, False]))
    is_high_protein = factory.LazyFunction(lambda: random.choice([True, False, False]))
    preferred_cook_time_max = factory.LazyFunction(lambda: random.choice([None, 30, 45, 60]))
    preferred_difficulty = factory.LazyFunction(lambda: random.choice([None, 'easy', 'medium']))
    target_calories_min = factory.LazyFunction(lambda: random.choice([None, 300, 400]))
    target_calories_max = factory.LazyFunction(lambda: random.choice([None, 600, 800]))
