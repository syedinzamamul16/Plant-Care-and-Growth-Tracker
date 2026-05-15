package com.planttracker;

import com.planttracker.models.*;
import com.planttracker.controllers.PlantController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.effect.DropShadow;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.collections.FXCollections;

import java.util.*;

public class PlantTrackerApp extends Application implements PlantController.PlantChangeListener {

    private PlantController controller;
    private ListView<BasePlant> plantListView;
    private VBox detailPanel;
    private Label dayLabel;
    private Label statsLabel;
    private Button autoAdvanceBtn;
    private boolean autoAdvancing = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        controller = new PlantController();
        controller.addListener(this);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0a2e1a, #1a4a2a);");

        root.setTop(createHeader());
        root.setCenter(createMainContent());
        root.setBottom(createFooter());

        Scene scene = new Scene(root, 1300, 800);

        try {
            scene.getStylesheets().add(
    getClass().getResource("/com/planttracker/styles/modern.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("CSS not found, using default styling");
        }

        primaryStage.setTitle("🌿 Plant Care & Growth Tracker");
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> {
            controller.shutdown();
            Platform.exit();
        });
        primaryStage.show();

        refreshUI();
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20, 20, 15, 20));
        header.setStyle("-fx-background-color: linear-gradient(to right, #0d3b1f, #1a6b3a);");

        Label titleLabel = new Label("🌿 Plant Care & Growth Tracker 🌿");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.web("#e8f5e9"));
        titleLabel.setEffect(new DropShadow(5, Color.rgb(0, 0, 0, 0.3)));

        HBox infoBox = new HBox(20);
        infoBox.setAlignment(Pos.CENTER);

        dayLabel = new Label("📅 Day 0");
        dayLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        dayLabel.setTextFill(Color.web("#fff9c4"));
        dayLabel.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-padding: 5 15 5 15; -fx-background-radius: 20;");

        statsLabel = new Label("🌱 Plants: 0");
        statsLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        statsLabel.setTextFill(Color.web("#fff9c4"));
        statsLabel.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-padding: 5 15 5 15; -fx-background-radius: 20;");

        autoAdvanceBtn = createModernButton("▶ Auto Advance (30s)", "#ff9800");
        autoAdvanceBtn.setOnAction(e -> toggleAutoAdvance());

        infoBox.getChildren().addAll(dayLabel, statsLabel, autoAdvanceBtn);
        header.getChildren().addAll(titleLabel, infoBox);

        return header;
    }

    private SplitPane createMainContent() {
        SplitPane splitPane = new SplitPane();
        splitPane.setDividerPositions(0.35);
        splitPane.setStyle("-fx-background-color: transparent;");

        splitPane.getItems().addAll(createLeftPanel(), createRightPanel());
        return splitPane;
    }

    private VBox createLeftPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 15;");

        Label plantListTitle = new Label("🌱 My Garden");
        plantListTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        plantListTitle.setTextFill(Color.web("#e8f5e9"));

        plantListView = new ListView<>();
        plantListView.setStyle(
            "-fx-background-color: #2d2d2d; -fx-control-inner-background: #2d2d2d; " +
            "-fx-background-radius: 10; -fx-border-color: #4caf50; -fx-border-radius: 10;");
        plantListView.setCellFactory(lv -> new PlantListCell());
        plantListView.setPrefHeight(500);

        plantListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) showPlantDetails(newVal);
        });

        panel.getChildren().addAll(plantListTitle, plantListView, createActionButtons());
        return panel;
    }

    private HBox createActionButtons() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10, 0, 0, 0));

        Button addBtn    = createModernButton("➕ Add Plant",  "#4caf50");
        Button waterBtn  = createModernButton("💧 Water",      "#2196f3");
        Button growBtn   = createModernButton("🌱 Grow All",   "#ff9800");
        Button deleteBtn = createModernButton("🗑️ Delete",    "#f44336");

        addBtn.setOnAction(e -> showAddPlantDialog());
        waterBtn.setOnAction(e -> waterSelectedPlant());
        growBtn.setOnAction(e -> controller.growAllPlants());
        deleteBtn.setOnAction(e -> deleteSelectedPlant());

        box.getChildren().addAll(addBtn, waterBtn, growBtn, deleteBtn);
        return box;
    }

    private VBox createRightPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 15;");

        Label detailsTitle = new Label("📋 Plant Details");
        detailsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        detailsTitle.setTextFill(Color.web("#e8f5e9"));

        detailPanel = new VBox(15);
        detailPanel.setStyle("-fx-background-color: #2d2d2d; -fx-background-radius: 15; -fx-padding: 20;");

        ScrollPane scrollPane = new ScrollPane(detailPanel);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Label emptyLabel = new Label("Select a plant to view details");
        emptyLabel.setFont(Font.font("Segoe UI", 16));
        emptyLabel.setTextFill(Color.web("#aaa"));
        detailPanel.getChildren().add(emptyLabel);

        panel.getChildren().addAll(detailsTitle, scrollPane);
        return panel;
    }

    private HBox createFooter() {
        HBox footer = new HBox(15);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(15));
        footer.setStyle("-fx-background-color: rgba(0,0,0,0.3);");

        Button advanceBtn = createModernButton("⏩ Advance Day",   "#9c27b0");
        Button statsBtn   = createModernButton("📊 Garden Stats",  "#795548");
        Button refreshBtn = createModernButton("🔄 Refresh",       "#607d8b");
        Button exitBtn    = createModernButton("❌ Exit",           "#f44336");

        advanceBtn.setOnAction(e -> controller.advanceDay());
        statsBtn.setOnAction(e -> showGardenStats());
        refreshBtn.setOnAction(e -> refreshUI());
        exitBtn.setOnAction(e -> { controller.shutdown(); Platform.exit(); });

        footer.getChildren().addAll(advanceBtn, statsBtn, refreshBtn, exitBtn);
        return footer;
    }

    private Button createModernButton(String text, String color) {
        Button btn = new Button(text);
        String base = String.format(
            "-fx-background-color: %s; -fx-text-fill: white; -fx-font-weight: bold; " +
            "-fx-padding: 10 20 10 20; -fx-background-radius: 25; -fx-cursor: hand; " +
            "-fx-font-size: 14px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);",
            color);
        String hover = String.format(
            "-fx-background-color: derive(%s, -15%%); -fx-text-fill: white; " +
            "-fx-font-weight: bold; -fx-padding: 10 20 10 20; -fx-background-radius: 25; " +
            "-fx-cursor: hand; -fx-font-size: 14px;", color);
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
        return btn;
    }

    private void toggleAutoAdvance() {
        autoAdvancing = !autoAdvancing;
        if (autoAdvancing) {
            controller.startAutoDayAdvance(30);
            autoAdvanceBtn.setText("⏸ Stop Auto Advance");
        } else {
            controller.stopAutoDayAdvance();
            autoAdvanceBtn.setText("▶ Auto Advance (30s)");
        }
    }

    
    private void showAddPlantDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Add New Plant");

        VBox dialogVBox = new VBox(15);
        dialogVBox.setPadding(new Insets(20));
        dialogVBox.setStyle("-fx-background-color: #1a472a;");

        Label titleLabel = new Label("🌱 Add a New Plant");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.web("#e8f5e9"));

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(10));

        // Fields
        TextField nameField = createStyledTextField();
        nameField.setPromptText("e.g., Rose, Basil, Oak");

        TextField freqField = createStyledTextField();
        freqField.setPromptText("Days between watering (e.g., 3)");

        ComboBox<PlantType> typeCombo = new ComboBox<>(
            FXCollections.observableArrayList(PlantType.values()));
        typeCombo.setConverter(new javafx.util.StringConverter<PlantType>() {
            @Override public String toString(PlantType t) { return t != null ? t.getDisplayName() : ""; }
            @Override public PlantType fromString(String s) { return null; }
        });
        typeCombo.setValue(PlantType.INDOOR);
        typeCombo.setStyle(
            "-fx-background-color: #2d2d2d; -fx-text-fill: white; -fx-font-size: 14px; " +
            "-fx-pref-width: 220;");

        TextField heightField = createStyledTextField();
        heightField.setText("5.0");

        // Labels
        Label[] labels = {
            styledLabel("Plant Name:"),
            styledLabel("Water Frequency (days):"),
            styledLabel("Plant Type:"),
            styledLabel("Initial Height (cm):")
        };

        grid.add(labels[0], 0, 0); grid.add(nameField, 1, 0);
        grid.add(labels[1], 0, 1); grid.add(freqField, 1, 1);
        grid.add(labels[2], 0, 2); grid.add(typeCombo,  1, 2);
        grid.add(labels[3], 0, 3); grid.add(heightField,1, 3);

        // Validation label
        Label validationLabel = new Label("");
        validationLabel.setTextFill(Color.web("#ff6b6b"));
        validationLabel.setFont(Font.font("Segoe UI", 13));

        // Buttons
        HBox btnBox = new HBox(15);
        btnBox.setAlignment(Pos.CENTER);

        Button addBtn    = createModernButton("✅ Add Plant", "#4caf50");
        Button cancelBtn = createModernButton("❌ Cancel",    "#f44336");

        addBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String freqText = freqField.getText().trim();
            String heightText = heightField.getText().trim();
            PlantType type = typeCombo.getValue();

            // Validate
            if (name.isEmpty()) {
                validationLabel.setText("⚠️ Plant name cannot be empty.");
                return;
            }
            int freq;
            try {
                freq = Integer.parseInt(freqText);
                if (freq <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                validationLabel.setText("⚠️ Water frequency must be a positive integer.");
                return;
            }
            double height;
            try {
                height = Double.parseDouble(heightText);
                if (height <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                validationLabel.setText("⚠️ Height must be a positive number.");
                return;
            }

            BasePlant newPlant = switch (type) {
                case INDOOR   -> new IndoorPlant(name, freq, height, controller.getCurrentDay());
                case OUTDOOR  -> new OutdoorPlant(name, freq, height, controller.getCurrentDay());
                case MEDICINAL-> new MedicinalPlant(name, freq, height, controller.getCurrentDay());
            };

            controller.addPlant(newPlant);
            dialog.close();
        });

        cancelBtn.setOnAction(e -> dialog.close());
        btnBox.getChildren().addAll(addBtn, cancelBtn);

        dialogVBox.getChildren().addAll(titleLabel, grid, validationLabel, btnBox);

        Scene dialogScene = new Scene(dialogVBox, 480, 340);
        dialog.setScene(dialogScene);
        dialog.showAndWait();
    }

    private void showPlantDetails(BasePlant plant) {
        detailPanel.getChildren().clear();

        // Title row
        Label nameLabel = new Label(plant.getTypeIcon() + "  " + plant.getName());
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        nameLabel.setTextFill(Color.web("#e8f5e9"));

        // Health bar
        double healthPct = plant.getHealth() / 100.0;
        ProgressBar healthBar = new ProgressBar(healthPct);
        healthBar.setPrefWidth(Double.MAX_VALUE);
        String barColor = healthPct > 0.7 ? "#4caf50" : healthPct > 0.3 ? "#ff9800" : "#f44336";
        healthBar.setStyle("-fx-accent: " + barColor + ";");

        Label healthLabel = new Label("Health: " + plant.getHealth() + "% — " + plant.getHealthStatus());
        healthLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        healthLabel.setTextFill(Color.web(barColor));

        // Stats grid
        GridPane stats = new GridPane();
        stats.setHgap(20);
        stats.setVgap(10);
        stats.setPadding(new Insets(10, 0, 10, 0));

        addStatRow(stats, 0, "🌊 Water every:",  plant.getWaterFrequency() + " day(s)");
        addStatRow(stats, 1, "📏 Height:",        String.format("%.1f cm", plant.getHeight()));
        addStatRow(stats, 2, "💧 Last watered:",  "Day " + plant.getLastWateredDay());
        addStatRow(stats, 3, "📅 Created:",        plant.getCreatedDate());
        addStatRow(stats, 4, "🔄 Last updated:",  plant.getLastUpdated());

        int daysSinceWatered = controller.getCurrentDay() - plant.getLastWateredDay();
        addStatRow(stats, 5, "⏳ Days since watered:", String.valueOf(daysSinceWatered));

        // Care tip
        Label tipTitle = new Label("💡 Care Tip");
        tipTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        tipTitle.setTextFill(Color.web("#fff9c4"));

        Label tipLabel = new Label(plant.getCareTip());
        tipLabel.setFont(Font.font("Segoe UI", 13));
        tipLabel.setTextFill(Color.web("#a5d6a7"));
        tipLabel.setWrapText(true);

        // Special actions based on type
        HBox specialActions = buildSpecialActions(plant);

        // Health chart (mini bar)
        BarChart<String, Number> miniChart = buildMiniHealthChart(plant);

        detailPanel.getChildren().addAll(
            nameLabel, healthBar, healthLabel,
            new Separator(), stats,
            new Separator(), tipTitle, tipLabel
        );
        if (specialActions != null) {
            Label specialLabel = new Label("🔧 Special Actions");
            specialLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
            specialLabel.setTextFill(Color.web("#fff9c4"));
            detailPanel.getChildren().addAll(new Separator(), specialLabel, specialActions);
        }
        detailPanel.getChildren().addAll(new Separator(), miniChart);
    }

    private void addStatRow(GridPane grid, int row, String key, String value) {
        Label k = new Label(key);
        k.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        k.setTextFill(Color.web("#aaa"));

        Label v = new Label(value);
        v.setFont(Font.font("Segoe UI", 13));
        v.setTextFill(Color.web("#e8f5e9"));

        grid.add(k, 0, row);
        grid.add(v, 1, row);
    }

    private HBox buildSpecialActions(BasePlant plant) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);

        if (plant instanceof IndoorPlant indoor) {
            Button pruneBtn = createModernButton("✂️ Prune", "#8bc34a");
            pruneBtn.setOnAction(e -> {
                indoor.prune();
                saveAndRefreshDetails(plant);
            });
            box.getChildren().add(pruneBtn);
        } else if (plant instanceof OutdoorPlant outdoor) {
            Button fertilizeBtn = createModernButton("🌱 Fertilize", "#795548");
            fertilizeBtn.setOnAction(e -> {
                outdoor.fertilize();
                saveAndRefreshDetails(plant);
            });
            box.getChildren().add(fertilizeBtn);
        } else if (plant instanceof MedicinalPlant medicinal) {
            Button harvestBtn = createModernButton("🌿 Harvest Leaves", "#009688");
            harvestBtn.setOnAction(e -> {
                medicinal.harvestLeaves();
                saveAndRefreshDetails(plant);
            });
            box.getChildren().add(harvestBtn);
        }

        return box.getChildren().isEmpty() ? null : box;
    }

    private void saveAndRefreshDetails(BasePlant plant) {
        try {
            com.planttracker.database.PlantRepository.savePlant(plant);
        } catch (Exception ex) {
            System.err.println("Save error: " + ex.getMessage());
        }
        showPlantDetails(plant);
        refreshUI();
    }

    private BarChart<String, Number> buildMiniHealthChart(BasePlant plant) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis(0, 100, 20);
        yAxis.setTickLabelFill(Color.web("#aaa"));
        xAxis.setTickLabelFill(Color.web("#aaa"));

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Health Overview");
        chart.setLegendVisible(false);
        chart.setPrefHeight(180);
        chart.setStyle("-fx-background-color: transparent;");
        chart.setAnimated(false);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Health", plant.getHealth()));

        chart.getData().add(series);
        return chart;
    }

    private void showGardenStats() {
        List<BasePlant> plants = controller.getPlants();

        long alive   = plants.stream().filter(BasePlant::isAlive).count();
        long dead    = plants.size() - alive;
        long healthy = plants.stream().filter(p -> "HEALTHY".equals(p.getHealthStatus())).count();
        long warning = plants.stream().filter(p -> "WARNING".equals(p.getHealthStatus())).count();
        long critical= plants.stream().filter(p -> "CRITICAL".equals(p.getHealthStatus())).count();

        long indoor    = plants.stream().filter(p -> p instanceof IndoorPlant).count();
        long outdoor   = plants.stream().filter(p -> p instanceof OutdoorPlant).count();
        long medicinal = plants.stream().filter(p -> p instanceof MedicinalPlant).count();

        OptionalDouble avgHealth = plants.stream()
            .filter(BasePlant::isAlive)
            .mapToInt(BasePlant::getHealth)
            .average();

        OptionalDouble tallest = plants.stream()
            .mapToDouble(BasePlant::getHeight)
            .max();

        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Garden Statistics");

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #1a472a;");

        Label title = new Label("📊 Garden Statistics — Day " + controller.getCurrentDay());
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#e8f5e9"));

        // Stats as a grid
        GridPane grid = new GridPane();
        grid.setHgap(30);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        int r = 0;
        addStatRow(grid, r++, "Total plants:",       String.valueOf(plants.size()));
        addStatRow(grid, r++, "Alive:",               String.valueOf(alive));
        addStatRow(grid, r++, "Dead:",                String.valueOf(dead));
        addStatRow(grid, r++, "Healthy (≥70%):",      String.valueOf(healthy));
        addStatRow(grid, r++, "Warning (30–69%):",    String.valueOf(warning));
        addStatRow(grid, r++, "Critical (<30%):",     String.valueOf(critical));
        addStatRow(grid, r++, "Indoor plants:",       String.valueOf(indoor));
        addStatRow(grid, r++, "Outdoor plants:",      String.valueOf(outdoor));
        addStatRow(grid, r++, "Medicinal plants:",    String.valueOf(medicinal));
        addStatRow(grid, r++, "Avg health (alive):",
            avgHealth.isPresent() ? String.format("%.1f%%", avgHealth.getAsDouble()) : "N/A");
        addStatRow(grid, r, "Tallest plant:",
            tallest.isPresent() ? String.format("%.1f cm", tallest.getAsDouble()) : "N/A");

        // Pie-style bar chart for health distribution
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis   = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Plant Health Distribution");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(200);
        chart.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Healthy",  healthy));
        series.getData().add(new XYChart.Data<>("Warning",  warning));
        series.getData().add(new XYChart.Data<>("Critical", critical));
        series.getData().add(new XYChart.Data<>("Dead",     dead));
        chart.getData().add(series);

        Button closeBtn = createModernButton("Close", "#607d8b");
        closeBtn.setOnAction(e -> dialog.close());

        root.getChildren().addAll(title, grid, chart, closeBtn);
        VBox.setVgrow(grid, Priority.ALWAYS);

        dialog.setScene(new Scene(root, 500, 620));
        dialog.showAndWait();
    }

    private void waterSelectedPlant() {
        BasePlant selected = plantListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No plant selected", "Please select a plant to water.");
            return;
        }
        controller.waterPlant(selected);
        showPlantDetails(selected);
    }

    private void deleteSelectedPlant() {
        BasePlant selected = plantListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No plant selected", "Please select a plant to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Plant");
        confirm.setHeaderText("Delete " + selected.getName() + "?");
        confirm.setContentText("This cannot be undone.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                controller.removePlant(selected);
                detailPanel.getChildren().clear();
                Label empty = new Label("Select a plant to view details");
                empty.setFont(Font.font("Segoe UI", 16));
                empty.setTextFill(Color.web("#aaa"));
                detailPanel.getChildren().add(empty);
            }
        });
    }

    public void refreshUI() {
        List<BasePlant> plants = controller.getPlants();
        plantListView.setItems(FXCollections.observableArrayList(plants));

        dayLabel.setText("📅 Day " + controller.getCurrentDay());

        long alive = plants.stream().filter(BasePlant::isAlive).count();
        statsLabel.setText("🌱 Plants: " + plants.size() + "  |  Alive: " + alive);
    }

    @Override
    public void onPlantsChanged() {
        Platform.runLater(this::refreshUI);
    }

    @Override
    public void onDayAdvanced(int newDay) {
        Platform.runLater(() -> dayLabel.setText("📅 Day " + newDay));
    }

    @Override
    public void onPlantStatusChanged(BasePlant plant) {
        Platform.runLater(() -> {
            BasePlant selected = plantListView.getSelectionModel().getSelectedItem();
            if (selected != null && selected.getId() == plant.getId()) {
                showPlantDetails(plant);
            }
        });
    }

    private TextField createStyledTextField() {
        TextField tf = new TextField();
        tf.setStyle(
            "-fx-background-color: #2d2d2d; -fx-text-fill: white; -fx-font-size: 14px; " +
            "-fx-border-color: #4caf50; -fx-border-radius: 5; -fx-background-radius: 5; " +
            "-fx-pref-width: 220;");
        return tf;
    }

    private Label styledLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        l.setTextFill(Color.web("#a5d6a7"));
        return l;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}