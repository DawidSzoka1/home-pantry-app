from django.db import models
from django.utils import timezone
from backend.settings import MAX_DIGITS, DECIMAL_PLACES
from products.models import Product
from users.models import User
from django.db.models import Sum


# Create your models here.


class UserMacroGoals(models.Model):
    user = models.OneToOneField(User, on_delete=models.CASCADE, related_name='macro_goals')

    calorie_goal = models.PositiveIntegerField(default=2000)
    carbohydrate_goal = models.PositiveIntegerField(default=0)
    protein_goal = models.PositiveIntegerField(default=100)

    fat_goal = models.PositiveIntegerField(default=0)
    sugar_goal = models.PositiveIntegerField(default=0)
    saturated_fat_goal = models.PositiveIntegerField(default=0)
    fiber_goal = models.PositiveIntegerField(default=0)
    salt_goal = models.PositiveIntegerField(default=0)
    sodium_goal = models.PositiveIntegerField(default=0)
    caffeine_goal = models.PositiveIntegerField(default=0)
    cholesterol_goal = models.PositiveIntegerField(default=0)

    def __str__(self):
        return f"Cele {self.user.username}"


class DailyLog(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='daily_logs')
    product = models.ForeignKey(Product, on_delete=models.CASCADE, related_name='daily_logs')

    amount_consumed = models.DecimalField(max_digits=MAX_DIGITS, decimal_places=DECIMAL_PLACES)

    MEAL_CHOICES = [('breakfast', 'Breakfast'), ('lunch', 'Lunch'), ('dinner', 'Dinner'), ('snack', 'Snack')]
    meal_type = models.CharField(max_length=20, choices=MEAL_CHOICES, default='snack')

    full_day_log = models.ForeignKey("FullDayLog", on_delete=models.CASCADE, related_name='day_logs', null=True)

    @property
    def consumed_calories(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.calories / 100) * self.amount_consumed
        return 0

    @property
    def consumed_protein(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.protein / 100) * self.amount_consumed
        return 0

    @property
    def consumed_carbohydrates(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.carbohydrates / 100) * self.amount_consumed
        return 0

    @property
    def consumed_fat(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.fat / 100) * self.amount_consumed
        return 0

    @property
    def consumed_sugar(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.sugar / 100) * self.amount_consumed
        return 0

    @property
    def consumed_saturated_fat(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.saturated_fat / 100) * self.amount_consumed
        return 0

    @property
    def consumed_fiber(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.fiber / 100) * self.amount_consumed
        return 0

    @property
    def consumed_salt(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.salt / 100) * self.amount_consumed
        return 0

    @property
    def consumed_sodium(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.sodium / 100) * self.amount_consumed
        return 0

    @property
    def consumed_caffeine(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.caffeine / 100) * self.amount_consumed
        return 0

    @property
    def consumed_cholesterol(self):
        if hasattr(self.product, 'nutriments'):
            return (self.product.nutriments.cholesterol / 100) * self.amount_consumed
        return 0

    @property
    def nutriscore_grade(self):
        if hasattr(self.product, 'nutriments'):
            return self.product.nutriments.nutriscore_grade
        return None

    @property
    def nova_group(self):
        if hasattr(self.product, 'nutriments'):
            return self.product.nutriments.nova_group
        return None


class FullDayLog(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='full_daylogs')
    date = models.DateField(default=timezone.now)
    amount_consumed = models.PositiveIntegerField(default=0)
