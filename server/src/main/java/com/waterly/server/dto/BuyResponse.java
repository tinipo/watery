package com.waterly.server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BuyResponse {
    private boolean success;

    @JsonProperty("new_balance")
    private int newBalance;

    private String message;

    public BuyResponse() {}

    public BuyResponse(boolean success, int newBalance, String message) {
        this.success = success;
        this.newBalance = newBalance;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public int getNewBalance() { return newBalance; }
    public void setNewBalance(int newBalance) { this.newBalance = newBalance; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
