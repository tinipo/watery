package com.example.watery.model;

import com.google.gson.annotations.SerializedName;

public class TodayProgress {
    @SerializedName("drunk")
    private int drunk;

    @SerializedName("norm")
    private int norm;

    public int getDrunk() { return drunk; }
    public void setDrunk(int drunk) { this.drunk = drunk; }
    public int getNorm() { return norm; }
    public void setNorm(int norm) { this.norm = norm; }
}
