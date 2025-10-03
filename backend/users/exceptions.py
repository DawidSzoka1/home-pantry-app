from rest_framework.exceptions import APIException
from rest_framework import status


class UsernameTaken(APIException):
    status_code = status.HTTP_409_CONFLICT
    default_detail = {'error': 'username_taken', 'message': 'Username is already taken'}


class EmailTaken(APIException):
    status_code = status.HTTP_409_CONFLICT
    default_detail = {'error': 'email_taken', 'message': 'Email is already taken'}


class PasswordMismatch(APIException):
    status_code = status.HTTP_400_BAD_REQUEST
    default_detail = {'error': 'password_mismatch', 'message': 'Passwords do not match'}


class UserDoesNotExist(APIException):
    status_code = status.HTTP_404_NOT_FOUND
    default_detail = {'error': 'user_does_not_exist', 'message': 'User does not exist'}
