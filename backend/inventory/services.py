from inventory.models import InventoryLog


def log_inventory_change(user, product, inventory, change_type, quantity_change,
                         quantity_after=None, unit_of_measure='g', recipe=None):
    """
    Create an InventoryLog entry.

    Args:
        user: User who owns the inventory
        product: Product instance (or None)
        inventory: Inventory instance (or None)
        change_type: One of ADDED, REMOVED, INCREASED, DECREASED, RECIPE_USED
        quantity_change: Amount changed (always positive)
        quantity_after: Resulting quantity after change (None if item deleted)
        unit_of_measure: Unit string (default 'g')
        recipe: Recipe instance (only for RECIPE_USED)
    """
    InventoryLog.objects.create(
        user=user,
        product=product,
        inventory=inventory,
        change_type=change_type,
        quantity_change=abs(quantity_change),
        quantity_after=quantity_after,
        unit_of_measure=unit_of_measure,
        recipe=recipe,
    )
