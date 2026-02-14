from decimal import Decimal

from django.db import transaction
from django.utils import timezone

from inventory.models import InventoryItem
from inventory.services import log_inventory_change
from macros.models import DailyLog, FullDayLog
from django.db import models as db_models
from products.models import ProductUnitConversion, Unit
from recipe.models import Recipe

# Known unit conversions to grams (for inventory unit_of_measure strings)
_UNIT_TO_GRAMS = {
    'g': Decimal('1'),
    'gram': Decimal('1'),
    'gramy': Decimal('1'),
    'kg': Decimal('1000'),
    'kilogram': Decimal('1000'),
    'ml': Decimal('1'),
    'l': Decimal('1000'),
    'litr': Decimal('1000'),
}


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


def _get_item_grams_per_unit(item):
    """
    Get the number of grams per 1 unit of this inventory item's unit_of_measure.

    Lookup order:
    1. Known unit names (g, kg, ml, l, etc.)
    2. ProductUnitConversion table (for custom units like 'opakowanie', 'szt')
    3. Fallback: 1 (treat as grams)
    """
    unit_name = (item.unit_of_measure or 'g').strip().lower()

    # Check known units
    if unit_name in _UNIT_TO_GRAMS:
        return _UNIT_TO_GRAMS[unit_name]

    # Try to find matching Unit and ProductUnitConversion
    if item.product_id:
        try:
            unit = Unit.objects.get(
                db_models.Q(name__iexact=unit_name) | db_models.Q(abbreviation__iexact=unit_name)
            )
            conversion = ProductUnitConversion.objects.get(
                product=item.product, unit=unit
            )
            return conversion.weight
        except (Unit.DoesNotExist, Unit.MultipleObjectsReturned,
                ProductUnitConversion.DoesNotExist):
            pass

    # Fallback: treat as grams
    return Decimal('1')


def deduct_from_inventory(user, product, amount, preferred_item_id=None, recipe=None):
    """
    Deduct amount (grams) from user's inventory items for the given product.
    Uses FEFO (First Expired, First Out) ordering.

    Inventory items may store quantity in various units (kg, szt, opakowanie).
    All comparisons are done in grams after unit conversion.

    If preferred_item_id is given, that item is deducted first.
    Any remaining amount cascades to other items of the same product (FEFO).
    If recipe is provided, logs are created with change_type='RECIPE_USED'.
    """
    remaining_grams = Decimal(str(amount))
    change_type = 'RECIPE_USED' if recipe else 'DECREASED'

    def _log_deduction(item, deducted_in_unit, quantity_after):
        log_inventory_change(
            user=user,
            product=product,
            inventory=item.inventory,
            change_type=change_type,
            quantity_change=deducted_in_unit,
            quantity_after=quantity_after,
            unit_of_measure=item.unit_of_measure,
            recipe=recipe,
        )

    def _deduct_from_item(item):
        """Deduct from a single item. Returns remaining grams after deduction."""
        nonlocal remaining_grams
        grams_per_unit = _get_item_grams_per_unit(item)
        item_grams = item.quantity * grams_per_unit

        if item_grams <= remaining_grams:
            # Consume the entire item
            deducted_in_unit = item.quantity
            remaining_grams -= item_grams
            _log_deduction(item, deducted_in_unit, None)
            item.delete()
        else:
            # Partial deduction
            deducted_in_unit = remaining_grams / grams_per_unit
            item.quantity -= deducted_in_unit
            item.save()
            _log_deduction(item, deducted_in_unit, item.quantity)
            remaining_grams = Decimal('0')

    # Phase 1: deduct from the preferred item first
    if preferred_item_id:
        try:
            preferred = InventoryItem.objects.select_related('inventory').get(
                id=preferred_item_id, user=user
            )
            _deduct_from_item(preferred)
        except InventoryItem.DoesNotExist:
            pass

    # Phase 2: cascade to other items (FEFO)
    if remaining_grams > 0:
        items = InventoryItem.objects.filter(
            user=user, product=product
        ).select_related('inventory').order_by('expiration_date')

        if preferred_item_id:
            items = items.exclude(id=preferred_item_id)

        for item in items:
            if remaining_grams <= 0:
                break
            _deduct_from_item(item)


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
            deduct_from_inventory(user, ingredient.product, amount_consumed, recipe=recipe)

    return created_logs, None
