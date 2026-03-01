package com.example.watery.model;

import com.google.gson.annotations.SerializedName;

public class CurrentPlant {
    @SerializedName("id")
    private int id;

    @SerializedName("plant_id")
    private int plantId;

    @SerializedName("name")
    private String name;

    @SerializedName("stage")
    private int stage;

    @SerializedName("saturation")
    private int saturation;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("last_watered_at")
    private String lastWateredAt;

    @SerializedName("total_water")
    private int totalWater;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPlantId() { return plantId; }
    public void setPlantId(int plantId) { this.plantId = plantId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getStage() { return stage; }
    public void setStage(int stage) { this.stage = stage; }
    public int getSaturation() { return saturation; }
    public void setSaturation(int saturation) { this.saturation = saturation; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getLastWateredAt() { return lastWateredAt; }
    public void setLastWateredAt(String lastWateredAt) { this.lastWateredAt = lastWateredAt; }
    public int getTotalWater() { return totalWater; }
    public void setTotalWater(int totalWater) { this.totalWater = totalWater; }
}
