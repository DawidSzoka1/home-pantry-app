from rest_framework import routers
from . import views

router = routers.DefaultRouter()
router.register(r'notifications', views.NotificationViewSet, basename='notification')

urlpatterns = router.urls
