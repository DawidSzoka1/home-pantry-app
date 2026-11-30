from . import views

from rest_framework import routers

router = routers.DefaultRouter()
router.register(r'questions', views.QuestionViewSet)
router.register(r'answers', views.AnswerViewSet)
router.register(r'support-info', views.SupportInfoViewSet)

urlpatterns = router.urls
