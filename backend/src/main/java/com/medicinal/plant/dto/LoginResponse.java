package com.medicinal.plant.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private Long id;
    private String username;
    private String nickname;
    private String role;
    private String token;

    public LoginResponse() {}

    public LoginResponse(Long id, String username, String nickname, String role, String token) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.role = role;
        this.token = token;
    }
}
