package com.waterly.server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BuyRequest {
    @JsonProperty("user_id")
    private int userId;

    @JsonProperty("plant_id")
    private int plantId;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getPlantId() { return plantId; }
    public void setPlantId(int plantId) { this.plantId = plantId; }
}
