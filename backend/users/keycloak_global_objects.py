from users.keycloak import KeycloakUser, KeycloakAdmin
from django.conf import settings

keycloak_settings = settings.KEYCLOAK
KEYCLOAK_USER = KeycloakUser(
    server_url=keycloak_settings.get('SERVER_URL'),
    realm_name=keycloak_settings.get('REALM_NAME'),
    client_id=keycloak_settings.get('CLIENT_ID'),
    client_secret=keycloak_settings.get('CLIENT_SECRET_KEY')
)

KEYCLOAK_ADMIN  = KeycloakAdmin(
    server_url=keycloak_settings.get('SERVER_URL'),
    admin_username=keycloak_settings.get('ADMIN_USERNAME'),
    admin_password=keycloak_settings.get('ADMIN_PASSWORD'),
    realm_name=keycloak_settings.get('REALM_NAME'),
    client_id=keycloak_settings.get('CLIENT_ID'),
    client_secret=keycloak_settings.get('CLIENT_SECRET_KEY'),
)

JWKS_URL = f"{keycloak_settings.get('SERVER_URL')}realms/{keycloak_settings.get('REALM_NAME')}/protocol/openid-connect/certs"
