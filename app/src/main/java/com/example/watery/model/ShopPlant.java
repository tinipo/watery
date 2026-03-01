package com.example.watery.model;

import com.google.gson.annotations.SerializedName;

public class ShopPlant {
    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("price")
    private int price;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("owned")
    private boolean owned;

    @SerializedName("user_plant_id")
    private int userPlantId;

    @SerializedName("is_active")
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
