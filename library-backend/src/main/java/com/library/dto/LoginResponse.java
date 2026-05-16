package com.library.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String userId;
    private String name;
    private String role;
}
