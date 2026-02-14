from backend.exceptions import APIError
from rest_framework import status


# ============================================
# Registration Errors
# ============================================

class UsernameTaken(APIError):
    status_code = status.HTTP_409_CONFLICT
    error_code = "USERNAME_TAKEN"
    default_message = "Username is already taken"


class EmailTaken(APIError):
    status_code = status.HTTP_409_CONFLICT
    error_code = "EMAIL_TAKEN"
    default_message = "Email is already taken"


class PasswordMismatch(APIError):
    status_code = status.HTTP_400_BAD_REQUEST
    error_code = "PASSWORD_MISMATCH"
    default_message = "Passwords do not match"


# ============================================
# Login / Validation Errors
# ============================================

class UsernameEmpty(APIError):
    status_code = status.HTTP_400_BAD_REQUEST
    error_code = "USERNAME_EMPTY"
    default_message = "Username is required"


class PasswordEmpty(APIError):
    status_code = status.HTTP_400_BAD_REQUEST
    error_code = "PASSWORD_EMPTY"
    default_message = "Password is required"


class UserDoesNotExist(APIError):
    status_code = status.HTTP_404_NOT_FOUND
    error_code = "USER_NOT_FOUND"
    default_message = "User does not exist"


class InvalidCredentials(APIError):
    status_code = status.HTTP_401_UNAUTHORIZED
    error_code = "INVALID_CREDENTIALS"
    default_message = "Invalid username or password"


# ============================================
# Authentication Errors
# ============================================

class TokenMissing(APIError):
    status_code = status.HTTP_401_UNAUTHORIZED
    error_code = "TOKEN_MISSING"
    default_message = "Authorization token is required"


class InvalidTokenHeader(APIError):
    status_code = status.HTTP_401_UNAUTHORIZED
    error_code = "INVALID_TOKEN_HEADER"
    default_message = "Token header must be 'Bearer <token>'"


class TokenExpired(APIError):
    status_code = status.HTTP_401_UNAUTHORIZED
    error_code = "TOKEN_EXPIRED"
    default_message = "Token has expired"


class InvalidToken(APIError):
    status_code = status.HTTP_401_UNAUTHORIZED
    error_code = "INVALID_TOKEN"
    default_message = "Token is invalid"


class KeycloakUnavailable(APIError):
    status_code = status.HTTP_503_SERVICE_UNAVAILABLE
    error_code = "KEYCLOAK_UNAVAILABLE"
    default_message = "Authentication service is unavailable"


class InvalidUser(APIError):
    status_code = status.HTTP_401_UNAUTHORIZED
    error_code = "INVALID_USER"
    default_message = "User associated with token does not exist"


# ============================================
# Keycloak Errors
# ============================================

class KeycloakUserCreationFailed(APIError):
    status_code = status.HTTP_500_INTERNAL_SERVER_ERROR
    error_code = "KEYCLOAK_USER_CREATION_FAILED"
    default_message = "Failed to create user in authentication service"


class KeycloakLogoutFailed(APIError):
    status_code = status.HTTP_500_INTERNAL_SERVER_ERROR
    error_code = "KEYCLOAK_LOGOUT_FAILED"
    default_message = "Failed to logout user"


class KeycloakPasswordChangeFailed(APIError):
    status_code = status.HTTP_500_INTERNAL_SERVER_ERROR
    error_code = "KEYCLOAK_PASSWORD_CHANGE_FAILED"
    default_message = "Failed to change password in authentication service"


class RefreshTokenInvalid(APIError):
    status_code = status.HTTP_401_UNAUTHORIZED
    error_code = "REFRESH_TOKEN_INVALID"
    default_message = "Refresh token is invalid or expired"


# ============================================
# Generic Errors
# ============================================

class UnknownError(APIError):
    status_code = status.HTTP_500_INTERNAL_SERVER_ERROR
    error_code = "UNKNOWN_ERROR"
    default_message = "An unexpected error occurred"


# ============================================
# Password Reset Errors
# ============================================

class InvalidCurrentPassword(APIError):
    status_code = status.HTTP_400_BAD_REQUEST
    error_code = "INVALID_CURRENT_PASSWORD"
    default_message = "Current password is incorrect"


class InvalidResetToken(APIError):
    status_code = status.HTTP_400_BAD_REQUEST
    error_code = "INVALID_RESET_TOKEN"
    default_message = "Password reset token is invalid"


class ResetTokenExpired(APIError):
    status_code = status.HTTP_400_BAD_REQUEST
    error_code = "RESET_TOKEN_EXPIRED"
    default_message = "Password reset token has expired"


class EmailNotFound(APIError):
    status_code = status.HTTP_404_NOT_FOUND
    error_code = "EMAIL_NOT_FOUND"
    default_message = "No account found with this email address"


class EmailSendFailed(APIError):
    status_code = status.HTTP_500_INTERNAL_SERVER_ERROR
    error_code = "EMAIL_SEND_FAILED"
    default_message = "Failed to send email"
