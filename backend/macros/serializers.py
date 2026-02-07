from django.db.models import Sum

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


class FullDayLogSerializer(serializers.ModelSerializer):
    total_calories = serializers.IntegerField(source='total_calories')
    total_protein = serializers.IntegerField(source='total_protein')
    total_carbohydrates = serializers.IntegerField(source='total_carbohydrates')
    total_fats = serializers.IntegerField(source='total_fats')

    class Meta:
        model = models.FullDayLog
        fields = '__all__'
        read_only_fields = ('user', 'id', 'date')
