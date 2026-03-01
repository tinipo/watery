package com.example.watery.model;

import com.google.gson.annotations.SerializedName;

public class WaterRequest {
    @SerializedName("user_id")
    private int userId;

    @SerializedName("volume_ml")
    private int volumeMl;

    public WaterRequest(int userId, int volumeMl) {
        this.userId = userId;
        this.volumeMl = volumeMl;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }
}
