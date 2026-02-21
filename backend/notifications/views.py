from django.utils import timezone
from django_filters.rest_framework import DjangoFilterBackend
from rest_framework import viewsets, status
from rest_framework.decorators import action
from rest_framework.filters import OrderingFilter, SearchFilter
from rest_framework.parsers import MultiPartParser, FormParser, JSONParser
from rest_framework.response import Response

from notifications.models import Notification
from notifications.serializers import NotificationSerializer
from users.tools import get_user_from_request


class NotificationViewSet(viewsets.ModelViewSet):
    queryset = Notification.objects.all()
    serializer_class = NotificationSerializer
    parser_classes = [MultiPartParser, FormParser, JSONParser]
    filter_backends = (DjangoFilterBackend, OrderingFilter, SearchFilter)
    ordering_fields = ('created_at', 'updated_at')
    search_fields = ('title', 'notification_type')

    def get_queryset(self):
        user = get_user_from_request(self.request)
        return self.queryset.filter(user=user).order_by('-created_at')

    @action(detail=True, methods=['POST'], url_path='mark-read')
    def mark_read(self, request, pk=None):
        """Mark a notification as read (set received_at to now)."""
        notification = self.get_object()
        if notification.received_at is None:
            notification.received_at = timezone.now()
            notification.save(update_fields=['received_at'])
        return Response(self.get_serializer(notification).data)

    @action(detail=False, methods=['POST'], url_path='mark-all-read')
    def mark_all_read(self, request):
        """Mark all unread notifications as read."""
        user = get_user_from_request(request)
        now = timezone.now()
        updated = Notification.objects.filter(user=user, received_at__isnull=True).update(received_at=now)
        return Response({'marked_read': updated})

    @action(detail=False, methods=['GET'], url_path='unread-count')
    def unread_count(self, request):
        """Return count of unread notifications."""
        user = get_user_from_request(request)
        count = Notification.objects.filter(user=user, received_at__isnull=True).count()
        return Response({'count': count})
