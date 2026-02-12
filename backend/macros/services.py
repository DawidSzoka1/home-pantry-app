from decimal import Decimal

from django.db import transaction
from django.utils import timezone

from inventory.models import InventoryItem
from macros.models import DailyLog, FullDayLog
from products.models import ProductUnitConversion
from recipe.models import Recipe


def get_or_create_today_log(user):
    """Get or create today's FullDayLog for the user."""
    full_day_log, _ = FullDayLog.objects.get_or_create(
        user=user, date=timezone.now().date()
    )
    return full_day_log


def get_ingredient_amount_in_grams(ingredient):
    """
    Convert ingredient amount to grams.
    If the unit is a base unit (grams), return raw amount.
    Otherwise, look up ProductUnitConversion for the product+unit.
    """
    if ingredient.unit is None or ingredient.unit.is_base_unit:
        return ingredient.amount

    try:
        conversion = ProductUnitConversion.objects.get(
            product=ingredient.product,
            unit=ingredient.unit
        )
        return ingredient.amount * conversion.weight
    except ProductUnitConversion.DoesNotExist:
        return ingredient.amount


def deduct_from_inventory(user, product, amount, preferred_item_id=None):
    """
    Deduct amount (grams) from user's inventory items for the given product.
    Uses FEFO (First Expired, First Out) ordering.

    If preferred_item_id is given, that item is deducted first.
    Any remaining amount cascades to other items of the same product (FEFO).
    """
    remaining = Decimal(str(amount))

    # Phase 1: deduct from the preferred item first
    if preferred_item_id:
        try:
            preferred = InventoryItem.objects.get(id=preferred_item_id, user=user)
            if preferred.quantity <= remaining:
                remaining -= preferred.quantity
                preferred.delete()
            else:
                preferred.quantity -= remaining
                preferred.save()
                remaining = Decimal('0')
        except InventoryItem.DoesNotExist:
            pass

    # Phase 2: cascade to other items (FEFO)
    if remaining > 0:
        items = InventoryItem.objects.filter(
            user=user, product=product
        ).order_by('expiration_date')

        if preferred_item_id:
            items = items.exclude(id=preferred_item_id)

        for item in items:
            if remaining <= 0:
                break
            if item.quantity <= remaining:
                remaining -= item.quantity
                item.delete()
            else:
                item.quantity -= remaining
                item.save()
                remaining = Decimal('0')


@transaction.atomic
def log_recipe_as_meal(user, recipe_id, servings_consumed, meal_type, deduct_inventory=True):
    """
    Log an entire recipe as a meal.
    Creates DailyLog entries for each ingredient in the recipe.
    Optionally deducts ingredient amounts from user's inventory.

    Returns list of created DailyLog entries.
    """
    try:
        recipe = Recipe.objects.prefetch_related(
            'ingredients__product__nutriments',
            'ingredients__unit'
        ).get(id=recipe_id)
    except Recipe.DoesNotExist:
        return None, 'RECIPE_NOT_FOUND'

    full_day_log = get_or_create_today_log(user)

    servings = recipe.servings or 1
    ratio = Decimal(str(servings_consumed)) / Decimal(str(servings))

    created_logs = []
    for ingredient in recipe.ingredients.all():
        amount_in_grams = get_ingredient_amount_in_grams(ingredient)
        amount_consumed = amount_in_grams * ratio

        daily_log = DailyLog.objects.create(
            user=user,
            product=ingredient.product,
            amount_consumed=amount_consumed,
            meal_type=meal_type,
            full_day_log=full_day_log
        )
        created_logs.append(daily_log)

        if deduct_inventory:
            deduct_from_inventory(user, ingredient.product, amount_consumed)

    return created_logs, None
