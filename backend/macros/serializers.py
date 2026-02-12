from users.tools import get_user_from_request
from . import models
from rest_framework import serializers
from products.serializers import ProductListSerializer


class UserMacroGoalsSerializer(serializers.ModelSerializer):
    class Meta:
        model = models.UserMacroGoals
        fields = '__all__'
        read_only_fields = ('user', 'id')

    def save(self, **kwargs):
        # Pobieranie requesta z kontekstu
        request = self.context.get('request')
        user = get_user_from_request(request)
        kwargs['user'] = user
        return super().save(**kwargs)


class DailyLogSerializer(serializers.ModelSerializer):
    consumed_calories = serializers.SerializerMethodField()
    consumed_protein = serializers.SerializerMethodField()
    consumed_carbohydrates = serializers.SerializerMethodField()
    consumed_fat = serializers.SerializerMethodField()
    product_details = serializers.SerializerMethodField()
    inventory_item_id = serializers.IntegerField(write_only=True, required=False, allow_null=True)

    class Meta:
        model = models.DailyLog
        fields = '__all__'
        read_only_fields = ('user', 'id', 'full_day_log')

    def create(self, validated_data):
        validated_data.pop('inventory_item_id', None)
        return super().create(validated_data)

    def get_consumed_calories(self, obj):
        return float(obj.consumed_calories)

    def get_consumed_protein(self, obj):
        return float(obj.consumed_protein)

    def get_consumed_carbohydrates(self, obj):
        return float(obj.consumed_carbohydrates)

    def get_consumed_fat(self, obj):
        return float(obj.consumed_fat)

    def get_product_details(self, obj):
        if obj.product:
            return ProductListSerializer(obj.product, context=self.context).data
        return None


class FullDayLogSerializer(serializers.ModelSerializer):
    total_calories = serializers.SerializerMethodField()
    total_protein = serializers.SerializerMethodField()
    total_carbohydrates = serializers.SerializerMethodField()
    total_fats = serializers.SerializerMethodField()
    daily_logs = DailyLogSerializer(source='day_logs', many=True, read_only=True)

    class Meta:
        model = models.FullDayLog
        fields = '__all__'
        read_only_fields = ('user', 'id', 'date')

    def get_total_calories(self, obj):
        return sum(log.consumed_calories for log in obj.day_logs.all())

    def get_total_protein(self, obj):
        return sum(log.consumed_protein for log in obj.day_logs.all())

    def get_total_carbohydrates(self, obj):
        return sum(log.consumed_carbohydrates for log in obj.day_logs.all())

    def get_total_fats(self, obj):
        return sum(log.consumed_fat for log in obj.day_logs.all())


class LogRecipeRequestSerializer(serializers.Serializer):
    recipe_id = serializers.IntegerField()
    servings_consumed = serializers.DecimalField(max_digits=10, decimal_places=2)
    meal_type = serializers.ChoiceField(choices=models.DailyLog.MEAL_CHOICES)
    deduct_from_inventory = serializers.BooleanField(default=True)
