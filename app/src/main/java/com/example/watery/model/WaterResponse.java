package com.example.watery.model;

import com.google.gson.annotations.SerializedName;

public class WaterResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("new_saturation")
    private int newSaturation;

    @SerializedName("new_stage")
    private int newStage;

    @SerializedName("coins_earned")
    private int coinsEarned;

    @SerializedName("today_total")
    private int todayTotal;

    @SerializedName("message")
    private String message;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public int getNewSaturation() { return newSaturation; }
    public void setNewSaturation(int newSaturation) { this.newSaturation = newSaturation; }
    public int getNewStage() { return newStage; }
    public void setNewStage(int newStage) { this.newStage = newStage; }
    public int getCoinsEarned() { return coinsEarned; }
    public void setCoinsEarned(int coinsEarned) { this.coinsEarned = coinsEarned; }
    public int getTodayTotal() { return todayTotal; }
    public void setTodayTotal(int todayTotal) { this.todayTotal = todayTotal; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
