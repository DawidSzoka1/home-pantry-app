from rest_framework import routers
from . import views

router = routers.DefaultRouter()

router.register(r'daily-logs', views.DailyLogViewSet)
router.register(r'user-goals', views.UserGoalsViewSet)
router.register(r'full-daily-log', views.FullDayLogViewSet)

urlpatterns = router.urls