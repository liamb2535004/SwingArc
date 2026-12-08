# Deliverable 4 — Changes Since the Proposal

**SwingArc** · Program Development in a Graphical Environment · Fall 2026
Team: Kian, Yoonchan, Liam

SwingArc is a 2D cross-section golf game built with Java and JavaFX. The player
drags and releases to aim, sees a trajectory preview and a power gauge, and plays
a nine-hole course loaded from JSON files. This document lists what changed
between the proposal and the implementation, shows the running game, and
describes how we used Git and Trello.

## 1. Changes since the proposal

The proposal (Deliverable 1, 14 September 2026) described a 2D golf game with nine
holes, side view with a scrolling camera, click-and-drag aiming with a preview
line and power bar, wind, a scorecard, and a menu, level select, HUD and results
screen. All of those features are in the finished game. The tables below show
where the implementation differs from the proposal. Every item was checked against
the current source code.

### 1.0 Proposed classes versus implemented classes

| Proposal | Implementation | Notes |
|---|---|---|
| `MainApp` | `App` | Same role: starts the app, plays the background music. |
| `SceneManager` | `MasterController` | Loads each FXML scene and adds the button click sound to every button. |
| `GameLoop` (planned as an `AnimationTimer`) | A 60 FPS fixed-timestep `Timeline` inside `GameController` | The `Timeline` steps the physics, then redraws the canvas after every step. |
| `PhysicsEngine`, `Vector2D`, `Ball`, `Level`, `CollisionDetector` | Same names | `Ball` gained `inWater` and `grounded` flags, `PhysicsEngine` gained global power and gravity multipliers. |
| `Obstacle` (`SandTrap`, `Water`, `Wall`) | `Obstacle`, `TerrainSegment` and the `TerrainType` enum (`FAIRWAY`, `ROUGH`, `SAND`, `WATER`, `WALL`) | An enum with a friction and bounce value per surface replaced three separate subclasses. |
| `InputController` | `GameController` (press, drag, release) with canvas events routed by `LevelLoader` | Aiming, trajectory preview and launching live in `GameController`. |
| `ScoreManager` | `ScorecardData` (per-run scores) and `PlayerDataManager` (saved best scores) | See 1.3. |
| `LevelLoader` | `LevelLoader` and `LevelView` | See 1.6. |
| *(not planned)* | `BaseController`, `MainMenuController`, `LevelSelectController`, `OptionsController`, `HowToPlayController`, `EndScreenController`, `SoundEffect` | One controller per FXML screen, plus the Options and How to Play screens. |

Other differences from the proposal:

* **Java version:** the proposal said Java 17. The project compiles at language
  level 16 (`pom.xml`) and the README asks for JDK 17 or newer.
* **Testing:** the proposal planned JUnit 5 tests for the physics and score
  counting. The suite now has 48 tests covering `Ball`, `PhysicsEngine`,
  `CollisionDetector`, `Vector2D`, the environment classes and `LevelLoader`.
* **Extras:** the proposal said sound and saving the best score were optional
  extras "if we finish early". Both were implemented (1.2 and 1.3).

The sections below explain each addition that goes beyond the proposal and why we
made it.

### 1.1 Pause menu

* **Where:** `LevelLoader` (input handling and pause state), `LevelView`
  (`drawPauseOverlay`, `drawPauseMenuButton`) and the pause button drawn in the
  HUD by `drawTopHUD`.
* **What it does:** The pause button in the top-right corner of the HUD, or the
  **ESC** key, opens the pause menu. It freezes the ball (the physics step is
  skipped while `isPaused()` is true), blocks aiming input, and shows an overlay
  with *Resume*, *How to Play* and *Return to menu* buttons and the hint "Press ESC
  to resume". Pressing ESC again, or clicking *Resume*, continues the hole.
* **Why:** A round of nine holes takes several minutes. Players need a way to
  stop, re-read the controls, or leave the hole without closing the program.
* **ESC handling:** `LevelLoader.togglePause()` is the single entry point for the
  button, the Resume button and the ESC key. If the player is in the middle of a
  drag when the game is paused, the aim is cancelled without costing a stroke
  (`GameController.cancelAim()`). Pausing is ignored while a water-hazard reset or
  hole-completion transition is playing (`GameController.canPause()`), so the menu
  cannot interrupt those timed sequences. The key handler is attached to the scene
  that contains the hole, so ESC does nothing on other screens.
* **Note:** The overlay is drawn on the game canvas, not in FXML, so it stays
  consistent with the rest of the hole rendering.

### 1.2 Background music and button click sounds (`SoundEffect`)

* **Where:** `swingarc.SoundEffect`, `App` (starts the music),
  `MasterController` (plays the click sound), `OptionsController` (volume slider).
* **What it does:** `SoundEffect` wraps a JavaFX `MediaPlayer`. Static methods start
  a looping background track (`/sounds/music.mp3`) once for all scenes and set a
  global master volume. Instances play short effects such as
  `/sounds/button_click.mp3`. The Options volume slider changes the master volume.
* **Why:** Audio feedback makes the menus feel responsive and gives the game some
  atmosphere. The shared master volume lets the player mute or lower everything
  from one place.

### 1.3 Persistent high-score save file (`PlayerDataManager`)

