package com.waterly.server.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_plants")
public class UserPlant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "plant_id", nullable = false)
    private Plant plant;

    @Column(name = "is_active")
    private Boolean isActive = false;

    @Column(name = "growth_stage")
    private Integer growthStage = 0;

    @Column(name = "current_saturation")
    private Integer currentSaturation = 50;

    @Column(name = "last_watered_at")
    private LocalDateTime lastWateredAt;

    @Column(name = "purchased_at")
    private LocalDateTime purchasedAt = LocalDateTime.now();

    @Column(name = "total_water_for_this_plant")
    private Integer totalWaterForThisPlant = 0;

    public UserPlant() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Plant getPlant() { return plant; }
    public void setPlant(Plant plant) { this.plant = plant; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public Integer getGrowthStage() { return growthStage; }
    public void setGrowthStage(Integer growthStage) { this.growthStage = growthStage; }
    public Integer getCurrentSaturation() { return currentSaturation; }
    public void setCurrentSaturation(Integer currentSaturation) { this.currentSaturation = currentSaturation; }
    public LocalDateTime getLastWateredAt() { return lastWateredAt; }
    public void setLastWateredAt(LocalDateTime lastWateredAt) { this.lastWateredAt = lastWateredAt; }
    public LocalDateTime getPurchasedAt() { return purchasedAt; }
    public void setPurchasedAt(LocalDateTime purchasedAt) { this.purchasedAt = purchasedAt; }
    public Integer getTotalWaterForThisPlant() { return totalWaterForThisPlant; }
    public void setTotalWaterForThisPlant(Integer totalWater) { this.totalWaterForThisPlant = totalWater; }
}
