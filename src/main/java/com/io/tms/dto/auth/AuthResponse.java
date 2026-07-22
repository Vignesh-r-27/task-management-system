package com.io.tms.dto.auth;

import lombok.Data;

@Data
public class AuthResponse {

    private Long id;
    private String name;
    private String email;
    private String message;
    private String token;
}