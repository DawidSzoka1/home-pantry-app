from django.db import models

from users.models import User

QUESTION_TYPES = (
    ('GEN', 'General'),
    ('BUG', 'Bug Report'),
    ('FEA', 'Feature Request'),
    ('ACC', 'Account Issue'),
    ('OTH', 'Other'),
)

QUESTION_STATUSES = (
    ('NEW', 'New'),
    ('IN_PROGRESS', 'In Progress'),
    ('REPLIED', 'Replied'),
    ('RESOLVED', 'Resolved'),
    ('CLOSED', 'Closed'),
)


class Question(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name='questions')
    first_name = models.CharField(max_length=100, blank=True)
    last_name = models.CharField(max_length=100, blank=True)
    email = models.EmailField(blank=True)

    type = models.CharField(max_length=3, choices=QUESTION_TYPES, default='GEN')
    status = models.CharField(max_length=11, choices=QUESTION_STATUSES, default='NEW')

    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    message = models.TextField(blank=True)

    class Meta:
        ordering = ['-created_at']

    def __str__(self):
        return f"Question #{self.pk} by {self.user}"


class Answer(models.Model):
    question = models.ForeignKey(Question, on_delete=models.CASCADE, related_name='answers')
    admin = models.ForeignKey(User, on_delete=models.SET_NULL, null=True, related_name='support_answers')
    message = models.TextField()
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ['created_at']

    def __str__(self):
        return f"Answer to Question #{self.question_id} by {self.admin}"


class SupportInfo(models.Model):
    contact_email = models.EmailField(blank=True)
    phone_number = models.CharField(max_length=11, blank=True)
    working_hours = models.CharField(max_length=255, blank=True)
