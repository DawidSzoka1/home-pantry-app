package org.dawid.backend.keycloak;

import org.dawid.backend.auth.RegistrationRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KeycloakService {
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${keycloak.authorization.url}")
    private String keycloakAuthorizationUrl;

    @Value("${keycloak.authorization.url}")
    private String keycloakUrlRefreshToken;

    @Value("${keycloak.grandtype}")
    private String grantType;

    @Value("${keycloak.realm.client.name}")
    private String clientId;

    @Value("${keycloak.url.create.user}")
    private String createUserUrl;

    @Value("${keycloak.admin.username}")
    private String adminUsername;

    @Value("${keycloak.admin.password}")
    private String adminPassword;

    private final HttpHeaders headers = new HttpHeaders();
    public KeycloakService(){
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
    }

    public ResponseEntity<String> login(String username, String password) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();

        formData.add("grant_type", grantType);
        formData.add("client_id", clientId);
        formData.add("username", username);
        formData.add("password", password);

        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(formData, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(keycloakAuthorizationUrl, request, String.class);

        return response;
    }

    public ResponseEntity<String> refreshToken(String refreshToken) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();

        formData.add("grant_type", "refresh_token");
        formData.add("client_id", clientId);
        formData.add("refresh_token", refreshToken);

        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(formData, headers);

        return restTemplate.postForEntity(keycloakAuthorizationUrl, request, String.class);
    }

    public ResponseEntity<String> createUser(RegistrationRequest data) {
        String adminToken = this.getAdminAccessToken();
        System.out.println("adminToken: " + adminToken);
        Map<String, Object> formData = registerData(data);

        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(adminToken);


        HttpEntity<Map<String, Object>> request = new HttpEntity<>(formData, headers);

        try{
            ResponseEntity<String> response = restTemplate.postForEntity(createUserUrl, request, String.class);
            if (response.getStatusCode().is2xxSuccessful()){
                System.out.println("createUser: " + response.getBody());

                return new ResponseEntity<>(response.getBody(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(response.getBody(), HttpStatus.BAD_REQUEST);
            }
        }catch(Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private static Map<String, Object> registerData(RegistrationRequest data) {
        Map<String, Object> formData = new HashMap<>();
        formData.put("username", data.getUsername());
        formData.put("email", data.getEmail());
        formData.put("firstname", data.getFirstname());
        formData.put("lastname", data.getLastname());
        formData.put("enabled", true);
        List<Map<String, Object>> credentials = new ArrayList<>();
        Map<String, Object> credentialsData = new HashMap<>();
        credentialsData.put("type", "password");
        credentialsData.put("value", data.getPassword());
        credentialsData.put("temporary", false);
        credentials.add(credentialsData);
        formData.put("credentials", credentials);
        return formData;
    }


    private String getAdminAccessToken() {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();

        formData.add("grant_type", grantType);
        formData.add("client_id", "admin-cli");
        formData.add("username", adminUsername);
        formData.add("password", adminPassword);


        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(formData, headers);

        ResponseEntity<String> response = restTemplate
                .postForEntity("http://localhost:8090/realms/master/protocol/openid-connect/token",
                        request,
                        String.class);
        JSONObject obj = new JSONObject(response.getBody());
        return obj.getString("access_token");
    }
}
