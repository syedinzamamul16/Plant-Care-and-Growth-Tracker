package com.planttracker;

import com.planttracker.models.BasePlant;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PlantListCell extends ListCell<BasePlant> {

    private final HBox  root;
    private final Label iconLabel;
    private final Label nameLabel;
    private final Label infoLabel;
    private final ProgressBar healthBar;
    private final Label healthLabel;

    public PlantListCell() {
        root = new HBox(12);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(8, 10, 8, 10));

        iconLabel = new Label();
        iconLabel.setFont(Font.font("Segoe UI Emoji", 28));
        iconLabel.setMinWidth(40);

        VBox textBox = new VBox(4);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        nameLabel = new Label();
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        nameLabel.setTextFill(Color.web("#e8f5e9"));

        infoLabel = new Label();
        infoLabel.setFont(Font.font("Segoe UI", 12));
        infoLabel.setTextFill(Color.web("#aaa"));

        HBox healthRow = new HBox(8);
        healthRow.setAlignment(Pos.CENTER_LEFT);

        healthBar = new ProgressBar(0);
        healthBar.setPrefWidth(120);
        healthBar.setPrefHeight(8);

        healthLabel = new Label();
        healthLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));

        healthRow.getChildren().addAll(healthBar, healthLabel);
        textBox.getChildren().addAll(nameLabel, infoLabel, healthRow);
        root.getChildren().addAll(iconLabel, textBox);
    }

    @Override
    protected void updateItem(BasePlant plant, boolean empty) {
        super.updateItem(plant, empty);

        if (empty || plant == null) {
            setGraphic(null);
            setStyle("-fx-background-color: transparent;");
            return;
        }

        iconLabel.setText(plant.getTypeIcon());
        nameLabel.setText(plant.getName());
        infoLabel.setText(String.format(
            "%.1f cm  •  water every %d day(s)  •  last: day %d",
            plant.getHeight(), plant.getWaterFrequency(), plant.getLastWateredDay()));

        double pct = plant.getHealth() / 100.0;
        healthBar.setProgress(pct);

        String color;
        if (!plant.isAlive()) {
            color = "#666666";
        } else if (pct > 0.7) {
            color = "#4caf50";
        } else if (pct > 0.3) {
            color = "#ff9800";
        } else {
            color = "#f44336";
        }

        healthBar.setStyle("-fx-accent: " + color + ";");
        healthLabel.setText(plant.getHealth() + "% " + plant.getHealthStatus());
        healthLabel.setTextFill(Color.web(color));

        boolean isSelected = isSelected();
        String bg = isSelected
            ? "rgba(76,175,80,0.35)"
            : (getIndex() % 2 == 0 ? "rgba(255,255,255,0.04)" : "rgba(255,255,255,0.08)");
        root.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 8;");

        setGraphic(root);
        setStyle("-fx-background-color: transparent; -fx-padding: 2 0 2 0;");
    }
}