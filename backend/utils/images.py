import io
import os
import uuid
from PIL import Image
from django.core.files.uploadedfile import InMemoryUploadedFile
from django.conf import settings


def compress_image(image_file, max_size=None, quality=None):
    """
    Compress and resize an uploaded image.

    Args:
        image_file: Django UploadedFile or file-like object
        max_size: Tuple (width, height) for max dimensions
        quality: JPEG quality (1-100)

    Returns:
        InMemoryUploadedFile with compressed image
    """
    max_size = max_size or getattr(settings, 'IMAGE_MAX_SIZE', (800, 800))
    quality = quality or getattr(settings, 'IMAGE_QUALITY', 85)

    # Open image
    img = Image.open(image_file)

    # Convert RGBA to RGB (for JPEG compatibility)
    if img.mode in ('RGBA', 'P'):
        img = img.convert('RGB')

    # Resize if larger than max_size
    img.thumbnail(max_size, Image.Resampling.LANCZOS)

    # Save to buffer
    output = io.BytesIO()
    img.save(output, format='JPEG', quality=quality, optimize=True)
    output.seek(0)

    # Generate unique filename
    filename = f"{uuid.uuid4().hex}.jpg"

    return InMemoryUploadedFile(
        file=output,
        field_name='image',
        name=filename,
        content_type='image/jpeg',
        size=output.getbuffer().nbytes,
        charset=None
    )


def get_upload_path(instance, filename):
    """
    Generate upload path for images.
    Format: <model_name>/<year>/<month>/<uuid>.jpg
    """
    from datetime import datetime

    model_name = instance.__class__.__name__.lower()
    now = datetime.now()
    ext = os.path.splitext(filename)[1].lower() or '.jpg'
    new_filename = f"{uuid.uuid4().hex}{ext}"

    return f"{model_name}/{now.year}/{now.month:02d}/{new_filename}"


def get_product_image_path(instance, filename):
    """Upload path for product images."""
    ext = os.path.splitext(filename)[1].lower() or '.jpg'
    new_filename = f"{uuid.uuid4().hex}{ext}"
    return f"products/{new_filename}"


def get_recipe_image_path(instance, filename):
    """Upload path for recipe images."""
    ext = os.path.splitext(filename)[1].lower() or '.jpg'
    new_filename = f"{uuid.uuid4().hex}{ext}"
    return f"recipes/{new_filename}"


def get_user_image_path(instance, filename):
    """Upload path for user images."""
    ext = os.path.splitext(filename)[1].lower() or '.jpg'
    new_filename = f"{uuid.uuid4().hex}{ext}"
    return f"users/{new_filename}"