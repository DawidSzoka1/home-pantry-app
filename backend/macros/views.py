from rest_framework import viewsets, status
from rest_framework.decorators import action
from rest_framework.parsers import MultiPartParser, FormParser, JSONParser
from rest_framework.filters import OrderingFilter, SearchFilter
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.response import Response

from django.db.models.functions import Coalesce
from django.db.models import Sum
from macros.serializers import DailyLogSerializer, UserMacroGoalsSerializer, FullDayLogSerializer
from users.tools import get_user_from_request

from macros.models import DailyLog, UserMacroGoals, FullDayLog


# Create your views here.


class DailyLogViewSet(viewsets.ModelViewSet):
    queryset = DailyLog.objects.all()
    serializer_class = DailyLogSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return DailyLog.objects.filter(user=user)


class UserGoalsViewSet(viewsets.ModelViewSet):
    queryset = UserMacroGoals.objects.all()
    serializer_class = UserMacroGoalsSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return UserMacroGoals.objects.filter(user=user).first()


class FullDayLogViewSet(viewsets.ModelViewSet):
    queryset = FullDayLog.objects.all()
    serializer_class = FullDayLogSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)

    def annotate_queryset(self, queryset):
        queryset = queryset.annotate(
            total_calories=Coalesce(Sum('day_logs__consumed_calories'), 0),
            total_fats=Coalesce(Sum('day_logs__consumed_fat'), 0),
            total_carbohydrates=Coalesce(Sum('day_logs__consumed_carbohydrates'), 0),
            toal_protein=Coalesce(Sum('day_logs__consumed_protein'), 0),
        )
        return queryset

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return self.annotate_queryset(self.queryset.filter(user=user))

    @action(detail=False, methods=['GET'], url_path='day-log/?(?P<day>\d+)', url_name='day-log')
    def get_day_log(self, day=None):
        user = get_user_from_request(self.request)
        data = FullDayLog.objects.filter(user=user, day=day).first()
        if not data:
            try:
                data = FullDayLog(user=user, day=day)
            except Exception as e:
                return Response({'error': 'No such day'}, status=status.HTTP_404_NOT_FOUND)

        return Response({'data': self.serializer_class(self.annotate_queryset(data), many=False).data})

    @action(detail=False, methods=['GET'], url_path='from/?(?P<day>\d+)/to/?(P<day2>\d+)', url_name='from-to')
    def get_from_to(self, day2=None, day=None):
        user = get_user_from_request(self.request)
        data = FullDayLog.objects.filter(user=user, day__gte=day, day__lte=day2)
        if not data:
            return Response({'error': 'No such day'}, status=status.HTTP_404_NOT_FOUND)
        return Response({'data': self.serializer_class(self.annotate_queryset(data), many=True).data})
