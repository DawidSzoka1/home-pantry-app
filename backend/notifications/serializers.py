from rest_framework import serializers
from . import models


class NotificationSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.Notification
        fields = '__all__'
        read_only_fields = ('created_at', 'updated_at', 'user')
