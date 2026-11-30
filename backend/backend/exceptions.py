from rest_framework.exceptions import APIException
from rest_framework import status


class APIError(APIException):
    """
    Base exception class for all API errors.
    Returns structured response with error_code and message.
    """
    status_code = status.HTTP_400_BAD_REQUEST
    error_code = "UNKNOWN_ERROR"
    default_message = "An unknown error occurred"

    def __init__(self, message=None, error_code=None):
        if error_code:
            self.error_code = error_code
        if message:
            self.default_message = message
        self.detail = {
            "error_code": self.error_code,
            "message": self.default_message
        }
        super().__init__(detail=self.detail)


def custom_exception_handler(exc, context):
    """
    Custom exception handler that ensures all errors follow the format:
    {
        "error_code": "UPPER_SNAKE_CASE",
        "message": "English description"
    }
    """
    from rest_framework.views import exception_handler

    response = exception_handler(exc, context)

    if response is not None:
        if isinstance(response.data, dict):
            if 'error_code' in response.data and 'message' in response.data:
                return response

            if 'error' in response.data and 'message' in response.data:
                response.data = {
                    "error_code": str(response.data['error']).upper().replace(' ', '_').replace('-', '_'),
                    "message": response.data['message']
                }
                return response

        if isinstance(response.data, dict):
            if 'detail' in response.data:
                detail = response.data['detail']
                if isinstance(detail, dict) and 'error_code' in detail:
                    response.data = detail
                    return response
                response.data = {
                    "error_code": "VALIDATION_ERROR",
                    "message": str(detail)
                }
            else:
                errors = []
                for field, messages in response.data.items():
                    if isinstance(messages, list):
                        for msg in messages:
                            errors.append(f"{field}: {msg}")
                    else:
                        errors.append(f"{field}: {messages}")
                response.data = {
                    "error_code": "VALIDATION_ERROR",
                    "message": "; ".join(errors) if errors else "Validation failed"
                }
        elif isinstance(response.data, list):
            response.data = {
                "error_code": "VALIDATION_ERROR",
                "message": "; ".join(str(e) for e in response.data)
            }

    return response
