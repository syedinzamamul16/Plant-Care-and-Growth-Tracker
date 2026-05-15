package com.planttracker.models;

public class IndoorPlant extends BasePlant {
    
    public IndoorPlant(String name, int waterFrequency, double height, int currentDay) {
        super(name, "INDOOR", waterFrequency, height, currentDay);
    }
    
    public IndoorPlant(int id, String name, int waterFrequency, double height, 
                       int lastWateredDay, int health, String createdDate) {
        super(id, name, "INDOOR", waterFrequency, height, lastWateredDay, health, createdDate);
    }
    
    @Override
    protected double getGrowthRate() {
        return isAlive() ? 0.4 : 0;
    }
    
    @Override
    public String getTypeIcon() {
        return "🏠";
    }
    
    @Override
    protected String getBaseCareTip() {
        return "🌤️ Indirect sunlight • Water weekly • Keep away from drafts • Ideal temp: 18-24°C";
    }
    
    public void prune() {
        if (!isAlive()) {
            System.out.println("❌ " + name + " is dead and cannot be pruned.");
            return;
        }
        height = Math.max(0.5, height - 0.5);
        health = Math.min(100, health + 8);
        System.out.println("✂️ " + name + " pruned! Height: " + String.format("%.1f", height) + 
                          "cm, Health: " + health + "%");
        updateTimestamp();
    }
}