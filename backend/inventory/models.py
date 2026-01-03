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
