from django.contrib.auth import get_user_model
from django.db import transaction
from django.conf import settings
from .keycloak_admin import KeycloakAdmin

from users.exceptions import PasswordMismatch, UsernameTaken, EmailTaken

User = get_user_model()

def validate_register_data(data):
    if data['password'] != data['password_confirm']:
        raise PasswordMismatch()
    if User.objects.filter(username=data['username']).exists():
        raise UsernameTaken()
    if User.objects.filter(email=data['email']).exists():
        raise EmailTaken()


def register_keycloak_user(data):
    keycloak_settings = settings.KEYCLOAK
    print(keycloak_settings)
    keycloak_admin = KeycloakAdmin(
        server_url=keycloak_settings.get('SERVER_URL'),
        admin_username=keycloak_settings.get('ADMIN_USERNAME'),
        admin_password=keycloak_settings.get('ADMIN_PASSWORD'),
        realm_name=keycloak_settings.get('REALM_NAME'),
        client_id=keycloak_settings.get('CLIENT_ID'),
        client_secret=keycloak_settings.get('CLIENT_SECRET_KEY'),
        )
    print(keycloak_admin.admin_token())
    new_user = keycloak_admin.create_user(data.get('username'), data.get('password'), data.get('email'))
    return new_user


@transaction.atomic
def register_user(data):
    keycloak_user = register_keycloak_user(data)
    user = User.objects.create(
        username=data['username'],
        email=data['email'],
        password=data['password'],
        keycloak_id=keycloak_user
    )
    return user