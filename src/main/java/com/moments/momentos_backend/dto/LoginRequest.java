package com.moments.momentos_backend.dto;

import lombok.Data;

/**
 * ORDER: 3b
 * PURPOSE: Data Transfer Object for login requests.
 * When a user logs in, the frontend sends:
 * {
 *   "email": "user@example.com",
 *   "password": "mypassword123"
 * }
 */
@Data
public class LoginRequest {

    private String email;
    private String password;
}
