import factory
from factory.django import DjangoModelFactory
from faker import Faker
import random

from products.models import Product, Nutriments, Allergen, ProductAllergen, Unit, ProductUnitConversion

fake = Faker('pl_PL')


class ProductFactory(DjangoModelFactory):
    class Meta:
        model = Product

    name = factory.Iterator(['Mleko 3.2%', 'Chleb żytni', 'Jogurt Naturalny', 'Szynka parmeńska', 'Ryż biały'])
    brand = factory.Iterator(['Mlekovita', 'Putka', 'Zott', 'Biedronka', 'Kupiec'])
    barcode = factory.LazyFunction(lambda: str(fake.ean13()))
    quantity = "500g"
    servingSize = 100
    servingSize_unit = "g"
    image = factory.django.ImageField(color='blue')


class NutrimentsFactory(DjangoModelFactory):
    class Meta:
        model = Nutriments

    product = factory.SubFactory(ProductFactory)
    calories = factory.LazyFunction(lambda: random.uniform(50, 500))
    carbohydrates = factory.LazyFunction(lambda: random.uniform(0, 70))
    protein = factory.LazyFunction(lambda: random.uniform(0, 30))
    fat = factory.LazyFunction(lambda: random.uniform(0, 50))
    nutriscore_grade = factory.Iterator(['a', 'b', 'c', 'd', 'e'])
    nova_group = factory.Iterator([1, 2, 3, 4])


class AllergenFactory(DjangoModelFactory):
    class Meta:
        model = Allergen
        django_get_or_create = ('code',)

    # Używamy unikalnych kodów i nazw dla najczęstszych alergenów
    code = factory.Iterator(['gl', 'la', 'nu', 'pe', 'se', 'mu'])
    name = factory.Iterator([
        'Gluten', 'Laktoza', 'Orzechy', 'Orzeszki ziemne', 'Sezam', 'Gorczyca'
    ])


class ProductAllergenFactory(DjangoModelFactory):
    class Meta:
        model = ProductAllergen
        django_get_or_create = ('product', 'allergen')

    product = factory.SubFactory(ProductFactory)
    allergen = factory.SubFactory(AllergenFactory)


class UnitFactory(DjangoModelFactory):
    class Meta:
        model = Unit
        django_get_or_create = ('abbreviation',)

    name = factory.Iterator(['Gram', 'Kilogram', 'Sztuka', 'Mililitr', 'Litr', 'Opakowanie'])
    abbreviation = factory.Iterator(['g', 'kg', 'szt', 'ml', 'l', 'op'])
    is_base_unit = factory.LazyAttribute(lambda o: o.abbreviation in ['g', 'ml'])


class ProductUnitConversionFactory(DjangoModelFactory):
    class Meta:
        model = ProductUnitConversion
        django_get_or_create = ('product', 'unit')

    product = factory.SubFactory(ProductFactory)
    unit = factory.SubFactory(UnitFactory)
    # Waga przeliczeniowa (np. 1 sztuka waży 250.00g)
    weight = factory.LazyFunction(lambda: random.uniform(10.0, 1000.0))
