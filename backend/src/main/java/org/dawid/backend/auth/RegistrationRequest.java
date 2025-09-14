package org.dawid.backend.auth;

import lombok.Data;

@Data
public class RegistrationRequest {
    private String username;
    private String email;
    private String firstname;
    private String lastname;
    private String password;
    private String confirmPassword;

    private String tab_id;
}
