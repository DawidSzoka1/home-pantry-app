from django.contrib.auth import get_user_model
from django.db import transaction

from users.exceptions import PasswordMismatch, UsernameTaken, EmailTaken, UserDoesNotExist
from .keycloak_global_objects import KEYCLOAK_ADMIN, KEYCLOAK_USER

User = get_user_model()

def validate_register_data(data):
    if data['password'] != data['password_confirm']:
        raise PasswordMismatch()
    if User.objects.filter(username=data['username']).exists():
        raise UsernameTaken()
    if User.objects.filter(email=data['email']).exists():
        raise EmailTaken()


def validate_login_data(data):
    if User.objects.filter(username=data['username']).exists():
        return
    raise UserDoesNotExist()


def register_keycloak_user(data):
    new_user = KEYCLOAK_ADMIN.create_user(data.get('username'), data.get('password'), data.get('email'))
    return new_user


@transaction.atomic
def register_user(data):
    keycloak_user = register_keycloak_user(data)
    user = User.objects.create(
        username=data['username'],
        email=data['email'],
        keycloak_id=keycloak_user
    )
    return user


def login_user(data):
    keycloak_user = KEYCLOAK_USER
    return keycloak_user.login(data['username'], data['password'])


def refresh_token(data):
    keycloak_user = KEYCLOAK_USER
    return keycloak_user.refresh_token(data['refresh_token'])
