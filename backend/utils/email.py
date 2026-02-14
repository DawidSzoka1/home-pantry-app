import logging

from django.conf import settings
from django.core.mail import send_mail
from django.template.loader import render_to_string
from django.utils.html import strip_tags

logger = logging.getLogger(__name__)


def send_templated_email(to, subject, template_name, context=None):
    """
    Send an HTML email using a Django template.

    Args:
        to: Email address (str) or list of addresses
        subject: Email subject line
        template_name: Path to template (e.g. 'emails/password_reset.html')
        context: Dict of template context variables
    """
    if isinstance(to, str):
        to = [to]
    if context is None:
        context = {}

    html_message = render_to_string(template_name, context)
    plain_message = strip_tags(html_message)

    send_mail(
        subject=subject,
        message=plain_message,
        from_email=settings.DEFAULT_FROM_EMAIL,
        recipient_list=to,
        html_message=html_message,
    )


def send_plain_email(to, subject, message):
    """
    Send a plain text email.

    Args:
        to: Email address (str) or list of addresses
        subject: Email subject line
        message: Plain text message body
    """
    if isinstance(to, str):
        to = [to]

    send_mail(
        subject=subject,
        message=message,
        from_email=settings.DEFAULT_FROM_EMAIL,
        recipient_list=to,
    )
