from django.conf import settings
from django.db import models
from django.contrib.auth import get_user_model

from products.models import Product

user = get_user_model()


# Create your models here.

class Inventory(models.Model):
    name = models.CharField(max_length=100)
    description = models.TextField(default='', null=True, blank=True)
    created_at = models.DateTimeField(auto_now_add=True)
    user = models.ForeignKey(user, on_delete=models.CASCADE, null=True)
    icon_name = models.CharField(max_length=50, default='home')


class InventoryItem(models.Model):
    inventory = models.ForeignKey(Inventory, on_delete=models.SET_NULL, null=True, db_index=True)
    product = models.ForeignKey(Product, on_delete=models.CASCADE, db_index=True, null=True)
    quantity = models.DecimalField(max_digits=10, decimal_places=2)
    unit_of_measure = models.CharField(max_length=100)
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)
    user = models.ForeignKey(user, on_delete=models.CASCADE, null=True)
    expiration_date = models.DateField(null=True, blank=True)


class InventoryLog(models.Model):
    CHANGE_TYPES = [
        ('ADDED', 'Item added'),
        ('REMOVED', 'Item removed'),
        ('INCREASED', 'Quantity increased'),
        ('DECREASED', 'Quantity decreased'),
        ('RECIPE_USED', 'Used for recipe'),
    ]

    user = models.ForeignKey(
        settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='inventory_logs'
    )
    product = models.ForeignKey(
        Product, on_delete=models.SET_NULL, null=True, related_name='inventory_logs'
    )
    inventory = models.ForeignKey(
        Inventory, on_delete=models.SET_NULL, null=True, related_name='inventory_logs'
    )
    recipe = models.ForeignKey(
        'recipe.Recipe', on_delete=models.SET_NULL, null=True, blank=True, related_name='inventory_logs'
    )
    change_type = models.CharField(max_length=20, choices=CHANGE_TYPES, db_index=True)
    quantity_change = models.DecimalField(max_digits=10, decimal_places=2)
    quantity_after = models.DecimalField(max_digits=10, decimal_places=2, null=True, blank=True)
    unit_of_measure = models.CharField(max_length=100, default='g')
    created_at = models.DateTimeField(auto_now_add=True, db_index=True)

    class Meta:
        ordering = ['-created_at']

    def __str__(self):
        return f"{self.change_type} {self.quantity_change}{self.unit_of_measure} of {self.product}"
