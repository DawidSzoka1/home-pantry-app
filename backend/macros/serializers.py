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
    consumed_sugar = serializers.SerializerMethodField()
    consumed_saturated_fat = serializers.SerializerMethodField()
    consumed_fiber = serializers.SerializerMethodField()
    consumed_salt = serializers.SerializerMethodField()
    consumed_sodium = serializers.SerializerMethodField()
    consumed_caffeine = serializers.SerializerMethodField()
    consumed_cholesterol = serializers.SerializerMethodField()
    nutriscore_grade = serializers.SerializerMethodField()
    nova_group = serializers.SerializerMethodField()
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

    def get_consumed_sugar(self, obj):
        return float(obj.consumed_sugar)

    def get_consumed_saturated_fat(self, obj):
        return float(obj.consumed_saturated_fat)

    def get_consumed_fiber(self, obj):
        return float(obj.consumed_fiber)

    def get_consumed_salt(self, obj):
        return float(obj.consumed_salt)

    def get_consumed_sodium(self, obj):
        return float(obj.consumed_sodium)

    def get_consumed_caffeine(self, obj):
        return float(obj.consumed_caffeine)

    def get_consumed_cholesterol(self, obj):
        return float(obj.consumed_cholesterol)

    def get_nutriscore_grade(self, obj):
        return obj.nutriscore_grade

    def get_nova_group(self, obj):
        return obj.nova_group

    def get_product_details(self, obj):
        if obj.product:
            return ProductListSerializer(obj.product, context=self.context).data
        return None


class FullDayLogSerializer(serializers.ModelSerializer):
    total_calories = serializers.SerializerMethodField()
    total_protein = serializers.SerializerMethodField()
    total_carbohydrates = serializers.SerializerMethodField()
    total_fats = serializers.SerializerMethodField()
    total_sugar = serializers.SerializerMethodField()
    total_saturated_fat = serializers.SerializerMethodField()
    total_fiber = serializers.SerializerMethodField()
    total_salt = serializers.SerializerMethodField()
    total_sodium = serializers.SerializerMethodField()
    total_caffeine = serializers.SerializerMethodField()
    total_cholesterol = serializers.SerializerMethodField()
    avg_nutriscore = serializers.SerializerMethodField()
    avg_nova_group = serializers.SerializerMethodField()
    daily_logs = DailyLogSerializer(source='day_logs', many=True, read_only=True)

    class Meta:
        model = models.FullDayLog
        fields = '__all__'
        read_only_fields = ('user', 'id', 'date')

    def _logs(self, obj):
        return obj.day_logs.all()

    def get_total_calories(self, obj):
        return sum(log.consumed_calories for log in self._logs(obj))

    def get_total_protein(self, obj):
        return sum(log.consumed_protein for log in self._logs(obj))

    def get_total_carbohydrates(self, obj):
        return sum(log.consumed_carbohydrates for log in self._logs(obj))

    def get_total_fats(self, obj):
        return sum(log.consumed_fat for log in self._logs(obj))

    def get_total_sugar(self, obj):
        return sum(log.consumed_sugar for log in self._logs(obj))

    def get_total_saturated_fat(self, obj):
        return sum(log.consumed_saturated_fat for log in self._logs(obj))

    def get_total_fiber(self, obj):
        return sum(log.consumed_fiber for log in self._logs(obj))

    def get_total_salt(self, obj):
        return sum(log.consumed_salt for log in self._logs(obj))

    def get_total_sodium(self, obj):
        return sum(log.consumed_sodium for log in self._logs(obj))

    def get_total_caffeine(self, obj):
        return sum(log.consumed_caffeine for log in self._logs(obj))

    def get_total_cholesterol(self, obj):
        return sum(log.consumed_cholesterol for log in self._logs(obj))

    def get_avg_nutriscore(self, obj):
        """Average NutriScore grade for the day (A=1, B=2, ... E=5), returned as letter."""
        grade_map = {'a': 1, 'b': 2, 'c': 3, 'd': 4, 'e': 5}
        reverse_map = {1: 'A', 2: 'B', 3: 'C', 4: 'D', 5: 'E'}
        grades = []
        for log in self._logs(obj):
            g = log.nutriscore_grade
            if g and g.lower() in grade_map:
                grades.append(grade_map[g.lower()])
        if not grades:
            return None
        avg = round(sum(grades) / len(grades))
        return reverse_map.get(avg)


    def get_avg_nova_group(self, obj):
        """Average NOVA group for the day (1-4), returned as float rounded to 1 decimal."""
        groups = [log.nova_group for log in self._logs(obj) if log.nova_group is not None]
        if not groups:
            return None
        return round(sum(groups) / len(groups), 1)


class LogRecipeRequestSerializer(serializers.Serializer):
    recipe_id = serializers.IntegerField()
    servings_consumed = serializers.DecimalField(max_digits=10, decimal_places=2)
    meal_type = serializers.ChoiceField(choices=models.DailyLog.MEAL_CHOICES)
    deduct_from_inventory = serializers.BooleanField(default=True)
