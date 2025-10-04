from rest_framework import authentication, exceptions

from users.tools import get_token_from_request


class UserAuthentication(authentication.TokenAuthentication):
    def authenticate(self, request):
        token = get_token_from_request(request)
        print(token)
        return None
