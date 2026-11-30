from . import views
from rest_framework import routers

router = routers.DefaultRouter()

router.register(r'products', views.ProductViewSet)
router.register(r'units', views.UnitViewSet)
router.register(r'product-unit-conversions', views.ProductUnitConversionViewSet)

urlpatterns = router.urls