import logging

import jwt
from django.conf import settings
from django.contrib.auth import get_user_model
from django.db import transaction
from jwt import PyJWKClient

from users.exceptions import (
    PasswordMismatch, UsernameTaken, EmailTaken, UserDoesNotExist,
    UsernameEmpty, PasswordEmpty, TokenMissing, InvalidTokenHeader,
    TokenExpired, InvalidToken, KeycloakUnavailable, InvalidUser,
    InvalidCurrentPassword, InvalidResetToken, ResetTokenExpired, EmailSendFailed
)
from utils.email import send_templated_email
from .keycloak_global_objects import KEYCLOAK_ADMIN, KEYCLOAK_USER, JWKS_URL

logger = logging.getLogger(__name__)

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


def change_password(user, current_password, new_password):
    """
    Change an authenticated user's password.
    Verifies the current password via Keycloak login, then updates to the new one.
    """
    from users.exceptions import InvalidCredentials
    try:
        KEYCLOAK_USER.login(user.username, current_password)
    except InvalidCredentials:
        raise InvalidCurrentPassword()
    KEYCLOAK_ADMIN.change_user_password(user.keycloak_id, new_password)


def request_password_reset(email):
    """
    Generate a password reset token and send a reset email.
    Always returns successfully to prevent email enumeration.
    """
    from users.models import PasswordResetToken

    try:
        user = User.objects.get(email=email)
    except User.DoesNotExist:
        return

    PasswordResetToken.objects.filter(user=user, used=False).update(used=True)

    reset_token = PasswordResetToken.objects.create(user=user)

    frontend_url = getattr(settings, 'FRONTEND_URL', 'homepantry://')
    reset_url = f"{frontend_url}reset-password?token={reset_token.token}"

    try:
        send_templated_email(
            to=user.email,
            subject='Home Pantry - Password Reset',
            template_name='emails/password_reset.html',
            context={
                'username': user.username,
                'token': str(reset_token.token),
                'reset_url': reset_url,
                'expiry_minutes': settings.PASSWORD_RESET_TOKEN_EXPIRY,
            },
        )
    except Exception:
        logger.exception("Failed to send password reset email to %s", email)
        raise EmailSendFailed()


def reset_password(token_str, new_password):
    """
    Reset a user's password using a valid reset token.
    """
    from users.models import PasswordResetToken

    try:
        reset_token = PasswordResetToken.objects.select_related('user').get(token=token_str)
    except PasswordResetToken.DoesNotExist:
        raise InvalidResetToken()

    if reset_token.used:
        raise InvalidResetToken()

    from django.utils import timezone
    if timezone.now() >= reset_token.expires_at:
        raise ResetTokenExpired()

    KEYCLOAK_ADMIN.change_user_password(reset_token.user.keycloak_id, new_password)

    reset_token.used = True
    reset_token.save(update_fields=['used'])
