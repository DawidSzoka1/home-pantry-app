from rest_framework import authentication, exceptions

from . import tools


class UserAuthentication(authentication.TokenAuthentication):
    def authenticate(self, request):
        token = tools.get_token_from_request(request)
        if not token:
            return None

        user = tools.get_user_from_request(request)
        if not user:
            return None

        return user, token
