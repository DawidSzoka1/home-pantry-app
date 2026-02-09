from rest_framework import viewsets, status
from rest_framework.decorators import action
from rest_framework.parsers import MultiPartParser, FormParser, JSONParser
from rest_framework.filters import OrderingFilter, SearchFilter
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework.response import Response

from macros.serializers import DailyLogSerializer, UserMacroGoalsSerializer, FullDayLogSerializer
from users.tools import get_user_from_request

from macros.models import DailyLog, UserMacroGoals, FullDayLog


# Create your views here.


class DailyLogViewSet(viewsets.ModelViewSet):
    queryset = DailyLog.objects.all()
    serializer_class = DailyLogSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    filterset_fields = ['meal_type', 'full_day_log']

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return DailyLog.objects.filter(user=user).select_related('product')

    @action(detail=False, methods=['GET'], url_path=r'by-date/(?P<date>\d{4}-\d{2}-\d{2})', url_name='by-date')
    def get_by_date(self, request, date=None):
        """Get all daily logs for a specific date"""
        user = get_user_from_request(request)
        logs = DailyLog.objects.filter(
            user=user,
            full_day_log__date=date
        ).select_related('product', 'product__nutriments')

        if not logs.exists():
            return Response({
                'error_code': 'NO_LOGS_FOR_DATE',
                'message': f'No logs found for date {date}'
            }, status=status.HTTP_404_NOT_FOUND)

        serializer = self.serializer_class(logs, many=True, context={'request': request})
        return Response({'data': serializer.data})

    @action(detail=False, methods=['GET'], url_path=r'by-meal/(?P<date>\d{4}-\d{2}-\d{2})/(?P<meal_type>\w+)', url_name='by-meal')
    def get_by_meal(self, request, date=None, meal_type=None):
        """Get daily logs for a specific date and meal type"""
        user = get_user_from_request(request)

        valid_meals = ['breakfast', 'lunch', 'dinner', 'snack']
        if meal_type not in valid_meals:
            return Response({
                'error_code': 'INVALID_MEAL_TYPE',
                'message': f'Invalid meal type. Must be one of: {", ".join(valid_meals)}'
            }, status=status.HTTP_400_BAD_REQUEST)

        logs = DailyLog.objects.filter(
            user=user,
            full_day_log__date=date,
            meal_type=meal_type
        ).select_related('product', 'product__nutriments')

        serializer = self.serializer_class(logs, many=True, context={'request': request})
        return Response({'data': serializer.data})


class UserGoalsViewSet(viewsets.ModelViewSet):
    queryset = UserMacroGoals.objects.all()
    serializer_class = UserMacroGoalsSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return UserMacroGoals.objects.filter(user=user)


class FullDayLogViewSet(viewsets.ModelViewSet):
    queryset = FullDayLog.objects.all()
    serializer_class = FullDayLogSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return FullDayLog.objects.filter(user=user).prefetch_related('day_logs__product__nutriments')

    @action(detail=False, methods=['GET'], url_path=r'day-log/(?P<date>\d{4}-\d{2}-\d{2})', url_name='day-log')
    def get_day_log(self, request, date=None):
        user = get_user_from_request(request)
        data = FullDayLog.objects.filter(user=user, date=date).prefetch_related('day_logs__product__nutriments').first()
        if not data:
            return Response({
                'error_code': 'DAY_LOG_NOT_FOUND',
                'message': 'No log found for this date'
            }, status=status.HTTP_404_NOT_FOUND)

        return Response({'data': self.serializer_class(data, many=False).data})

    @action(detail=False, methods=['GET'], url_path=r'from/(?P<date_from>\d{4}-\d{2}-\d{2})/to/(?P<date_to>\d{4}-\d{2}-\d{2})', url_name='from-to')
    def get_from_to(self, request, date_from=None, date_to=None):
        user = get_user_from_request(request)
        data = FullDayLog.objects.filter(
            user=user,
            date__gte=date_from,
            date__lte=date_to
        ).prefetch_related('day_logs__product__nutriments')
        if not data.exists():
            return Response({
                'error_code': 'DAY_LOGS_NOT_FOUND',
                'message': 'No logs found for this date range'
            }, status=status.HTTP_404_NOT_FOUND)
        return Response({'data': self.serializer_class(data, many=True).data})
