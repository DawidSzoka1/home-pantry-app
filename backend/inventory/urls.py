from rest_framework import routers
from . import views

router = routers.DefaultRouter()

router.register(r'inventory', views.InventoryViewSet)
router.register(r'inventory-item', views.InventoryItemViewSet)
urlpatterns = router.urls