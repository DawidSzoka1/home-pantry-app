import utils.images
from django.db import migrations, models
import django.db.models.deletion


class Migration(migrations.Migration):

    dependencies = [
        ('products', '0007_product_image'),
    ]

    operations = [
        migrations.CreateModel(
            name='ProductImage',
            fields=[
                ('id', models.BigAutoField(auto_created=True, primary_key=True, serialize=False, verbose_name='ID')),
                ('image', models.ImageField(upload_to=utils.images.get_product_image_path)),
                ('image_type', models.CharField(
                    choices=[
                        ('front', 'Front'),
                        ('back', 'Back'),
                        ('nutrition', 'Nutrition'),
                        ('label', 'Label'),
                        ('other', 'Other'),
                    ],
                    default='other',
                    max_length=20,
                )),
                ('order', models.PositiveIntegerField(default=0)),
                ('product', models.ForeignKey(
                    on_delete=django.db.models.deletion.CASCADE,
                    related_name='additional_images',
                    to='products.product',
                )),
            ],
            options={
                'ordering': ['order'],
            },
        ),
    ]
