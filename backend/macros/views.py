from django.utils import timezone

from rest_framework import viewsets
from rest_framework.decorators import action
from rest_framework.parsers import MultiPartParser, FormParser, JSONParser
from rest_framework.filters import OrderingFilter, SearchFilter
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.response import Response

from macros.serializers import DailyLogSerializer, UserMacroGoalsSerializer
from users.tools import get_user_from_request

from macros.models import DailyLog, UserMacroGoals


# Create your views here.


class DailyLogViewSet(viewsets.ModelViewSet):
    queryset = DailyLog.objects.all()
    serializer_class = DailyLogSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return DailyLog.objects.filter(user=user)

    @action(detail=False, methods=['GET'], url_path='daily/(?P<date>[\w-]+)')
    def get_daily_logs(self, request, date=None):
        user = get_user_from_request(request)
        from_date = date if date else timezone.now()
        logs = DailyLog.objects.filter(user=user, date=from_date)

        return Response({'logs': DailyLogSerializer(logs, many=True).data})



class UserGoalsViewSet(viewsets.ModelViewSet):
    queryset = UserMacroGoals.objects.all()
    serializer_class = UserMacroGoalsSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return UserMacroGoals.objects.filter(user=user).first()
