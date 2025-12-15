from rest_framework import authentication, exceptions

from . import tools


class UserAuthentication(authentication.TokenAuthentication):
    def authenticate(self, request):
        try:
            token = tools.get_token_from_request(request)
        except exceptions.AuthenticationFailed as e:
            print(f"Authentication failed: {e.detail}")
            raise e
        if not token:
            return None
        try:
            user = tools.get_user_from_request(request, token)
        except exceptions.AuthenticationFailed as e:
            print(f"Authentication failed: {e.detail}")
            raise e
        except Exception as e:
            print(f"BŁĄD KRYTYCZNY: {e}")
            raise exceptions.AuthenticationFailed(f"Unexpected error: {e}")

        return user, token
