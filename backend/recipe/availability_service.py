from decimal import Decimal
from datetime import date, timedelta

from django.db import models as db_models

from inventory.models import InventoryItem
from products.models import ProductUnitConversion, Unit

ZERO = Decimal('0')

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


def _get_inventory_grams(item):
    """Convert an InventoryItem's quantity to grams."""
    unit_name = (item.unit_of_measure or 'g').strip().lower()

    if unit_name in _UNIT_TO_GRAMS:
        return item.quantity * _UNIT_TO_GRAMS[unit_name]

    if item.product_id:
        try:
            unit = Unit.objects.get(
                db_models.Q(name__iexact=unit_name) | db_models.Q(abbreviation__iexact=unit_name)
            )
            conversion = ProductUnitConversion.objects.get(product=item.product, unit=unit)
            return item.quantity * conversion.weight
        except (Unit.DoesNotExist, Unit.MultipleObjectsReturned, ProductUnitConversion.DoesNotExist):
            pass

    return item.quantity  # fallback: treat as grams


def _get_ingredient_grams(ingredient):
    """Convert an Ingredient's amount to grams using its unit FK."""
    if ingredient.unit is None or ingredient.unit.is_base_unit:
        return ingredient.amount

    try:
        conversion = ProductUnitConversion.objects.get(
            product=ingredient.product,
            unit=ingredient.unit,
        )
        return ingredient.amount * conversion.weight
    except ProductUnitConversion.DoesNotExist:
        return ingredient.amount


def build_user_inventory_map(user):
    """
    Build a map of {product_id: total_grams} for all user inventory items.
    Single DB query, sums across all inventories.
    """
    items = InventoryItem.objects.filter(user=user).select_related('product')
    inventory_map = {}
    for item in items:
        grams = _get_inventory_grams(item)
        inventory_map[item.product_id] = inventory_map.get(item.product_id, ZERO) + grams
    return inventory_map


def build_inventory_map_for_inventories(user, inventory_ids):
    """
    Build a map of {product_id: total_grams} for specified inventories.
    If inventory_ids is empty, falls back to all user inventory items.
    Excludes expired items (expiration_date < today).
    """
    today = date.today()
    if inventory_ids:
        items = InventoryItem.objects.filter(
            user=user, inventory_id__in=inventory_ids, quantity__gt=0
        ).exclude(expiration_date__lt=today).select_related('product')
    else:
        items = InventoryItem.objects.filter(
            user=user, quantity__gt=0
        ).exclude(expiration_date__lt=today).select_related('product')
    inventory_map = {}
    for item in items:
        grams = _get_inventory_grams(item)
        inventory_map[item.product_id] = inventory_map.get(item.product_id, ZERO) + grams
    return inventory_map


def build_expiring_soon_product_ids(user, inventory_ids=None, days=7):
    """
    Return a set of product_ids that have at least one non-expired inventory item
    expiring within `days` days. Used to boost recipes that would use these products.
    """
    today = date.today()
    threshold = today + timedelta(days=days)
    qs = InventoryItem.objects.filter(
        user=user,
        quantity__gt=0,
        expiration_date__gte=today,
        expiration_date__lte=threshold,
    )
    if inventory_ids:
        qs = qs.filter(inventory_id__in=inventory_ids)
    return set(qs.values_list('product_id', flat=True))


def compute_expiry_bonus(recipe, expiring_product_ids):
    """
    Fraction of a recipe's ingredients that are expiring soon.
    Returns a float in [0.0, 1.0] used to prioritise recipes that help
    consume products before they go bad.
    """
    ingredients = list(recipe.ingredients.all())
    if not ingredients:
        return 0.0
    expiring_count = sum(1 for ing in ingredients if ing.product_id in expiring_product_ids)
    return expiring_count / len(ingredients)


def compute_coverage_score(recipe, inventory_map):
    """
    Compute coverage score for a recipe: fraction of ingredients for which
    the user has *enough* quantity (in grams), not just any amount.

    Returns a float in [0.0, 1.0].
    """
    ingredients = list(recipe.ingredients.all())
    total = len(ingredients)
    if total == 0:
        return 0.0
    available = sum(
        1 for ing in ingredients
        if inventory_map.get(ing.product_id, ZERO) >= _get_ingredient_grams(ing)
    )
    return available / total


def check_recipe_availability(recipe, inventory_map):
    """
    Check ingredient availability for a single recipe.

    Args:
        recipe: Recipe with prefetched ingredients (ingredients__product, ingredients__unit)
        inventory_map: dict {product_id: Decimal(total_grams)}

    Returns:
        {
            'can_make': bool,
            'missing_ingredients_count': int,
            'ingredients': [per-ingredient details]
        }
    """
    ingredients_info = []
    missing_count = 0

    for ingredient in recipe.ingredients.all():
        required_grams = _get_ingredient_grams(ingredient)
        available_grams = inventory_map.get(ingredient.product_id, ZERO)
        is_available = available_grams >= required_grams
        missing_grams = max(ZERO, required_grams - available_grams)

        if not is_available:
            missing_count += 1

        unit_abbr = ingredient.unit.abbreviation if ingredient.unit else 'g'
        ingredients_info.append({
            'ingredient_id': ingredient.id,
            'product_id': ingredient.product_id,
            'product_name': ingredient.product.name,
            'required_amount': float(required_grams),
            'required_display': f"{ingredient.amount} {unit_abbr}",
            'available_amount': float(available_grams),
            'is_available': is_available,
            'missing_amount': float(missing_grams),
        })

    return {
        'can_make': missing_count == 0,
        'missing_ingredients_count': missing_count,
        'ingredients': ingredients_info,
    }


def check_recipes_availability_batch(recipes, user):
    """
    Batch availability check for list view.
    Builds inventory map once, then checks each recipe.

    Returns: dict {recipe_id: {'can_make': bool, 'missing_ingredients_count': int}}
    """
    inventory_map = build_user_inventory_map(user)
    results = {}
    for recipe in recipes:
        result = check_recipe_availability(recipe, inventory_map)
        results[recipe.id] = {
            'can_make': result['can_make'],
            'missing_ingredients_count': result['missing_ingredients_count'],
        }
    return results
