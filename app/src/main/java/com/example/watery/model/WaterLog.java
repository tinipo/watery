package com.example.watery.model;

import com.google.gson.annotations.SerializedName;

public class WaterLog {
    @SerializedName("id")
    private int id;

    @SerializedName("volume")
    private int volume;

    @SerializedName("recorded_at")
    private String recordedAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVolume() { return volume; }
    public void setVolume(int volume) { this.volume = volume; }
    public String getRecordedAt() { return recordedAt; }
    public void setRecordedAt(String recordedAt) { this.recordedAt = recordedAt; }
}
