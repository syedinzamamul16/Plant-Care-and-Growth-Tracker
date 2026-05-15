package com.planttracker.models;

public class MedicinalPlant extends BasePlant {
    
    public MedicinalPlant(String name, int waterFrequency, double height, int currentDay) {
        super(name, "MEDICINAL", waterFrequency, height, currentDay);
    }
    
    public MedicinalPlant(int id, String name, int waterFrequency, double height, 
                          int lastWateredDay, int health, String createdDate) {
        super(id, name, "MEDICINAL", waterFrequency, height, lastWateredDay, health, createdDate);
    }
    
    @Override
    protected double getGrowthRate() {
        return isAlive() ? 0.3 : 0;
    }
    
    @Override
    public String getTypeIcon() {
        return "🌿";
    }
    
    @Override
    protected String getBaseCareTip() {
        return "💊 Limited water • Moderate sunlight • Harvest carefully • Medicinal properties peak in morning";
    }
    
    public void harvestLeaves() {
        if (!isAlive()) {
            System.out.println("❌ " + name + " is dead and cannot be harvested.");
            return;
        }
        if (height < 5.0) {
            System.out.println("⚠️ " + name + " is too small to harvest! Let it grow more.");
            return;
        }
        System.out.println("🌿 " + name + " leaves harvested for medicinal use.");
        height = Math.max(2.0, height - 1.0);
        health = Math.max(0, health - 5);
        if (health <= 0) {
            System.out.println("💀 " + name + " died from over-harvesting!");
        }
        updateTimestamp();
    }
}