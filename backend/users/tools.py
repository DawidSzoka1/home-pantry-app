import jwt
from django.contrib.auth import get_user_model
from django.db import transaction
from jwt import PyJWKClient

from users.exceptions import (
    PasswordMismatch, UsernameTaken, EmailTaken, UserDoesNotExist,
    UsernameEmpty, PasswordEmpty, TokenMissing, InvalidTokenHeader,
    TokenExpired, InvalidToken, KeycloakUnavailable, InvalidUser
)
from .keycloak_global_objects import KEYCLOAK_ADMIN, KEYCLOAK_USER, JWKS_URL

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
        raise TokenMissing()
    parts = token.split(' ')
    if parts[0].lower() != 'bearer':
        raise InvalidTokenHeader()
    if len(parts) != 2:
        raise InvalidTokenHeader()

    return parts[1]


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
        raise KeycloakUnavailable()
    except jwt.ExpiredSignatureError:
        raise TokenExpired()
    except jwt.InvalidTokenError as e:
        raise InvalidToken(message=f"Invalid token: {str(e)}")
    except Exception:
        raise InvalidToken()
    try:
        user = User.objects.get(keycloak_id=decoded_token['sub'])
    except User.DoesNotExist:
        raise InvalidUser()
    return user


def logout_user(user):
    """
    Logs out the user from Keycloak, invalidating their active sessions.
    """
    admin_token = KEYCLOAK_ADMIN.admin_token()
    KEYCLOAK_USER.logout(user, admin_token)
