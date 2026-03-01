package com.example.watery.model;

import com.google.gson.annotations.SerializedName;

public class BuyResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("new_balance")
    private int newBalance;

    @SerializedName("message")
    private String message;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public int getNewBalance() { return newBalance; }
    public void setNewBalance(int newBalance) { this.newBalance = newBalance; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
