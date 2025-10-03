from django.shortcuts import render
from rest_framework.response import Response
from rest_framework import permissions, status
from rest_framework.views import APIView

from users.tools import validate_register_data, register_user


# Create your views here.


class RegisterView(APIView):
    permission_classes = (permissions.AllowAny,)
    def post(self, request):
        data = request.data
        validate_register_data(data)
        try:
            user = register_user(data)
            return Response({'message': 'User created successfully', 'id': user.id}, status=status.HTTP_201_CREATED)
        except Exception as e:
            return Response({'error': str(e)}, status=status.HTTP_400_BAD_REQUEST)