* **Where:** `swingarc.PlayerDataManager`, `ScorecardData`, `EndScreenController`.
* **What it does:** `PlayerDataManager` is a singleton that stores the best score
  for each hole in `saves.csv`. The file lives in the user's home folder under
  `.swingarc/`. On first run it is copied from a default file packaged in the
  resources. `saveHoleScore` only overwrites a hole's entry when the new score
  beats the stored one. The scorecard shown after each hole reads these values.
* **Why:** Golf is a game of improving your own score. Keeping the file outside
  the jar means scores survive between sessions and are not lost when the
  application is rebuilt.

### 1.4 Lombok dependency

* **Where:** `pom.xml` (`lombok` 1.18.42, scope `provided`), `module-info.java`
  (`requires static lombok`), used in `LevelLoader` and `PlayerDataManager`.
* **What it does:** `@Getter` and `@Setter` generate accessors at compile time.
  The commit that introduced it ("Slashed boilerplate code in LevelLoader in
  favor of Lombok") removed the hand-written getters and setters from
  `LevelLoader`.
* **Why:** `LevelLoader` holds a lot of session state (current level, ball
  position, strokes, total score, selected hole). Generated accessors keep the
  class short and readable.
* **Build note:** Lombok has to be registered as an annotation processor. We added
  `annotationProcessorPaths` to the compiler plugin so the project also builds on
  JDK 23 and later, where processors on the classpath are no longer picked up
  automatically.

### 1.5 Power and gravity multiplier sliders in Options

* **Where:** `OptionsController`, `options.fxml`, `PhysicsEngine`
  (`setPowerMultiplier`, `setGravityMultiplier` and their getters).
* **What it does:** Two sliders next to the volume slider change how hard a shot
  launches and how strongly gravity pulls on the ball. The current value is shown
  as text (for example `1.0x`) and the settings carry over between holes.
* **Why:** Players have different preferences, and the sliders let us tune the
  feel of the game during testing without editing constants. They also give the
  game a simple difficulty setting.

### 1.6 `LevelLoader` split into `LevelLoader` and `LevelView` (MVC)

* **Where:** `swingarc.level.LevelLoader` and `swingarc.level.LevelView`.
* **What changed:** The proposal listed a single `LevelLoader` that loads a hole's
  data. The class grew to hold loading, session state, input handling and drawing.
  On 6 December 2026 the drawing code was moved out into a new class, so the two
  are now separate:
  * `LevelLoader` extends `BaseController`. It loads the hole JSON with Gson,
    owns the session state and routes canvas mouse events.
  * `LevelView` only draws. Its `render(...)` method receives everything it needs
    as arguments (terrain, obstacles, cup, ball, trajectory dots, strokes,
    score, power ratio, pause flag) and holds no game state.
  * The model lives in `swingarc.environment` and `swingarc.physics`.
* **Why:** The course requires a clear Model–View–Controller separation. Moving
  all drawing code into `LevelView` means the controller no longer contains any
  rendering logic, and the model classes have no JavaFX dependencies.

## 2. Snapshots of output

**Figure 1 — Main Menu**

![Figure 1 — Main Menu](docs_pipeline/screenshot_main_menu.png)

**Figure 2 — A hole in progress**

The ball is being dragged. The HUD (hole, par, strokes, wind, score and the pause
button), the dashed trajectory preview, the sand and water hazards, the cup with
its flag, and the power gauge on the right are all visible.

![Figure 2 — A hole in progress](docs_pipeline/screenshot_gameplay.png)

## 3. Git usage

The repository is at <https://github.com/liamb2535004/SwingArc>. Its history runs
from 15 September 2026 to 7 December 2026 and has about 160 commits.

* **Feature branches.** Work was done on topic branches such as `main-menu-ui`,
  `level-select-ui`, `game-ui`, `options-ui`, `end-screen-ui`, `ui-sfx`,
  `physics-engine`, `Level-Data-&-Obstacles`, `controller-organization`,
  `player-saves`, `lombok-impl` and `obstacle-color-change`.
* **Pull requests.** Branches were merged into `main` through GitHub pull
  requests (numbered #1 to #23 in the history), which gave a teammate the chance
  to review the change before it landed.
* **Commit messages** describe the work done, for example "Created data manager
  class and added lombok to dependencies" and "Made scorecard appear after each
  hole finish".
* **Contributions.** All three of us have commits in the repository, with the
  split described in the README's Teamwork Summary.

## 4. Trello usage

Our board is at <https://trello.com/b/vIRhXr9u/swingarc>. It has the lists
**Backlog**, **To Do**, **In Progress** and **Done**. The proposal also planned a
Testing list, but we tracked testing with a "Final Testing" card and its
checklist instead. At submission time every task is in Done (11 cards).

Each card is a clearly named task, assigned to the team members who did it, and
many have checklists that were completed (for example 5/5 on "Physics
Engine/Collisions" and "Graphics and UI/UX", 3/3 on the build setup card, 2/2 on
"Data storage" and 12/12 on "Final Testing"). The cards cover:

* Setup: "Initialize GitHub repo", "Trello board organization" and "Pull current
  remote code. Configure Java, JavaFX & Maven versions to match pom file".
* Features: "Physics Engine/Collisions", "Hook up Physics engine to rendering",
  "Graphics and UI/UX", "Map designs (9+)", "Data storage" and "Sound design".
* Teamwork and quality: "Merge PR requests and solve conflicts" (all three of
  us) and "Final Testing" (all three of us).
