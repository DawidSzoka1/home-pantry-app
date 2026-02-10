from rest_framework import viewsets
from rest_framework.parsers import MultiPartParser, JSONParser, FormParser
from rest_framework.permissions import IsAdminUser

from . import models
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.filters import OrderingFilter, SearchFilter
from users.tools import get_user_from_request

from .serializers import QuestionSerializer, SupportInfoSerializer, AnswerSerializer


class QuestionViewSet(viewsets.ModelViewSet):
    queryset = models.Question.objects.all().prefetch_related('answers')
    serializer_class = QuestionSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    parser_classes = (MultiPartParser, JSONParser, FormParser)
    search_fields = ['message', 'first_name', 'last_name', 'email']
    filterset_fields = ['status', 'type']
    ordering_fields = ('created_at', 'updated_at', 'status')

    def get_queryset(self):
        user = get_user_from_request(self.request)
        if user.is_staff:
            return super().get_queryset()
        return super().get_queryset().filter(user=user)

    def perform_create(self, serializer):
        user = get_user_from_request(self.request)
        serializer.save(user=user)


class AnswerViewSet(viewsets.ModelViewSet):
    queryset = models.Answer.objects.all().select_related('admin', 'question')
    serializer_class = AnswerSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    parser_classes = (MultiPartParser, JSONParser, FormParser)
    filterset_fields = ['question']

    def get_permissions(self):
        if self.action in ('create', 'update', 'partial_update', 'destroy'):
            return [IsAdminUser()]
        return super().get_permissions()

    def get_queryset(self):
        user = get_user_from_request(self.request)
        if user.is_staff:
            return super().get_queryset()
        return super().get_queryset().filter(question__user=user)

    def perform_create(self, serializer):
        admin = get_user_from_request(self.request)
        answer = serializer.save(admin=admin)
        question = answer.question
        question.status = 'REPLIED'
        question.save(update_fields=['status', 'updated_at'])


class SupportInfoViewSet(viewsets.ModelViewSet):
    queryset = models.SupportInfo.objects.all()
    serializer_class = SupportInfoSerializer
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    parser_classes = (MultiPartParser, JSONParser, FormParser)
