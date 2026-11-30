from rest_framework import serializers
from . import models


class NotificationSerializer(serializers.ModelSerializer):
    is_read = serializers.SerializerMethodField()

    class Meta:
        model = models.Notification
        fields = '__all__'
        read_only_fields = ('created_at', 'updated_at', 'user')

    def get_is_read(self, obj):
        return obj.received_at is not None
