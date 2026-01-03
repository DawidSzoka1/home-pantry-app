from rest_framework import authentication

from . import tools
from .exceptions import UnknownError


class UserAuthentication(authentication.TokenAuthentication):
    def authenticate(self, request):
        token = tools.get_token_from_request(request)
        if not token:
            return None
        try:
            user = tools.get_user_from_request(request, token)
        except Exception as e:
            # Re-raise if it's already our custom exception
            if hasattr(e, 'error_code'):
                raise e
            raise UnknownError(message=str(e))

        return user, token
