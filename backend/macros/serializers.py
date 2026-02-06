from . import models
from rest_framework import serializers


class UserMacroGoalsSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.UserMacroGoals
        fields = '__all__'
        read_only_fields = ('user', 'id')


class DailyLogSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.DailyLog
        fields = '__all__'
        read_only_fields = ('user', 'id')
