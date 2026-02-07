from rest_framework import viewsets
from rest_framework.parsers import MultiPartParser, FormParser, JSONParser

from rest_framework.filters import OrderingFilter, SearchFilter
from django_filters.rest_framework import DjangoFilterBackend
from notifications.models import Notification
from notifications.serializers import NotificationSerializer
from users.tools import get_user_from_request


# Create your views here.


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

