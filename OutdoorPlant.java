package com.planttracker.models;

public class OutdoorPlant extends BasePlant {
    
    public OutdoorPlant(String name, int waterFrequency, double height, int currentDay) {
        super(name, "OUTDOOR", waterFrequency, height, currentDay);
    }
    
    public OutdoorPlant(int id, String name, int waterFrequency, double height, 
                        int lastWateredDay, int health, String createdDate) {
        super(id, name, "OUTDOOR", waterFrequency, height, lastWateredDay, health, createdDate);
    }
    
    @Override
    protected double getGrowthRate() {
        return isAlive() ? 0.8 : 0;
    }
    
    @Override
    public String getTypeIcon() {
        return "🌳";
    }
    
    @Override
    protected String getBaseCareTip() {
        return "☀️ Full sunlight • Regular watering • Protect from frost • Well-draining soil";
    }
    
    public void fertilize() {
        if (!isAlive()) {
            System.out.println("❌ " + name + " is dead and cannot be fertilized.");
            return;
        }
        health = Math.min(100, health + 10);
        height += 0.3;
        System.out.println("🌱 " + name + " fertilized! Growth boosted! Health: " + health + "%");
        updateTimestamp();
    }
}