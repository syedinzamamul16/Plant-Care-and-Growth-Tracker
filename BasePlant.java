package com.planttracker.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class BasePlant implements CareTips {
    protected int id;
    protected String name;
    protected String type;
    protected int waterFrequency;
    protected double height;
    protected int lastWateredDay;
    protected int health;
    protected String createdDate;
    protected String lastUpdated;

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public BasePlant(String name, String type, int waterFrequency,
                     double height, int currentDay) {
        this.id            = -1;
        this.name          = name;
        this.type          = type;
        this.waterFrequency = waterFrequency;
        this.height        = height;
        this.lastWateredDay = currentDay;
        this.health        = 100;
        this.createdDate   = LocalDateTime.now().format(FORMATTER);
        this.lastUpdated   = this.createdDate;
    }

    public BasePlant(int id, String name, String type, int waterFrequency,
                     double height, int lastWateredDay, int health, String createdDate) {
        this.id            = id;
        this.name          = name;
        this.type          = type;
        this.waterFrequency = waterFrequency;
        this.height        = height;
        this.lastWateredDay = lastWateredDay;
        this.health        = health;
        this.createdDate   = createdDate;
        this.lastUpdated   = LocalDateTime.now().format(FORMATTER);
    }

    public void water(int currentDay) {
        if (health <= 0) {
            health = 15;
            System.out.println("🌸 " + name + " has been revived! Health: 15%");
        } else {
            int oldHealth = health;
            health = Math.min(100, health + 15);
            if (oldHealth < 30) {
                System.out.println("💚 " + name + " is recovering! Health: "
                    + oldHealth + "% → " + health + "%");
            } else {
                System.out.println("💧 " + name + " has been watered. Health: " + health + "%");
            }
        }
        this.lastWateredDay = currentDay;
        updateTimestamp();
    }

    public void checkNeglect(int currentDay) {
        if (health <= 0) return;

        int daysMissed = currentDay - lastWateredDay;
        if (daysMissed > waterFrequency) {
            int penalty = Math.min((daysMissed - waterFrequency) * 8, 40);
            health = Math.max(0, health - penalty);

            if (health <= 0) {
                System.out.println("💀 " + name + " has died from neglect!");
            } else {
                System.out.println("⚠️ " + name + " is suffering! Health: " + health + "%");
            }
        }
        updateTimestamp();
    }

    public void grow() {
        if (health <= 0) return;
        height += getGrowthRate();
        updateTimestamp();
    }

    // ── Abstract / overridable ────────────────────────────────────────────────

    protected abstract double getGrowthRate();
    public    abstract String getTypeIcon();

    @Override
    public String getCareTip() { return getBaseCareTip(); }
    protected abstract String getBaseCareTip();

    protected void updateTimestamp() {
        this.lastUpdated = LocalDateTime.now().format(FORMATTER);
    }

    public int    getId()             { return id; }
    public void   setId(int id)       { this.id = id; }
    public String getName()           { return name; }
    public String getType()           { return type; }
    public int    getWaterFrequency() { return waterFrequency; }
    public double getHeight()         { return height; }
    public int    getLastWateredDay() { return lastWateredDay; }
    public int    getHealth()         { return health; }
    public String getCreatedDate()    { return createdDate; }
    public String getLastUpdated()    { return lastUpdated; }

    public void setHeight(double height) { this.height = height; }
    public void setHealth(int health)    { this.health = Math.max(0, Math.min(100, health)); }

    public boolean isAlive() { return health > 0; }

    public String getHealthStatus() {
        if (health <= 0) return "DEAD";
        if (health <  30) return "CRITICAL";
        if (health <  70) return "WARNING";
        return "HEALTHY";
    }

    @Override
    public String toString() {
        return String.format("%s %s (%.1fcm, %d%%)", getTypeIcon(), name, height, health);
    }
}