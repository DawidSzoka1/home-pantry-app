from rest_framework import serializers

from support.models import Question, SupportInfo, Answer


class AnswerSerializer(serializers.ModelSerializer):
    admin_username = serializers.CharField(source='admin.username', read_only=True)

    class Meta:
        model = Answer
        fields = ('id', 'question', 'admin', 'admin_username', 'message', 'created_at')
        read_only_fields = ('id', 'admin', 'admin_username', 'created_at')


class QuestionSerializer(serializers.ModelSerializer):
    answers = AnswerSerializer(many=True, read_only=True)

    class Meta:
        model = Question
        fields = '__all__'
        read_only_fields = ('id', 'user', 'created_at', 'updated_at', 'status')


class SupportInfoSerializer(serializers.ModelSerializer):
    class Meta:
        model = SupportInfo
        fields = '__all__'
