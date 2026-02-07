from rest_framework import serializers

from utils.serializers import ImageSerializer
from . import models


class UserSerializer(ImageSerializer):
    class Meta:
        model = models.User
        fields = [
            'username',
            'email',
            'first_name',
            'last_name',
            'image_url',
            'image',
            'gender',
            'weight',
            'height',
            'birthday',
            'data_joined',
        ]


class AllTimeStatsSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.AllTimeStats
        fields = '__all__'
