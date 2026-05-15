package com.planttracker.controllers;

import com.planttracker.models.*;
import com.planttracker.database.PlantRepository;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.util.Duration;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class PlantController {
    private List<BasePlant> plants;
    private int currentDay;
    private Timeline autoAdvanceTimer;
    private ScheduledExecutorService growthScheduler;
    private List<PlantChangeListener> listeners;

    public interface PlantChangeListener {
        void onPlantsChanged();
        void onDayAdvanced(int newDay);
        void onPlantStatusChanged(BasePlant plant);
    }

    public PlantController() {
        this.plants    = new ArrayList<>();
        this.listeners = new ArrayList<>();
        loadData();
        startAutoGrowth();
    }

    private void loadData() {
        try {
            plants     = PlantRepository.loadAllPlants();
            currentDay = PlantRepository.loadCurrentDay();
            System.out.println("Loaded " + plants.size() + " plants, Day: " + currentDay);
        } catch (Exception e) {
            System.err.println("Error loading data: " + e.getMessage());
            plants     = new ArrayList<>();
            currentDay = 0;
        }
    }

    private void saveData() {
        try {
            PlantRepository.syncPlants(plants);
            PlantRepository.saveCurrentDay(currentDay);
        } catch (Exception e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    private void startAutoGrowth() {
        growthScheduler = Executors.newSingleThreadScheduledExecutor();
        growthScheduler.scheduleAtFixedRate(() -> Platform.runLater(() -> {
            boolean changed = false;
            for (BasePlant plant : plants) {
                if (plant.isAlive()) {
                    plant.grow();
                    changed = true;
                }
            }
            if (changed) {
                saveData();
                notifyPlantsChanged();
            }
        }), 5, 5, TimeUnit.MINUTES);
    }

    public void addPlant(BasePlant plant) {
        plants.add(plant);
        saveData();
        notifyPlantsChanged();
    }

    public void removePlant(BasePlant plant) {
        try {
            if (plant.getId() > 0) {
                PlantRepository.deletePlant(plant.getId());
            }
            plants.remove(plant);
            saveData();          
            notifyPlantsChanged();
        } catch (Exception e) {
            System.err.println("Error removing plant: " + e.getMessage());
        }
    }

    public void waterPlant(BasePlant plant) {
        if (plant != null) {
            plant.water(currentDay);
            saveData();
            notifyPlantStatusChanged(plant);
            notifyPlantsChanged();
        }
    }

    public void advanceDay() {
        currentDay++;

        StringBuilder report = new StringBuilder();
        report.append("Day ").append(currentDay).append(" Update\n\n");

        boolean anyChanges = false;
        for (BasePlant plant : plants) {
            int oldHealth = plant.getHealth();
            plant.checkNeglect(currentDay);
            if (oldHealth > 0 && !plant.isAlive()) {
                report.append(plant.getName()).append(" has died!\n");
                anyChanges = true;
            } else if (plant.getHealth() < oldHealth) {
                report.append(plant.getName()).append(" health: ")
                      .append(oldHealth).append("% -> ").append(plant.getHealth()).append("%\n");
                anyChanges = true;
            }
        }

        if (!anyChanges) {
            report.append("All plants are happy and healthy!\n");
        }

        saveData();
        notifyDayAdvanced(currentDay);
        notifyPlantsChanged();
        showDayAdvanceNotification(report.toString());
    }

    public void growAllPlants() {
        StringBuilder report = new StringBuilder();
        report.append("Growth Report\n\n");

        for (BasePlant plant : plants) {
            if (plant.isAlive()) {
                double oldHeight = plant.getHeight();
                plant.grow();
                report.append(String.format("%s: %.1fcm -> %.1fcm\n",
                    plant.getName(), oldHeight, plant.getHeight()));
            }
        }

        saveData();
        notifyPlantsChanged();
        showGrowthNotification(report.toString());
    }

    public void startAutoDayAdvance(int seconds) {
        if (autoAdvanceTimer != null) autoAdvanceTimer.stop();
        autoAdvanceTimer = new Timeline(
            new KeyFrame(Duration.seconds(seconds),
                e -> Platform.runLater(this::advanceDay)));
        autoAdvanceTimer.setCycleCount(Timeline.INDEFINITE);
        autoAdvanceTimer.play();
    }

    public void stopAutoDayAdvance() {
        if (autoAdvanceTimer != null) autoAdvanceTimer.stop();
    }

    public void shutdown() {
        stopAutoDayAdvance();
        if (growthScheduler != null) growthScheduler.shutdown();
        saveData();   // final sync on exit — persists empty list if all deleted
    }

    

    public List<BasePlant> getPlants()  { return Collections.unmodifiableList(plants); }
    public int getCurrentDay()          { return currentDay; }

    public void addListener(PlantChangeListener l)    { listeners.add(l); }
    public void removeListener(PlantChangeListener l) { listeners.remove(l); }

    

    private void notifyPlantsChanged() {
        listeners.forEach(l -> Platform.runLater(l::onPlantsChanged));
    }

    private void notifyDayAdvanced(int day) {
        listeners.forEach(l -> Platform.runLater(() -> l.onDayAdvanced(day)));
    }

    private void notifyPlantStatusChanged(BasePlant plant) {
        listeners.forEach(l -> Platform.runLater(() -> l.onPlantStatusChanged(plant)));
    }

    private void showDayAdvanceNotification(String message) {
        Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("Day Advanced");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void showGrowthNotification(String message) {
        Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("Growth Cycle");
            alert.setHeaderText("Plants Have Grown!");
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}