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
1. **Install prerequisites:** a JDK (17 or newer) and Maven. JavaFX, Gson, Lombok and JUnit are downloaded by Maven.
2. **Clone the repository:**
   ```bash
   git clone https://github.com/liamb2535004/SwingArc
   cd SwingArc
   ```
3. **Start the game:**
   ```bash
   mvn javafx:run
   ```
   You can also open the project in NetBeans or IntelliJ and run `swingarc.App`.
4. **Run the tests:**
   ```bash
   mvn clean test
   ```
5. **Build the Javadoc:**
   ```bash
   mvn javadoc:javadoc
   ```
   The pages are written to `target/site/apidocs/index.html`.

**Controls:** press and hold below the top bar, drag away from where you want the ball to go, and release to hit. Press `ESC` or click the pause button to pause.

Full documentation (user's guide, design overview with class diagrams, challenges and lessons learned) is in `SwingArc_Project_Documentation.pdf`.

---

## Teamwork Summary

SwingArc was built collaboratively by **Liam**, **Yoonchan**, and **Kian**, coordinating tasks through Trello and managing code changes with Git branches and peer reviews:

* **Liam:** Worked on MVC and package refactoring (`swingarc.level`, `LevelLoader`, `LevelView`, `ScorecardData`), JavaDoc and inline code comments, and project documentation.
* **Yoonchan:** Contributed to core gameplay and JavaFX UI/scene controllers, level design and resource configuration, testing, and task tracking on Trello/Git.
* **Kian:** physics and collision logic (`PhysicsEngine`, `CollisionDetector`, `Ball`, `Obstacle`, `Vector2D`, `Level`), contributed to gameplay and UI features, testing, peer code reviews before merges, and Git/Trello workflow coordination.
