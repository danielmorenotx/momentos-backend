package com.moments.momentos_backend.dto;

import lombok.Data;

/**
 * PURPOSE: Data Transfer Object for registration requests.
 * When a user registers, the frontend sends JSON like:
 * {
 *   "email": "user@example.com",
 *   "password": "mypassword123",
 *   "name": "John Doe"
 * }
 * This class captures that data.
 */
@Data
public class RegisterRequest {

    private String email;
    private String password;
    private String name;

}
