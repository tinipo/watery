package com.waterly.server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserStatusResponse {
    @JsonProperty("current_plant")
    private PlantInfo currentPlant;

    @JsonProperty("coin_balance")
    private int coinBalance;

    @JsonProperty("today_progress")
    private TodayProgress todayProgress;

    public PlantInfo getCurrentPlant() { return currentPlant; }
    public void setCurrentPlant(PlantInfo currentPlant) { this.currentPlant = currentPlant; }
    public int getCoinBalance() { return coinBalance; }
    public void setCoinBalance(int coinBalance) { this.coinBalance = coinBalance; }
    public TodayProgress getTodayProgress() { return todayProgress; }
    public void setTodayProgress(TodayProgress todayProgress) { this.todayProgress = todayProgress; }

    public static class PlantInfo {
        private int id;

        @JsonProperty("plant_id")
        private int plantId;

        private String name;
        private int stage;
        private int saturation;

        @JsonProperty("image_url")
        private String imageUrl;

        @JsonProperty("last_watered_at")
        private String lastWateredAt;

        @JsonProperty("total_water")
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

    public static class TodayProgress {
        private int drunk;
        private int norm;

        public TodayProgress() {}
        public TodayProgress(int drunk, int norm) {
            this.drunk = drunk;
            this.norm = norm;
        }

        public int getDrunk() { return drunk; }
        public void setDrunk(int drunk) { this.drunk = drunk; }
        public int getNorm() { return norm; }
        public void setNorm(int norm) { this.norm = norm; }
    }
}
