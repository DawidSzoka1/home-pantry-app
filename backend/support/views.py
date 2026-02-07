from rest_framework import viewsets
from rest_framework.parsers import MultiPartParser, JSONParser, FormParser

from . import models
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.filters import OrderingFilter, SearchFilter

from .serializers import QuestionSerializer, SupportInfoSerializer


# Create your views here.


class QuestionViewSet(viewsets.ModelViewSet):
    queryset = models.Question.objects.all()
    serializer_class = QuestionSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    parser_classes = (MultiPartParser, JSONParser, FormParser)


class SupportInfoViewSet(viewsets.ModelViewSet):
    queryset = models.SupportInfo.objects.all()
    serializer_class = SupportInfoSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    parser_classes = (MultiPartParser, JSONParser, FormParser)

    def get_queryset(self):
        return self.queryset.first()
