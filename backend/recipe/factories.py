import factory
from factory.django import DjangoModelFactory
import random
from .models import Recipe, IngredientRecipe, Ingredient
from products.factories import ProductFactory


class RecipeFactory(DjangoModelFactory):
    class Meta:
        model = Recipe

    name = factory.Iterator(['Spaghetti Bolognese', 'Sałatka Cezar', 'Zupa Pomidorowa', 'Naleśniki', 'Kurczak Curry'])
    description = factory.Faker('paragraph', nb_sentences=3)
    cook_time_minutes = factory.LazyFunction(lambda: random.randint(15, 120))
    usage = factory.LazyFunction(lambda: random.randint(0, 50))
    is_public = factory.Iterator([True, False])
    image = factory.django.ImageField(color='blue')


class IngredientFactory(DjangoModelFactory):
    class Meta:
        model = Ingredient

    amount = factory.LazyFunction(lambda: random.uniform(0.5, 500.0))
    unit_of_measure = factory.Iterator(['g', 'ml', 'szt', 'łyżka', 'ząbek'])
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
        'Wymieszać z sosem'
    ])
