package com.example.watery.model;

import com.google.gson.annotations.SerializedName;

public class BuyRequest {
    @SerializedName("user_id")
    private int userId;

    @SerializedName("plant_id")
    private int plantId;

    public BuyRequest(int userId, int plantId) {
        this.userId = userId;
        this.plantId = plantId;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getPlantId() { return plantId; }
    public void setPlantId(int plantId) { this.plantId = plantId; }
}
