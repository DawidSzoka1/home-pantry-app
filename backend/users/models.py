from django.contrib.auth.models import AbstractUser
from django.db import models

# Create your models here.


class User(AbstractUser):
    keycloak_id = models.CharField(unique=True, max_length=255)
    birthday = models.DateField(null=True, blank=True)



class UserProfile(models.Model):
    user = models.OneToOneField(User, on_delete=models.CASCADE)

    weight = models.DecimalField(max_digits=6, decimal_places=2)
    height = models.DecimalField(max_digits=6, decimal_places=2)

    gender = models.CharField(choices=[('M', 'Male'), ('F', 'Female')], max_length=1)

