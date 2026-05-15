# 🌿 Plant Care & Growth Tracker

A desktop application built with **Java 21** and **JavaFX** for tracking and managing your plants' care schedules, growth progress, and health status. Data is persisted locally using **SQLite**.

---

## ✨ Features

- **Add & Manage Plants** — Track Indoor, Outdoor, and Medicinal plant types
- **Health Monitoring** — Real-time health percentage for each plant
- **Watering Reminders** — Configurable water frequency per plant with day-based tracking
- **Auto Growth Simulation** — Plants grow automatically every 5 minutes in the background
- **Day Advancement** — Manually or automatically advance days to simulate plant growth over time
- **Growth Charts** — Visualize plant height and health over time
- **Persistent Storage** — All data saved to a local SQLite database
- **Care Tips** — Plant-type-specific care advice
- **Modern UI** — Styled JavaFX interface with a dark green theme

---

## 🗂️ Project Structure

```
PlantCareandGrowthTracker2.0/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/planttracker/
                ├── Launcher.java                  # App entry point
                ├── PlantTrackerApp.java            # Main JavaFX Application
                ├── PlantListCell.java              # Custom ListView cell
                ├── controllers/
                │   └── PlantController.java        # Business logic & data management
                ├── database/
                │   ├── DatabaseConnection.java     # SQLite connection manager
                │   └── PlantRepository.java        # CRUD operations
                ├── models/
                │   ├── BasePlant.java              # Abstract base class
                │   ├── IndoorPlant.java
                │   ├── OutdoorPlant.java
                │   ├── MedicinalPlant.java
                │   ├── PlantType.java              # Enum for plant types
                │   └── CareTips.java               # Interface for care tips
                └── styles/
                    └── application.css             # UI stylesheet
```

---

## 🛠️ Tech Stack

| Technology | Version |
|---|---|
| Java | 21 |
| JavaFX | 21.0.2 |
| SQLite JDBC | 3.45.1.0 |
| Maven | 3.x |

---

## ⚙️ Prerequisites

Make sure you have the following installed before running the project:

- **Java Development Kit (JDK) 21** — [Download here](https://adoptium.net/)
- **Apache Maven 3.x** — [Download here](https://maven.apache.org/download.cgi)
- **Git** — [Download here](https://git-scm.com/)

Verify installations:
```bash
java -version
mvn -version
git --version
```

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/syedinzamamul16/Plant-Care-and-Growth-Tracker.git
cd Plant-Care-and-Growth-Tracker
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

```bash
mvn javafx:run
```

Or run the fat JAR directly:

```bash
java -jar target/plant-tracker-1.0.0-fat.jar
```

---

## 🌱 How to Use

1. **Launch** the app using the run command above
2. **Add a plant** by clicking the "Add Plant" button and filling in the details (name, type, watering frequency, starting height)
3. **View plant details** by selecting any plant from the list on the left
4. **Water a plant** using the "Water Now" button in the detail panel
5. **Advance days** manually with the "Next Day" button, or enable Auto-Advance
6. **Monitor health** — if a plant is not watered on time, its health drops; water it to revive it
7. **Delete a plant** using the "Remove" button in the detail panel

---

## 🗃️ Database

The app uses a local **SQLite** database stored at:

```
src/main/java/com/planttracker/database/.planttracker/plant_tracker.db
```

> **Note:** This file is auto-created on first run. No setup needed.

---

## 🔧 Building a Fat JAR

To build a standalone executable JAR with all dependencies:

```bash
mvn clean package
```

The output JAR will be at:
```
target/plant-tracker-1.0.0-fat.jar
```

---

## 🤝 Contributing

Contributions are welcome! Feel free to:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/YourFeature`)
3. Commit your changes (`git commit -m 'Add YourFeature'`)
4. Push to the branch (`git push origin feature/YourFeature`)
5. Open a Pull Request

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

## 👤 Author

**Your Name**
- GitHub: [@syedinzamamul16](https://github.com/syedinzamamul16)
