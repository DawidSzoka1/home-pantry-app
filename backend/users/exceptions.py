from rest_framework.exceptions import APIException
from rest_framework import status


class UsernameTaken(APIException):
    status_code = status.HTTP_409_CONFLICT
    default_detail = {'error': 'username_taken', 'message': 'Username is already taken', 'type': 'login'}


class EmailTaken(APIException):
    status_code = status.HTTP_409_CONFLICT
    default_detail = {'error': 'email_taken', 'message': 'Email is already taken'}


class PasswordMismatch(APIException):
    status_code = status.HTTP_400_BAD_REQUEST
    default_detail = {'error': 'password_mismatch', 'message': 'Passwords do not match', 'type': 'password'}


class UserDoesNotExist(APIException):
    status_code = status.HTTP_404_NOT_FOUND
    default_detail = {'error': 'user_does_not_exist', 'message': 'User does not exist', 'type': 'login'}


class PasswordDoesntMatch(APIException):
    status_code = status.HTTP_400_BAD_REQUEST
    default_detail = {'error': 'password_does_not_match', 'message': 'Passwords do not match', 'type': 'password'}


class UsernameEmpty(APIException):
    status_code = status.HTTP_400_BAD_REQUEST
    default_detail = {'error': 'username_empty', 'message': 'Username is empty', 'type': 'login'}


class PasswordEmpty(APIException):
    status_code = status.HTTP_400_BAD_REQUEST
    default_detail = {'error': 'password_empty', 'message': 'Password is empty', 'type': 'password'}


class UnknownError(APIException):
    status_code = status.HTTP_400_BAD_REQUEST
    default_detail = {'error': 'unknown_error', 'message': 'Unknown error', 'type': 'unknown'}