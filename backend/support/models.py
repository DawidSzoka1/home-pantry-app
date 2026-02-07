from django.db import models

from users.models import User

# Create your models here.

QUESTION_TYPES = (
    ('',''),
)


class Question(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='questions')
    first_name = models.CharField(max_length=100, blank=True)
    last_name = models.CharField(max_length=100, blank=True)
    email = models.EmailField(blank=True)

    type = models.CharField(max_length=1, choices=QUESTION_TYPES, default=QUESTION_TYPES[0])

    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    replied = models.BooleanField(default=False)

    message = models.TextField(blank=True)

    class Meta:
        ordering = ['-created_at']


class SupportInfo(models.Model):
    # Singleton model for contact information
    contact_email = models.EmailField(blank=True)
    phone_number = models.CharField(max_length=11, blank=True)
    working_hours = models.CharField(max_length=255, blank=True)
