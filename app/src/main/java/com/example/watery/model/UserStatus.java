package com.example.watery.model;

import com.google.gson.annotations.SerializedName;

public class UserStatus {
    @SerializedName("current_plant")
    private CurrentPlant currentPlant;

    @SerializedName("coin_balance")
    private int coinBalance;

    @SerializedName("today_progress")
    private TodayProgress todayProgress;

    public CurrentPlant getCurrentPlant() { return currentPlant; }
    public void setCurrentPlant(CurrentPlant currentPlant) { this.currentPlant = currentPlant; }
    public int getCoinBalance() { return coinBalance; }
    public void setCoinBalance(int coinBalance) { this.coinBalance = coinBalance; }
    public TodayProgress getTodayProgress() { return todayProgress; }
    public void setTodayProgress(TodayProgress todayProgress) { this.todayProgress = todayProgress; }
}
