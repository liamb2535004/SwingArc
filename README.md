# SwingArc

**SwingArc** is a 2D cross-section golf game built with **Java** and **JavaFX** using a **Model-View-Controller (MVC)** architecture. Players drag and release to aim shots with a real-time trajectory preview, power gauge, wind influence, varied terrain surfaces (fairway, rough, sand, and water), obstacles, a 9-hole course loaded from JSON files via **Gson**, customizable physics multipliers (power and gravity) and volume settings, and a multi-hole scorecard.

---

## What the Project Is and How to Run It

### Overview & Architecture
The codebase is organized into modular packages to separate game state, rendering, physics simulation, and UI/gameplay control:

* `swingarc` — Main JavaFX application entry point (`App`), sound effects (`SoundEffect`), and `module-info.java`.
* `swingarc.controllers` — Scene and gameplay controllers (`BaseController`, `GameController`, `OptionsController`, `HowToPlayController`, `EndScreenController`, and menu/level selection controllers).
* `swingarc.environment` — Hole and geometry models (`Level`, `Vector2D`, `Obstacle`, `TerrainSegment`, `TerrainType`).
* `swingarc.level` — Hole JSON loading and session state (`LevelLoader`), virtual `1920x1080` canvas rendering (`LevelView`), and nine-hole scoring (`ScorecardData`).
* `swingarc.physics` — Ball state (`Ball`), fixed-timestep simulation (`PhysicsEngine`), and terrain/hazard/wall/cup collision resolution (`CollisionDetector`).
* `src/main/resources` — FXML layouts, CSS styling, and JSON hole definitions (`/levels/hole1.json` – `/levels/hole9.json`).

### How to Run
1. **Install Prerequisites:** Ensure you have **JDK 17+** and **JavaFX** configured (or use your Maven/Gradle build configuration if present).
2. **Clone the Repository:**
   ```bash
   git clone <repository-url>
   cd SwingArc
   ```
3. **Open & Build in Your IDE:** Open the project in your preferred Java IDE (such as IntelliJ IDEA, VS Code, or Eclipse) and ensure JavaFX modules (`javafx.controls`, `javafx.fxml`, `javafx.graphics`, etc.) and Gson are on the module/classpath as defined in `module-info.java`.
4. **Launch the Game:** Run `swingarc.App` (with JavaFX VM arguments if required by your IDE run configuration).
5. **Run Tests:** Run the JUnit test suite from your IDE or build tool to verify controller and gameplay logic.

---

## Teamwork Summary

SwingArc was built collaboratively by **Liam**, **Yoonchan**, and **Kian**, coordinating tasks through Trello and managing code changes with Git branches and peer reviews:

* **Liam:** Worked on MVC and package refactoring (`swingarc.level`, `LevelLoader`, `LevelView`, `ScorecardData`), physics and collision logic (`PhysicsEngine`, `CollisionDetector`, `Ball`, `Obstacle`, `Vector2D`, `Level`), runtime power and gravity multiplier integration, JavaDoc and inline code comments, and project documentation.
* **Yoonchan:** Contributed to core gameplay and JavaFX UI/scene controllers, level design and resource configuration, testing, and task tracking on Trello/Git.
* **Kian:** Contributed to gameplay and UI features, testing, peer code reviews before merges, and Git/Trello workflow coordination.
