package com.waterly.server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoginResponse {
    private boolean success;
    private String token;

    @JsonProperty("user_id")
    private int userId;

    private String message;

    public LoginResponse() {}

    public LoginResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public LoginResponse(boolean success, int userId, String token) {
        this.success = success;
        this.userId = userId;
        this.token = token;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
