from rest_framework import routers
from . import views

router = routers.DefaultRouter()

router.register(r'daily-logs', views.DailyLogViewSet)
router.register(r'user-goals', views.UserGoalsViewSet)

urlpatterns = router.urls