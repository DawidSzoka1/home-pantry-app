from . import views
from rest_framework import routers

router = routers.DefaultRouter()

router.register(r'products', views.ProductViewSet)

urlpatterns = router.urls