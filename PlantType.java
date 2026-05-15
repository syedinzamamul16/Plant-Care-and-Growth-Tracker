package com.planttracker.models;

public enum PlantType {
    INDOOR("Indoor Plant", "🏠"),
    OUTDOOR("Outdoor Plant", "🌳"),
    MEDICINAL("Medicinal Plant", "🌿");
    
    private final String displayName;
    private final String icon;
    
    PlantType(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }
    
    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
}