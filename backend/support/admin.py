from django.contrib import admin

from .models import Question, Answer, SupportInfo


class AnswerInline(admin.TabularInline):
    model = Answer
    extra = 1
    readonly_fields = ('created_at',)


@admin.register(Question)
class QuestionAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'first_name', 'last_name', 'email', 'type', 'status', 'created_at')
    list_filter = ('status', 'type', 'created_at')
    search_fields = ('first_name', 'last_name', 'email', 'message')
    inlines = [AnswerInline]


@admin.register(Answer)
class AnswerAdmin(admin.ModelAdmin):
    list_display = ('id', 'question', 'admin', 'created_at')
    list_filter = ('created_at',)
    search_fields = ('message',)


@admin.register(SupportInfo)
class SupportInfoAdmin(admin.ModelAdmin):
    list_display = ('contact_email', 'phone_number', 'working_hours')
