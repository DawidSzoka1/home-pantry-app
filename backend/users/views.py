from rest_framework.decorators import action
from rest_framework.response import Response
from rest_framework import permissions, status, viewsets
from rest_framework.views import APIView
from rest_framework.parsers import MultiPartParser, FormParser, JSONParser

from users.models import AllTimeStats
from . import tools
from .authentication import UserAuthentication
from .serializers import UserSerializer, AllTimeStatsSerializer
from .tools import get_user_from_request, logout_user


class RegisterView(APIView):
    permission_classes = (permissions.AllowAny,)
    authentication_classes = []

    def post(self, request):
        data = request.data
        tools.validate_register_data(data)
        tools.register_user(data)
        return Response({'message': 'User created successfully'}, status=status.HTTP_201_CREATED)


class LoginViewSet(viewsets.ViewSet):
    authentication_classes = []
    permission_classes = (permissions.AllowAny,)

    @action(detail=False, methods=['POST'], url_path='login')
    def post(self, request):
        data = request.data
        tools.validate_login_data(data)
        token_data = tools.login_user(data)
        return Response({'message': 'User login successfully', **token_data}, status=status.HTTP_200_OK)

    @action(detail=False, methods=['POST'], url_path='refresh-token')
    def refresh_token(self, request):
        data = request.data
        token_data = tools.refresh_token(data)
        return Response({'message': 'Token refresh successfully', **token_data}, status=status.HTTP_200_OK)


class LogoutView(APIView):
    authentication_classes = (UserAuthentication,)

    def post(self, request):
        user = get_user_from_request(request)
        logout_user(user)
        return Response({'message': 'User logout successfully'}, status=status.HTTP_200_OK)


class ProfileView(APIView):
    authentication_classes = (UserAuthentication,)
    parser_classes = (MultiPartParser, FormParser, JSONParser)

    def get(self, request):
        user = get_user_from_request(request)
        serializer = UserSerializer(user, context={'request': request})
        return Response(serializer.data, status=status.HTTP_200_OK)

    def post(self, request):
        user = get_user_from_request(request)
        serializer = UserSerializer(user, data=request.data, partial=True, context={'request': request})
        if serializer.is_valid():
            serializer.save()
            return Response(serializer.data, status=status.HTTP_200_OK)
        return Response({
            'error_code': 'VALIDATION_ERROR',
            'message': 'Invalid data',
            'errors': serializer.errors
        }, status=status.HTTP_400_BAD_REQUEST)

    def patch(self, request):
        """Alias for POST - partial update"""
        return self.post(request)


class ChangePasswordView(APIView):
    authentication_classes = (UserAuthentication,)

    def post(self, request):
        user = get_user_from_request(request)
        data = request.data
        current_password = data.get('current_password')
        new_password = data.get('new_password')
        new_password_confirm = data.get('new_password_confirm')

        if not current_password or not new_password or not new_password_confirm:
            return Response(
                {'error_code': 'VALIDATION_ERROR', 'message': 'All fields are required'},
                status=status.HTTP_400_BAD_REQUEST,
            )
        if new_password != new_password_confirm:
            from users.exceptions import PasswordMismatch
            raise PasswordMismatch()

        tools.change_password(user, current_password, new_password)
        return Response({'message': 'Password changed successfully'}, status=status.HTTP_200_OK)


class ForgotPasswordView(APIView):
    permission_classes = (permissions.AllowAny,)
    authentication_classes = []

    def post(self, request):
        email = request.data.get('email')
        if not email:
            return Response(
                {'error_code': 'VALIDATION_ERROR', 'message': 'Email is required'},
                status=status.HTTP_400_BAD_REQUEST,
            )
        tools.request_password_reset(email)
        return Response(
            {'message': 'If an account with this email exists, a reset link has been sent'},
            status=status.HTTP_200_OK,
        )


class ResetPasswordView(APIView):
    permission_classes = (permissions.AllowAny,)
    authentication_classes = []

    def post(self, request):
        data = request.data
        token = data.get('token')
        new_password = data.get('new_password')
        new_password_confirm = data.get('new_password_confirm')

        if not token or not new_password or not new_password_confirm:
            return Response(
                {'error_code': 'VALIDATION_ERROR', 'message': 'All fields are required'},
                status=status.HTTP_400_BAD_REQUEST,
            )
        if new_password != new_password_confirm:
            from users.exceptions import PasswordMismatch
            raise PasswordMismatch()

        tools.reset_password(token, new_password)
        return Response({'message': 'Password reset successfully'}, status=status.HTTP_200_OK)


class AllTimeStatsView(APIView):
    authentication_classes = (UserAuthentication,)

    def get(self, request):
        user = get_user_from_request(request)
        stats, _ = AllTimeStats.objects.get_or_create(user=user)
        serializer = AllTimeStatsSerializer(stats)
        return Response(serializer.data, status=status.HTTP_200_OK)
