package org.dawid.backend.auth;


import org.dawid.backend.keycloak.KeycloakService;
import org.dawid.backend.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

@RestController
//@RequestMapping("auth")
public class AuthController {
    private final KeycloakService keycloakService;
    private final UserService userService;

    @Autowired
    public AuthController(KeycloakService keycloakService, UserService userService) {
        this.keycloakService = keycloakService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest loginRequest) {
        return keycloakService.login(loginRequest.getUsername(), loginRequest.getPassword());
    }

    @PostMapping("/token-refresh/")
    public ResponseEntity<String> refreshToken(@RequestBody String refreshToken) {
        return keycloakService.refreshToken(refreshToken);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        return null;
    }

    @GetMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegistrationRequest registrationRequest) {
        System.out.println("REGISTER");
        if(!registrationRequest.getPassword().equals(registrationRequest.getConfirmPassword())) {
            return new ResponseEntity<>("Passwords do not match", HttpStatus.BAD_REQUEST);
        }
        ResponseEntity<String> response = keycloakService.createUser(registrationRequest);
        if (response.getStatusCode().is2xxSuccessful()){
            return new ResponseEntity<>("User created successfully",  HttpStatus.OK);
        }
        return new ResponseEntity<>("User not created", HttpStatus.BAD_REQUEST);
    }
}
