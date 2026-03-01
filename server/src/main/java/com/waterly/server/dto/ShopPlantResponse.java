package com.waterly.server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ShopPlantResponse {
    private int id;
    private String name;
    private String description;
    private int price;

    @JsonProperty("image_url")
    private String imageUrl;

    private boolean owned;

    @JsonProperty("user_plant_id")
    private int userPlantId;

    @JsonProperty("is_active")
    private boolean isActive;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isOwned() { return owned; }
    public void setOwned(boolean owned) { this.owned = owned; }
    public int getUserPlantId() { return userPlantId; }
    public void setUserPlantId(int userPlantId) { this.userPlantId = userPlantId; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}
