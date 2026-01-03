from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.filters import OrderingFilter, SearchFilter
from django.db.models import Q
from users.tools import get_user_from_request
from . import models
from . import serializers
from . import filters
from rest_framework import viewsets


# Create your views here.

class RecipeViewSet(viewsets.ModelViewSet):
    queryset = models.Recipe.objects.all()
    serializer_class = serializers.RecipeSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    filterset_class = filters.RecipeFilter
    ordering_fields = ('name', 'cook_time_minutes', 'last_used_at')
    ordering = ('name',)
    search_fields = ['name', 'cook_time_minutes']

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return super().get_queryset().filter(Q(is_published=True) | Q(created_by=user))


class IngredientViewSet(viewsets.ModelViewSet):
    queryset = models.Ingredient.objects.all()
    serializer_class = serializers.IngredientSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    filterset_class = filters.IngredientFilter
    ordering_fields = ('product__name',)
    ordering = ('amount',)
    search_fields = ['product__name', 'product__brand']
