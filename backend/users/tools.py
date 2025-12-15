import requests
from django.contrib.auth import get_user_model
from django.db import transaction
import jwt
from jwcrypto import jwk
import json
from rest_framework import exceptions
from users.exceptions import PasswordMismatch, UsernameTaken, EmailTaken, UserDoesNotExist, UsernameEmpty, PasswordEmpty
from .keycloak_global_objects import KEYCLOAK_ADMIN, KEYCLOAK_USER, JWKS_URL
from jwt import PyJWKClient

User = get_user_model()
jwks_client = PyJWKClient(JWKS_URL)


def validate_register_data(data):
    """
    Validates input data for new user registration.
    Checks if passwords match and if the username or email is already taken.
    """
    if data['password'] != data['password_confirm']:
        raise PasswordMismatch()
    if User.objects.filter(username=data['username']).exists():
        raise UsernameTaken()
    if User.objects.filter(email=data['email']).exists():
        raise EmailTaken()


def validate_login_data(data):
    """
    Validates input data for login.
    Ensures fields are not empty and checks if the username exists in the local DB.
    """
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
    """
    Creates a new user identity in the external Keycloak system using the Admin API.
    """
    new_user = KEYCLOAK_ADMIN.create_user(data.get('username'), data.get('password'), data.get('email'))
    return new_user


@transaction.atomic
def register_user(data):
    """
    Orchestrates the full registration process.
    First creates a user in Keycloak, then creates a local Django user linked by Keycloak ID.
    """
    keycloak_user = register_keycloak_user(data)
    user = User.objects.create(
        username=data['username'],
        email=data['email'],
        keycloak_id=keycloak_user
    )
    return user


def login_user(data):
    """
    Authenticates the user against Keycloak credentials and retrieves access/refresh tokens.
    """
    keycloak_user = KEYCLOAK_USER
    return keycloak_user.login(data['username'], data['password'])


def refresh_token(data):
    """
    Obtains a new access token using a valid refresh token via Keycloak.
    """
    keycloak_user = KEYCLOAK_USER
    return keycloak_user.refresh_token(data['refresh_token'])


def get_token_from_request(request):
    """
    Extracts and validates the Bearer token from the request headers.
    Raises exceptions if the header is missing or malformed.
    """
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
    """
    Converts a raw JWK (JSON Web Key) dictionary into a PEM format public key string.
    (Note: This might be redundant when using PyJWKClient).
    """
    key = jwk.JWK.from_json(json.dumps(jwk_dict))
    public_key = key.export_to_pem(private_key=False).decode('utf-8')
    return public_key


def get_user_from_request(request, token=None):
    """
    Authenticates the request by validating the JWT token against Keycloak's public keys
    (using cached JWKS) and retrieving the corresponding local Django user.
    """
    if not token:
        token = get_token_from_request(request)
    try:
        signing_key = jwks_client.get_signing_key_from_jwt(token)
        decoded_token = jwt.decode(
            token,
            signing_key.key,
            algorithms=['RS256'],
            audience='account',
        )
    except jwt.PyJWKClientError:
        raise exceptions.AuthenticationFailed({'error': 'keys_error', 'message': 'Public key not found or Keycloak unavailable'})
    except jwt.ExpiredSignatureError:
        raise exceptions.AuthenticationFailed({'error': 'token_expired', 'message': 'Token expired'})
    except jwt.InvalidTokenError as e:
        raise exceptions.AuthenticationFailed({'error': 'invalid_token', 'message': f'Invalid token: {str(e)}'})
    except Exception as e:
        raise exceptions.AuthenticationFailed({'error': 'unknown_error', 'message': str(e)})
    try:
        user = User.objects.get(keycloak_id=decoded_token['sub'])
    except User.DoesNotExist:
        raise exceptions.AuthenticationFailed({'error': 'invalid_user', 'message': 'User does not exist'})
    return user


def logout_user(user):
    """
    Logs out the user from Keycloak, invalidating their active sessions.
    """
    admin_token = KEYCLOAK_ADMIN.admin_token()
    KEYCLOAK_USER.logout(user, admin_token)
