from django.db import models
from users.models import User


# Create your models here.

NOTIFICATION_TYPES = [
    ('l', 'low stock'),
    ('e', 'Expiry date'),
    ('g', 'Goal achieved'),
    ('n', 'New Recipes'),
]

class Notification(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='notifications')
    notification_type = models.CharField(max_length=1, choices=NOTIFICATION_TYPES, default=NOTIFICATION_TYPES[0])

    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    received_at = models.DateTimeField(null=True, blank=True)

    sent_at = models.DateTimeField(null=True, blank=True)

    title = models.CharField(max_length=255)
    message = models.TextField()
