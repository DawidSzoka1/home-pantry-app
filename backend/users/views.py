from rest_framework.decorators import action
from rest_framework.response import Response
from rest_framework import permissions, status, viewsets
from rest_framework.views import APIView

from . import tools


# Create your views here.


class RegisterView(APIView):
    permission_classes = (permissions.AllowAny,)

    def post(self, request):
        data = request.data
        tools.validate_register_data(data)
        try:
            user = tools.register_user(data)
            return Response({'message': 'User created successfully', 'id': user.id}, status=status.HTTP_201_CREATED)
        except Exception as e:
            return Response({'error': str(e)}, status=status.HTTP_400_BAD_REQUEST)


class LoginViewSet(viewsets.ViewSet):
    permission_classes = (permissions.AllowAny,)

    @action(detail=False, methods=['POST'], url_path='login')
    def post(self, request):
        data = request.data
        tools.validate_login_data(data)
        try:
            token_data = tools.login_user(data)
            return Response({'message': 'User login successfully', **token_data}, status=status.HTTP_200_OK)
        except Exception as e:
            return Response({'error': str(e)}, status=status.HTTP_400_BAD_REQUEST)

    @action(detail=False, methods=['POST'], url_path='refresh-token')
    def refresh_token(self, request):
        data = request.data
        try:
            token_data = tools.refresh_token(data)
            return Response({'message': 'Token refresh successfully', **token_data}, status=status.HTTP_200_OK)
        except Exception as e:
            return Response({'error': str(e)}, status=status.HTTP_400_BAD_REQUEST)
