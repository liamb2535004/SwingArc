# SwingArc

SwingArc is a 2D golf game built with **Java** and **JavaFX** using a **Model-View-Controller (MVC)** architecture, **Gson** for level data deserialization, and **JUnit** for automated testing. Players aim and launch shots across a 9-hole course featuring varied terrain, hazards, wind, and adjustable physics settings.

---

## Features

- **9-Hole Golf Course:** Loads hole definitions dynamically from JSON resources (`/levels/hole1.json` through `/levels/hole9.json`), complete with par values, wind, tee/cup positions, terrain segments, and obstacles.
- **Slingshot Aiming & Trajectory Preview:** Click and drag to aim shots with a real-time power gauge and predicted trajectory arc.
- **Terrain & Hazard Mechanics:** Supports fairway, rough, sand traps, water hazards (with stroke penalties and safe-spot recovery), and obstacle collisions.
- **Adjustable Physics & Audio Options:** Configure master volume, shot power multiplier (`powerMultiplier`), and gravity multiplier (`gravityMultiplier`) in the settings menu.
- **Scorecard & Progression:** Tracks strokes and par per hole, computes cumulative relative-to-par scores, and displays a scorecard summary between holes and at course completion.

---

## Architecture & Project Structure

The project follows an **MVC** layout modularized with Java Platform Module System (`module-info.java`) boundaries:

```text
src/
├── main/
│   ├── java/
│   │   ├── module-info.java
│   │   └── swingarc/
│   │       ├── App.java                  # JavaFX application entry point
│   │       ├── SoundEffect.java          # Audio playback and volume state
│   │       ├── controllers/              # Scene & gameplay controllers
│   │       │   ├── BaseController.java
│   │       │   ├── EndScreenController.java
│   │       │   ├── GameController.java
│   │       │   ├── HowToPlayController.java
│   │       │   ├── LevelSelectController.java
│   │       │   ├── MainMenuController.java
│   │       │   ├── MasterController.java
│   │       │   └── OptionsController.java
│   │       ├── environment/              # Course & geometry domain models
│   │       │   ├── Level.java
│   │       │   ├── Obstacle.java
│   │       │   ├── TerrainSegment.java
│   │       │   ├── TerrainType.java
│   │       │   └── Vector2D.java
│   │       ├── level/                    # Level loading, canvas view & scorecard state
│   │       │   ├── LevelLoader.java
│   │       │   ├── LevelView.java
│   │       │   └── ScorecardData.java
│   │       └── physics/                  # Ball state, integration & collision resolution
│   │           ├── Ball.java
│   │           ├── CollisionDetector.java
│   │           └── PhysicsEngine.java
│   └── resources/
│       ├── levels/                       # Hole JSON files (hole1.json - hole9.json)
│       └── scenes/                       # FXML layouts and stylesheets
└── test/
    └── java/                             # JUnit test suite
```

### Layer Responsibilities
- **Models (`swingarc.environment`, `swingarc.physics`, `swingarc.level.ScorecardData`):** Represent levels, terrain, obstacles, 2D vectors, ball state, physics simulation/collisions, and scorecard records.
- **View (`swingarc.level.LevelView`, `resources/scenes/*.fxml`):** Renders the virtual `1920x1080` canvas (sky, terrain, obstacles, cup/flag, trajectory arc, ball, HUD, power gauge, and pause overlay) and defines UI scene layouts.
- **Controllers (`swingarc.controllers.*`, `swingarc.level.LevelLoader`):** Manage scene navigation, FXML initialization, user input events, fixed-timestep simulation ticks, and settings synchronization.

---

## Building and Running

### Prerequisites
- **JDK** (compatible with your configured JavaFX SDK / Maven or Gradle build)
- **JavaFX** (`javafx.controls`, `javafx.fxml`, `javafx.graphics`, `javafx.media`)
- **Gson** (`com.google.gson`)
- **JUnit** (for running unit tests)

### Running the Application
1. Ensure JavaFX modules and Gson are on the module/classpath (matching `module yoonchan.swingarc` in `module-info.java`).
2. Run `swingarc.App` from your IDE or build tool.

### Running Tests
- Execute the JUnit test classes under `src/test/java` using your IDE test runner or build tool (`mvn test` / `gradle test`, depending on project setup).

---

## Controls & Gameplay

- **Aim & Shoot:** Click and drag away from the ball on the canvas to set direction and power, then release to launch.
- **Pause Menu:** Click the pause button in the top-right corner of the HUD during a hole to resume, open **How to Play**, adjust **Settings**, or **Return to Menu**.
- **Settings:** Adjust **Volume**, **Power Multiplier**, and **Gravity Multiplier**; values persist across scenes during the session.
