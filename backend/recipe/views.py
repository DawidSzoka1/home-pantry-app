from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.filters import OrderingFilter, SearchFilter
from rest_framework.decorators import action
from rest_framework.response import Response
from rest_framework.parsers import MultiPartParser, FormParser, JSONParser
from rest_framework import viewsets, status
from django.db.models import Q

from users.tools import get_user_from_request
from . import models
from . import serializers
from . import filters
from .serializers import RecipeListSerializer
from .utils import recommend, similar_to


class RecipeViewSet(viewsets.ModelViewSet):
    queryset = models.Recipe.objects.all()
    serializer_class = serializers.RecipeSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    filterset_class = filters.RecipeFilter
    ordering_fields = ('name', 'cook_time_minutes', 'last_used_at')
    ordering = ('name',)
    search_fields = ['name', 'cook_time_minutes']

    def get_serializer_class(self):
        if self.action == 'list':
            return serializers.RecipeListSerializer
        elif self.action == 'retrieve':
            return serializers.RecipeSerializer

        return self.serializer_class

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return super().get_queryset().filter(Q(is_public=True) | Q(created_by=user))

    def perform_create(self, serializer):
        user = get_user_from_request(self.request)
        serializer.save(created_by=user)

    @action(detail=True, methods=['POST'], url_path='upload-image')
    def upload_image(self, request, pk=None):
        """Upload or update recipe image."""
        recipe = self.get_object()
        image = request.FILES.get('image')

        if not image:
            return Response(
                {'error_code': 'IMAGE_REQUIRED', 'message': 'Image file is required'},
                status=status.HTTP_400_BAD_REQUEST
            )

        # Delete old image if exists
        if recipe.image:
            recipe.image.delete(save=False)

        serializer = self.get_serializer(recipe, data={'image': image}, partial=True)
        serializer.is_valid(raise_exception=True)
        serializer.save()

        return Response({
            'message': 'Image uploaded successfully',
            'image_url': serializer.data.get('image_url')
        })

    @action(detail=True, methods=['DELETE'], url_path='delete-image')
    def delete_image(self, request, pk=None):
        """Delete recipe image."""
        recipe = self.get_object()

        if recipe.image:
            recipe.image.delete(save=True)
            return Response({'message': 'Image deleted successfully'})

        return Response(
            {'error_code': 'NO_IMAGE', 'message': 'Recipe has no image'},
            status=status.HTTP_404_NOT_FOUND
        )

    @action(detail=False, methods=['GET'], url_path='recommend')
    def recommend(self, request):
        """Generate recipe recommendations."""
        user = get_user_from_request(self.request)
        recipes = recommend(user)
        return Response(data={"data": RecipeListSerializer(recipes, many=True).data})

    @action(detail=True, methods=['GET'], url_path='similar/?(P<pk>[0-9]+)')
    def similar_recipes(self, request, pk=None):
        user = get_user_from_request(self.request)
        recipe = models.Recipe.objects.filter(pk=pk).first()
        if not recipe:
            return Response({"error_code": "RECIPE_NOT_FOUND", "message": "Recipe not found"},
                            status=status.HTTP_404_NOT_FOUND)
        similar = similar_to(user, recipe)
        return Response({"data": RecipeListSerializer(similar, many=True).data})


class IngredientViewSet(viewsets.ModelViewSet):
    queryset = models.Ingredient.objects.all()
    serializer_class = serializers.IngredientSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    filterset_class = filters.IngredientFilter
    ordering_fields = ('product__name',)
    ordering = ('amount',)
    search_fields = ['product__name', 'product__brand']
