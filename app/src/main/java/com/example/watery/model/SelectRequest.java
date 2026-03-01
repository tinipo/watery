package com.example.watery.model;

import com.google.gson.annotations.SerializedName;

public class SelectRequest {
    @SerializedName("user_id")
    private int userId;

    @SerializedName("user_plant_id")
    private int userPlantId;

    public SelectRequest(int userId, int userPlantId) {
        this.userId = userId;
        this.userPlantId = userPlantId;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getUserPlantId() { return userPlantId; }
    public void setUserPlantId(int userPlantId) { this.userPlantId = userPlantId; }
}
