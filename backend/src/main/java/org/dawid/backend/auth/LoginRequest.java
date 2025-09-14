package org.dawid.backend.auth;

import lombok.*;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
