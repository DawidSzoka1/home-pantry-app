from django.test import TestCase, override_settings
from rest_framework.test import APITestCase, APIClient
from rest_framework import status
from unittest.mock import patch, MagicMock
from django.contrib.auth import get_user_model

from .exceptions import (
    UsernameTaken, EmailTaken, PasswordMismatch, UsernameEmpty,
    PasswordEmpty, UserDoesNotExist, InvalidCredentials, TokenMissing,
    InvalidTokenHeader, TokenExpired, InvalidToken, KeycloakUnavailable,
    InvalidUser, KeycloakUserCreationFailed, KeycloakLogoutFailed,
    RefreshTokenInvalid, UnknownError
)

User = get_user_model()


class ExceptionFormatTestCase(TestCase):
    """Test that all exceptions return correct error_code and message format."""

    def test_username_taken_format(self):
        exc = UsernameTaken()
        self.assertEqual(exc.detail['error_code'], 'USERNAME_TAKEN')
        self.assertEqual(exc.detail['message'], 'Username is already taken')
        self.assertEqual(exc.status_code, status.HTTP_409_CONFLICT)

    def test_email_taken_format(self):
        exc = EmailTaken()
        self.assertEqual(exc.detail['error_code'], 'EMAIL_TAKEN')
        self.assertEqual(exc.detail['message'], 'Email is already taken')
        self.assertEqual(exc.status_code, status.HTTP_409_CONFLICT)

    def test_password_mismatch_format(self):
        exc = PasswordMismatch()
        self.assertEqual(exc.detail['error_code'], 'PASSWORD_MISMATCH')
        self.assertEqual(exc.detail['message'], 'Passwords do not match')
        self.assertEqual(exc.status_code, status.HTTP_400_BAD_REQUEST)

    def test_username_empty_format(self):
        exc = UsernameEmpty()
        self.assertEqual(exc.detail['error_code'], 'USERNAME_EMPTY')
        self.assertEqual(exc.detail['message'], 'Username is required')
        self.assertEqual(exc.status_code, status.HTTP_400_BAD_REQUEST)

    def test_password_empty_format(self):
        exc = PasswordEmpty()
        self.assertEqual(exc.detail['error_code'], 'PASSWORD_EMPTY')
        self.assertEqual(exc.detail['message'], 'Password is required')
        self.assertEqual(exc.status_code, status.HTTP_400_BAD_REQUEST)

    def test_user_does_not_exist_format(self):
        exc = UserDoesNotExist()
        self.assertEqual(exc.detail['error_code'], 'USER_NOT_FOUND')
        self.assertEqual(exc.detail['message'], 'User does not exist')
        self.assertEqual(exc.status_code, status.HTTP_404_NOT_FOUND)

    def test_invalid_credentials_format(self):
        exc = InvalidCredentials()
        self.assertEqual(exc.detail['error_code'], 'INVALID_CREDENTIALS')
        self.assertEqual(exc.detail['message'], 'Invalid username or password')
        self.assertEqual(exc.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_token_missing_format(self):
        exc = TokenMissing()
        self.assertEqual(exc.detail['error_code'], 'TOKEN_MISSING')
        self.assertEqual(exc.detail['message'], 'Authorization token is required')
        self.assertEqual(exc.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_invalid_token_header_format(self):
        exc = InvalidTokenHeader()
        self.assertEqual(exc.detail['error_code'], 'INVALID_TOKEN_HEADER')
        self.assertEqual(exc.detail['message'], "Token header must be 'Bearer <token>'")
        self.assertEqual(exc.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_token_expired_format(self):
        exc = TokenExpired()
        self.assertEqual(exc.detail['error_code'], 'TOKEN_EXPIRED')
        self.assertEqual(exc.detail['message'], 'Token has expired')
        self.assertEqual(exc.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_invalid_token_format(self):
        exc = InvalidToken()
        self.assertEqual(exc.detail['error_code'], 'INVALID_TOKEN')
        self.assertEqual(exc.detail['message'], 'Token is invalid')
        self.assertEqual(exc.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_invalid_token_custom_message(self):
        exc = InvalidToken(message='Custom error message')
        self.assertEqual(exc.detail['error_code'], 'INVALID_TOKEN')
        self.assertEqual(exc.detail['message'], 'Custom error message')

    def test_keycloak_unavailable_format(self):
        exc = KeycloakUnavailable()
        self.assertEqual(exc.detail['error_code'], 'KEYCLOAK_UNAVAILABLE')
        self.assertEqual(exc.detail['message'], 'Authentication service is unavailable')
        self.assertEqual(exc.status_code, status.HTTP_503_SERVICE_UNAVAILABLE)

    def test_invalid_user_format(self):
        exc = InvalidUser()
        self.assertEqual(exc.detail['error_code'], 'INVALID_USER')
        self.assertEqual(exc.detail['message'], 'User associated with token does not exist')
        self.assertEqual(exc.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_keycloak_user_creation_failed_format(self):
        exc = KeycloakUserCreationFailed()
        self.assertEqual(exc.detail['error_code'], 'KEYCLOAK_USER_CREATION_FAILED')
        self.assertEqual(exc.detail['message'], 'Failed to create user in authentication service')
        self.assertEqual(exc.status_code, status.HTTP_500_INTERNAL_SERVER_ERROR)

    def test_keycloak_logout_failed_format(self):
        exc = KeycloakLogoutFailed()
        self.assertEqual(exc.detail['error_code'], 'KEYCLOAK_LOGOUT_FAILED')
        self.assertEqual(exc.detail['message'], 'Failed to logout user')
        self.assertEqual(exc.status_code, status.HTTP_500_INTERNAL_SERVER_ERROR)

    def test_refresh_token_invalid_format(self):
        exc = RefreshTokenInvalid()
        self.assertEqual(exc.detail['error_code'], 'REFRESH_TOKEN_INVALID')
        self.assertEqual(exc.detail['message'], 'Refresh token is invalid or expired')
        self.assertEqual(exc.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_unknown_error_format(self):
        exc = UnknownError()
        self.assertEqual(exc.detail['error_code'], 'UNKNOWN_ERROR')
        self.assertEqual(exc.detail['message'], 'An unexpected error occurred')
        self.assertEqual(exc.status_code, status.HTTP_500_INTERNAL_SERVER_ERROR)


class ValidationToolsTestCase(TestCase):
    """Test validation functions in tools.py."""

    def setUp(self):
        self.user = User.objects.create(
            username='existinguser',
            email='existing@example.com',
            keycloak_id='test-keycloak-id'
        )

    def test_validate_register_password_mismatch(self):
        from .tools import validate_register_data
        data = {
            'username': 'newuser',
            'email': 'new@example.com',
            'password': 'password123',
            'password_confirm': 'different_password'
        }
        with self.assertRaises(PasswordMismatch):
            validate_register_data(data)

    def test_validate_register_username_taken(self):
        from .tools import validate_register_data
        data = {
            'username': 'existinguser',
            'email': 'new@example.com',
            'password': 'password123',
            'password_confirm': 'password123'
        }
        with self.assertRaises(UsernameTaken):
            validate_register_data(data)

    def test_validate_register_email_taken(self):
        from .tools import validate_register_data
        data = {
            'username': 'newuser',
            'email': 'existing@example.com',
            'password': 'password123',
            'password_confirm': 'password123'
        }
        with self.assertRaises(EmailTaken):
            validate_register_data(data)

    def test_validate_login_empty_username(self):
        from .tools import validate_login_data
        data = {'username': '', 'password': 'password123'}
        with self.assertRaises(UsernameEmpty):
            validate_login_data(data)

    def test_validate_login_empty_password(self):
        from .tools import validate_login_data
        data = {'username': 'existinguser', 'password': ''}
        with self.assertRaises(PasswordEmpty):
            validate_login_data(data)

    def test_validate_login_user_not_found(self):
        from .tools import validate_login_data
        data = {'username': 'nonexistent', 'password': 'password123'}
        with self.assertRaises(UserDoesNotExist):
            validate_login_data(data)

    def test_validate_login_success(self):
        from .tools import validate_login_data
        data = {'username': 'existinguser', 'password': 'password123'}
        # Should not raise any exception
        validate_login_data(data)


class TokenExtractionTestCase(TestCase):
    """Test token extraction from request headers."""

    def test_missing_token_header(self):
        from .tools import get_token_from_request
        request = MagicMock()
        request.headers = {}
        with self.assertRaises(TokenMissing):
            get_token_from_request(request)

    def test_invalid_token_header_no_bearer(self):
        from .tools import get_token_from_request
        request = MagicMock()
        request.headers = {'token': 'InvalidToken123'}
        with self.assertRaises(InvalidTokenHeader):
            get_token_from_request(request)

    def test_invalid_token_header_wrong_parts(self):
        from .tools import get_token_from_request
        request = MagicMock()
        request.headers = {'token': 'Bearer token extra_part'}
        with self.assertRaises(InvalidTokenHeader):
            get_token_from_request(request)

    def test_valid_token_extraction(self):
        from .tools import get_token_from_request
        request = MagicMock()
        request.headers = {'token': 'Bearer valid_token_here'}
        token = get_token_from_request(request)
        self.assertEqual(token, 'valid_token_here')


class RegisterViewTestCase(APITestCase):
    """Test register endpoint error responses."""

    def setUp(self):
        self.client = APIClient()
        self.url = '/auth/register/'
        self.user = User.objects.create(
            username='existinguser',
            email='existing@example.com',
            keycloak_id='test-keycloak-id'
        )

    def test_register_password_mismatch(self):
        data = {
            'username': 'newuser',
            'email': 'new@example.com',
            'password': 'password123',
            'password_confirm': 'different'
        }
        response = self.client.post(self.url, data, format='json')
        self.assertEqual(response.status_code, status.HTTP_400_BAD_REQUEST)
        self.assertEqual(response.data['error_code'], 'PASSWORD_MISMATCH')
        self.assertIn('message', response.data)

    def test_register_username_taken(self):
        data = {
            'username': 'existinguser',
            'email': 'new@example.com',
            'password': 'password123',
            'password_confirm': 'password123'
        }
        response = self.client.post(self.url, data, format='json')
        self.assertEqual(response.status_code, status.HTTP_409_CONFLICT)
        self.assertEqual(response.data['error_code'], 'USERNAME_TAKEN')
        self.assertIn('message', response.data)

    def test_register_email_taken(self):
        data = {
            'username': 'newuser',
            'email': 'existing@example.com',
            'password': 'password123',
            'password_confirm': 'password123'
        }
        response = self.client.post(self.url, data, format='json')
        self.assertEqual(response.status_code, status.HTTP_409_CONFLICT)
        self.assertEqual(response.data['error_code'], 'EMAIL_TAKEN')
        self.assertIn('message', response.data)


class LoginViewTestCase(APITestCase):
    """Test login endpoint error responses."""

    def setUp(self):
        self.client = APIClient()
        self.url = '/auth/login/'
        self.user = User.objects.create(
            username='testuser',
            email='test@example.com',
            keycloak_id='test-keycloak-id'
        )

    def test_login_empty_username(self):
        data = {'username': '', 'password': 'password123'}
        response = self.client.post(self.url, data, format='json')
        self.assertEqual(response.status_code, status.HTTP_400_BAD_REQUEST)
        self.assertEqual(response.data['error_code'], 'USERNAME_EMPTY')
        self.assertIn('message', response.data)

    def test_login_empty_password(self):
        data = {'username': 'testuser', 'password': ''}
        response = self.client.post(self.url, data, format='json')
        self.assertEqual(response.status_code, status.HTTP_400_BAD_REQUEST)
        self.assertEqual(response.data['error_code'], 'PASSWORD_EMPTY')
        self.assertIn('message', response.data)

    def test_login_user_not_found(self):
        data = {'username': 'nonexistent', 'password': 'password123'}
        response = self.client.post(self.url, data, format='json')
        self.assertEqual(response.status_code, status.HTTP_404_NOT_FOUND)
        self.assertEqual(response.data['error_code'], 'USER_NOT_FOUND')
        self.assertIn('message', response.data)

    @patch('users.tools.KEYCLOAK_USER')
    def test_login_invalid_credentials(self, mock_keycloak):
        mock_keycloak.login.side_effect = InvalidCredentials()
        data = {'username': 'testuser', 'password': 'wrongpassword'}
        response = self.client.post(self.url, data, format='json')
        self.assertEqual(response.status_code, status.HTTP_401_UNAUTHORIZED)
        self.assertEqual(response.data['error_code'], 'INVALID_CREDENTIALS')
        self.assertIn('message', response.data)


class KeycloakErrorTestCase(TestCase):
    """Test Keycloak error handling."""

    @patch('users.keycloak.requests.post')
    def test_invalid_credentials_on_login(self, mock_post):
        from .keycloak import KeycloakSettings
        mock_response = MagicMock()
        mock_response.status_code = 401
        mock_response.json.return_value = {'error': 'invalid_grant'}
        mock_post.return_value = mock_response

        keycloak = KeycloakSettings(
            server_url='http://localhost:8080/',
            realm_name='test',
            client_id='test',
            client_secret='secret'
        )

        with self.assertRaises(InvalidCredentials):
            keycloak.get_user_token('user', 'wrong_password')

    @patch('users.keycloak.requests.post')
    def test_refresh_token_invalid(self, mock_post):
        from .keycloak import KeycloakSettings
        mock_response = MagicMock()
        mock_response.status_code = 401
        mock_response.json.return_value = {'error': 'invalid_grant'}
        mock_post.return_value = mock_response

        keycloak = KeycloakSettings(
            server_url='http://localhost:8080/',
            realm_name='test',
            client_id='test',
            client_secret='secret'
        )

        with self.assertRaises(RefreshTokenInvalid):
            keycloak.get_user_token(grant_type='refresh_token', refresh_token='invalid')

    @patch('users.keycloak.requests.post')
    def test_unknown_keycloak_error(self, mock_post):
        from .keycloak import KeycloakSettings
        mock_response = MagicMock()
        mock_response.status_code = 500
        mock_response.json.return_value = {'error': 'server_error'}
        mock_post.return_value = mock_response

        keycloak = KeycloakSettings(
            server_url='http://localhost:8080/',
            realm_name='test',
            client_id='test',
            client_secret='secret'
        )

        with self.assertRaises(UnknownError):
            keycloak.get_user_token('user', 'password')
