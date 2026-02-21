"""
Auto-create notifications based on domain events.

Triggers:
- Low stock: when InventoryItem quantity drops to or below threshold
- Expiry: when InventoryItem has expiration_date within 7 days
- New recipe: when a public Recipe is created
"""
from datetime import date
from decimal import Decimal

from django.db.models.signals import post_save
from django.dispatch import receiver
from django.utils import timezone

LOW_STOCK_THRESHOLD = Decimal('100')
EXPIRY_WARNING_DAYS = 7


def _already_notified_today(user, notification_type, dedup_key):
    """Return True if an unread notification of this type with this key exists today."""
    from notifications.models import Notification
    today = timezone.now().date()
    return Notification.objects.filter(
        user=user,
        notification_type=notification_type,
        created_at__date=today,
        received_at__isnull=True,
        title__icontains=dedup_key,
    ).exists()


def _create(user, notification_type, title, message):
    from notifications.models import Notification
    Notification.objects.create(
        user=user,
        notification_type=notification_type,
        title=title,
        message=message,
    )


@receiver(post_save, sender='inventory.InventoryItem')
def on_inventory_item_saved(sender, instance, **kwargs):
    """Check low-stock and expiry conditions when an inventory item is saved."""
    user = instance.user
    if not user:
        return

    product_name = instance.product.name if instance.product else None

    # --- Low stock ---
    if (
        product_name
        and instance.quantity is not None
        and Decimal('0') < instance.quantity <= LOW_STOCK_THRESHOLD
        and not _already_notified_today(user, 'l', product_name[:40])
    ):
        unit = instance.unit_of_measure or ''
        _create(
            user=user,
            notification_type='l',
            title=f'Low stock: {product_name}',
            message=(
                f'{product_name} is running low — only {instance.quantity} {unit} remaining. '
                f'Consider restocking soon.'
            ),
        )

    # --- Expiry ---
    if instance.expiration_date and product_name:
        days = (instance.expiration_date - date.today()).days
        if 0 <= days <= EXPIRY_WARNING_DAYS and not _already_notified_today(user, 'e', product_name[:40]):
            if days == 0:
                when = 'today'
            elif days == 1:
                when = 'tomorrow'
            else:
                when = f'in {days} days'
            _create(
                user=user,
                notification_type='e',
                title=f'Expires soon: {product_name}',
                message=(
                    f'{product_name} expires {when} ({instance.expiration_date}). '
                    f'Use it before it goes bad!'
                ),
            )


@receiver(post_save, sender='recipe.Recipe')
def on_recipe_created(sender, instance, created, **kwargs):
    """Notify the recipe author when their recipe is published."""
    if not created:
        return
    user = instance.created_by
    if not user:
        return
    is_public = getattr(instance, 'is_public', False) or getattr(instance, 'is_published', False)
    if is_public:
        _create(
            user=user,
            notification_type='n',
            title=f'Recipe published: {instance.name}',
            message=(
                f'Your recipe "{instance.name}" is now public and available to all users. '
                f'Enjoy cooking!'
            ),
        )
