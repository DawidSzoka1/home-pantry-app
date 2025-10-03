from django.contrib.auth.models import AbstractUser
from django.db import models

# Create your models here.


class User(AbstractUser):
    keycloak_id = models.CharField(unique=True, max_length=255)
    birthday = models.DateField(null=True, blank=True)
