import factory
from factory.django import DjangoModelFactory
import random

from inventory.models import Inventory, InventoryItem
from products.factories import ProductFactory


class InventoryFactory(DjangoModelFactory):
    class Meta:
        model = Inventory

    name = factory.Iterator(['Spiżarnia', 'Lodówka', 'Szafka nad zlewem'])
    description = factory.Faker('sentence')
    icon_name = factory.Iterator(['kitchen', 'fridge', 'shelf'])


class InventoryItemFactory(DjangoModelFactory):
    class Meta:
        model = InventoryItem

    inventory = factory.SubFactory(InventoryFactory)
    product = factory.SubFactory(ProductFactory)
    quantity = factory.LazyFunction(lambda: random.randint(1, 10))
    unit_of_measure = factory.Iterator(['szt', 'opakowanie', 'kg'])
    expiration_date = factory.Faker('future_date')
    user = factory.SelfAttribute('inventory.user')