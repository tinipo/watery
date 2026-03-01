package com.waterly.server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SelectRequest {
    @JsonProperty("user_id")
    private int userId;

    @JsonProperty("user_plant_id")
    private int userPlantId;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getUserPlantId() { return userPlantId; }
    public void setUserPlantId(int userPlantId) { this.userPlantId = userPlantId; }
}
