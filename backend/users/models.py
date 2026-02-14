import uuid
from datetime import timedelta

from django.conf import settings
from django.contrib.auth.models import AbstractUser
from django.db import models
from django.utils import timezone

from utils.images import get_user_image_path


# Create your models here.


class User(AbstractUser):
    keycloak_id = models.CharField(unique=True, max_length=255)
    birthday = models.DateField(null=True, blank=True)

    weight = models.DecimalField(max_digits=6, decimal_places=2, default=0)
    height = models.DecimalField(max_digits=6, decimal_places=2, default=0)

    updated_at = models.DateTimeField(auto_now=True)

    image = models.ImageField(upload_to=get_user_image_path, null=True, blank=True)

    gender = models.CharField(choices=[('M', 'Male'), ('F', 'Female')], max_length=1, default='M')


class PasswordResetToken(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='password_reset_tokens')
    token = models.UUIDField(default=uuid.uuid4, unique=True, db_index=True)
    created_at = models.DateTimeField(auto_now_add=True)
    expires_at = models.DateTimeField()
    used = models.BooleanField(default=False)

    def save(self, *args, **kwargs):
        if not self.expires_at:
            self.expires_at = timezone.now() + timedelta(
                minutes=settings.PASSWORD_RESET_TOKEN_EXPIRY
            )
        super().save(*args, **kwargs)

    def is_valid(self):
        return not self.used and timezone.now() < self.expires_at

    def __str__(self):
        return f"PasswordResetToken(user={self.user.username}, used={self.used})"


class AllTimeStats(models.Model):
    user = models.OneToOneField(User, on_delete=models.CASCADE)

    eaten_meals = models.IntegerField(default=0)
    eaten_calories = models.IntegerField(default=0)
    eaten_fat = models.IntegerField(default=0)
    eaten_protein = models.IntegerField(default=0)
    eaten_carbohydrates = models.IntegerField(default=0)
    eaten_snakes = models.IntegerField(default=0)
    goals_met = models.IntegerField(default=0)
