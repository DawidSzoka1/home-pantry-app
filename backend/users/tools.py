import requests
from django.contrib.auth import get_user_model
from django.db import transaction
import jwt
from jwcrypto import jwk
import json
from rest_framework import exceptions
from users.exceptions import PasswordMismatch, UsernameTaken, EmailTaken, UserDoesNotExist, UsernameEmpty, PasswordEmpty
from .keycloak_global_objects import KEYCLOAK_ADMIN, KEYCLOAK_USER, JWKS_URL

User = get_user_model()


def validate_register_data(data):
    if data['password'] != data['password_confirm']:
        raise PasswordMismatch()
    if User.objects.filter(username=data['username']).exists():
        raise UsernameTaken()
    if User.objects.filter(email=data['email']).exists():
        raise EmailTaken()


def validate_login_data(data):
    username = data.get('username')
    password = data.get('password')
    if not username:
        raise UsernameEmpty()
    if not password:
        raise PasswordEmpty()
    if User.objects.filter(username=username).exists():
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


def get_token_from_request(request):
    token = request.headers.get('token')
    if not token:
        raise exceptions.AuthenticationFailed({'error': 'token_header_missing', 'message': 'Token header is required'})
    parts = token.split(' ')
    if parts[0].lower() != 'bearer':
        raise exceptions.AuthenticationFailed(
            {'error': 'invalid_header', 'message': 'Token header must start with "Bearer"'})
    if len(parts) != 2:
        raise exceptions.AuthenticationFailed(
            {'error': 'invalid_header', 'message': 'Token header must be "Bearer token"'})

    return parts[1]


def create_public_key(jwk_dict):
    key = jwk.JWK.from_json(json.dumps(jwk_dict))
    public_key = key.export_to_pem(private_key=False).decode('utf-8')
    return public_key


def get_user_from_request(request):
    token = get_token_from_request(request)
    jwks = requests.get(JWKS_URL).json()
    public_keys = {}
    for jwk_key in jwks['keys']:
        public_keys[jwk_key['kid']] = jwk_key
    header = jwt.get_unverified_header(token)
    jwk_dict = public_keys[header['kid']]
    public_key = create_public_key(jwk_dict)
    try:
        decoded_token = jwt.decode(token, public_key, algorithms=['RS256'], audience='account')
    except jwt.ExpiredSignatureError:
        raise exceptions.AuthenticationFailed({'error': 'token_expired', 'message': 'Token expired'})
    except jwt.InvalidTokenError:
        raise exceptions.AuthenticationFailed({'error': 'invalid_token', 'message': 'Invalid token'})
    except Exception as e:
        raise exceptions.AuthenticationFailed({'error': 'invalid_token', 'message': str(e)})
    try:
        user = User.objects.get(keycloak_id=decoded_token['sub'])
    except User.DoesNotExist:
        raise exceptions.AuthenticationFailed({'error': 'invalid_user', 'message': 'User does not exist'})
    return user


def logout_user(user):
    admin_token = KEYCLOAK_ADMIN.admin_token()
    KEYCLOAK_USER.logout(user, admin_token)
