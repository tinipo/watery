package com.waterly.server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WaterResponse {
    private boolean success;

    @JsonProperty("new_saturation")
    private int newSaturation;

    @JsonProperty("new_stage")
    private int newStage;

    @JsonProperty("coins_earned")
    private int coinsEarned;

    @JsonProperty("today_total")
    private int todayTotal;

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
