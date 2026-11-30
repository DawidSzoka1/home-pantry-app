import json
import requests

from users.exceptions import (
    InvalidCredentials, UnknownError, KeycloakUserCreationFailed,
    KeycloakLogoutFailed, RefreshTokenInvalid, KeycloakPasswordChangeFailed
)


class KeycloakSettings:
    def __init__(self,
                 server_url,
                 realm_name,
                 client_id,
                 client_secret):
        self.server_url = server_url
        self.realm_name = realm_name
        self.client_id = client_id
        self.client_secret = client_secret

    def get_user_token(self, username=None, password=None, grant_type='password', refresh_token=None):
        url = f'{self.server_url}realms/{self.realm_name}/protocol/openid-connect/token'
        payload = {
            'client_id': self.client_id,
            'grant_type': grant_type,
            'username': username,
            'password': password,
            'client_secret': self.client_secret,
        }
        if grant_type == 'refresh_token':
            payload['refresh_token'] = refresh_token
        response = requests.post(url, data=payload)
        if response.status_code != 200:
            data = response.json()
            if data.get('error') == 'invalid_grant':
                if grant_type == 'refresh_token':
                    raise RefreshTokenInvalid()
                raise InvalidCredentials()
            raise UnknownError()
        data = response.json()
        return {
            'token': data.get('access_token'),
            'expires_in': data.get('expires_in'),
            'refreshToken': data.get('refresh_token'),
            'refresh_expires_in': data.get('refresh_expires_in'),
        }


class KeycloakAdmin(KeycloakSettings):
    def __init__(self, server_url, realm_name, client_id, client_secret, admin_username, admin_password):
        super().__init__(server_url, realm_name, client_id, client_secret)
        self.client_secret = client_secret
        self.admin_username = admin_username
        self.admin_password = admin_password
        self.grant_type = 'client_credentials'

    def admin_token(self):
        return super().get_user_token(self.admin_username, self.admin_password, self.grant_type).get('token')

    def create_user(self, username, password, email):
        url = f'{self.server_url}admin/realms/{self.realm_name}/users'
        payload = {
            'username': username,
            'email': email,
            'enabled': True,
            'credentials': [
                {
                    'type': 'password',
                    'value': password,
                    'temporary': False
                }
            ]
        }
        admin_token = self.admin_token()
        response = requests.post(
            url,
            data=json.dumps(payload),
            headers={'Authorization': f'Bearer {admin_token}',
                     'Content-Type': 'application/json',
                     }
        )
        if response.status_code != 201:
            try:
                data = response.json()
                error_message = data.get('errorMessage', 'Failed to create user')
                raise KeycloakUserCreationFailed(message=error_message)
            except KeycloakUserCreationFailed:
                raise
            except Exception:
                raise KeycloakUserCreationFailed()
        user_id = response.headers['location'].split('/')[-1]
        return user_id

    def get_user_id_by_username(self, username):
        """Return the Keycloak UUID for an existing user, or None if not found."""
        url = f'{self.server_url}admin/realms/{self.realm_name}/users'
        admin_token = self.admin_token()
        response = requests.get(
            url,
            params={'username': username, 'exact': 'true'},
            headers={'Authorization': f'Bearer {admin_token}'},
        )
        if response.status_code == 200:
            users = response.json()
            if users:
                return users[0]['id']
        return None

    def change_user_password(self, keycloak_user_id, new_password):
        """Update a user's password via the Keycloak Admin API."""
        url = f'{self.server_url}admin/realms/{self.realm_name}/users/{keycloak_user_id}'
        payload = {
            'credentials': [{
                'type': 'password',
                'value': new_password,
                'temporary': False,
            }]
        }
        admin_token = self.admin_token()
        response = requests.put(
            url,
            data=json.dumps(payload),
            headers={
                'Authorization': f'Bearer {admin_token}',
                'Content-Type': 'application/json',
            }
        )
        if response.status_code != 204:
            raise KeycloakPasswordChangeFailed()


class KeycloakUser(KeycloakSettings):
    def __init__(self, server_url, realm_name, client_id, client_secret):
        super().__init__(server_url, realm_name, client_id, client_secret)

    def login(self, username, password):
        return super().get_user_token(username, password)

    def refresh_token(self, refresh_token):
        return super().get_user_token(grant_type='refresh_token', refresh_token=refresh_token)

    def logout(self, user, token):
        logout_url = f"{self.server_url}admin/realms/{self.realm_name}/users/{user.keycloak_id}/logout"
        response = requests.post(logout_url, headers={'Authorization': f'Bearer {token}'})
        if response.status_code == 204 or response.status_code == 200:
            return
        raise KeycloakLogoutFailed()
