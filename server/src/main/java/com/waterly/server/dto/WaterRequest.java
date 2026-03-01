package com.waterly.server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WaterRequest {
    @JsonProperty("user_id")
    private int userId;

    @JsonProperty("volume_ml")
    private int volumeMl;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }
}
