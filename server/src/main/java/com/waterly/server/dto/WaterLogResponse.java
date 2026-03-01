package com.waterly.server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WaterLogResponse {
    private int id;
    private int volume;

    @JsonProperty("recorded_at")
    private String recordedAt;

    public WaterLogResponse() {}

    public WaterLogResponse(int id, int volume, String recordedAt) {
        this.id = id;
        this.volume = volume;
        this.recordedAt = recordedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVolume() { return volume; }
    public void setVolume(int volume) { this.volume = volume; }
    public String getRecordedAt() { return recordedAt; }
    public void setRecordedAt(String recordedAt) { this.recordedAt = recordedAt; }
}
