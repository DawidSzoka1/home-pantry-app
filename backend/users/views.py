from rest_framework.decorators import action
from rest_framework.response import Response
from rest_framework import permissions, status, viewsets
from rest_framework.views import APIView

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

    def get(self, request):
        user = get_user_from_request(request)
        serializer = UserSerializer(user, many=False)
        return Response(serializer.data, status=status.HTTP_200_OK)

    def post(self, request):
        # TODO update user data
        user = get_user_from_request(request)
        serializer = UserSerializer(user, many=False)


class AllTimeStatsView(APIView):
    authentication_classes = (UserAuthentication,)

    def get(self, request):
        user = get_user_from_request(request)
        stats = AllTimeStats.objects.filter(user=user).first()
        if not stats:
            stats = AllTimeStats.objects.create(user=user)
        serializer = AllTimeStatsSerializer(stats, many=False)
        return Response(serializer, status=status.HTTP_200_OK)