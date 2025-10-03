import requests
import json


class KeycloakAdmin:
    def __init__(self,
                 server_url,
                 realm_name,
                 client_id,
                 client_secret,
                 admin_username,
                 admin_password,
                 ):
        self.server_url = server_url
        self.realm_name = realm_name
        self.client_id = client_id
        self.client_secret = client_secret
        self.admin_username = admin_username
        self.admin_password = admin_password

    def admin_token(self):
        url = f'{self.server_url}realms/{self.realm_name}/protocol/openid-connect/token'
        payload = {
            'client_id': self.client_id,
            'client_secret': self.client_secret,
            'grant_type': 'client_credentials',
            'username': self.admin_username,
            'password': self.admin_password,
        }
        response = requests.post(url, data=payload)
        return response.json().get('access_token')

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
            raise Exception('Failed to create user')
        user_id = response.headers['location'].split('/')[-1]
        return user_id
