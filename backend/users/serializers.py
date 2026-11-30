from rest_framework import serializers

from utils.serializers import ImageSerializer
from utils.images import compress_image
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
            'date_joined',
        ]
        read_only_fields = ['username', 'email', 'date_joined']

    def validate_image(self, value):
        """Compress image before saving"""
        if value:
            return compress_image(value)
        return value

    def validate_gender(self, value):
        """Validate gender field"""
        if value and value not in ['M', 'F']:
            raise serializers.ValidationError("Gender must be 'M' or 'F'")
        return value

    def validate_weight(self, value):
        """Validate weight is positive"""
        if value is not None and value < 0:
            raise serializers.ValidationError("Weight must be positive")
        return value

    def validate_height(self, value):
        """Validate height is positive"""
        if value is not None and value < 0:
            raise serializers.ValidationError("Height must be positive")
        return value


class AllTimeStatsSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.AllTimeStats
        fields = '__all__'
        read_only_fields = ['user', 'id']
