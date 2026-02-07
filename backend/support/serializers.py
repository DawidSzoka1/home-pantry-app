from rest_framework import serializers

from support.models import Question, SupportInfo


class QuestionSerializer(serializers.ModelSerializer):
    class Meta:
        model = Question
        fields = '__all__'
        read_only_fields = ('id', 'user', 'created_at', 'updated_at')


class SupportInfoSerializer(serializers.ModelSerializer):
    class Meta:
        model = SupportInfo
        fields = '__all__'
