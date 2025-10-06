from rest_framework import authentication, exceptions

from . import tools


class UserAuthentication(authentication.TokenAuthentication):
    def authenticate(self, request):
        user = tools.get_user_from_request(request)

        return user or None
