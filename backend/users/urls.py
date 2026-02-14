from django.urls import path, include
from rest_framework import routers

from . import views

router = routers.DefaultRouter()
router.register(r'auth', views.LoginViewSet, basename='auth')
urlpatterns = [
    path('auth/register/', views.RegisterView.as_view(), name='register'),
    path('', include(router.urls)),
    path('auth/logout/', views.LogoutView.as_view(), name='logout'),
    path('auth/change-password/', views.ChangePasswordView.as_view(), name='change-password'),
    path('auth/forgot-password/', views.ForgotPasswordView.as_view(), name='forgot-password'),
    path('auth/reset-password/', views.ResetPasswordView.as_view(), name='reset-password'),
    path('profile/', views.ProfileView.as_view(), name='profile'),
    path('stats/', views.AllTimeStatsView.as_view(), name='stats'),
]
