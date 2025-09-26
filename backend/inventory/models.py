from django.db import models

from products.models import Product


# Create your models here.

class Inventory(models.Model):
    name = models.CharField(max_length=100)
    description = models.TextField()
    created_at = models.DateTimeField(auto_now_add=True)


class InventoryItem(models.Model):
    inventory = models.ForeignKey(Inventory, on_delete=models.SET_NULL, null=True, db_index=True)
    product = models.ForeignKey(Product, on_delete=models.CASCADE, db_index=True, null=True)
    quantity = models.DecimalField(max_digits=10, decimal_places=2)
    unit_of_measure = models.CharField(max_length=100)
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

