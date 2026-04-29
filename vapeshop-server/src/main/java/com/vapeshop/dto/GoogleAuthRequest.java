package com.vapeshop.dto;

import jakarta.validation.constraints.NotBlank;

public class GoogleAuthRequest {
    @NotBlank(message = "Google ID token is required")
    private String idToken;

    private String name; // name 可选

    public String getIdToken() { return idToken; }
    public void setIdToken(String idToken) { this.idToken = idToken; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
