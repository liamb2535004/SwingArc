# Deliverable 4 — Changes Since the Proposal

**SwingArc** · Program Development in a Graphical Environment · Fall 2026
Team: Kian, Yoonchan, Liam

SwingArc is a 2D cross-section golf game built with Java and JavaFX. The player
drags and releases to aim, sees a trajectory preview and a power gauge, and plays
a nine-hole course loaded from JSON files. This document lists what changed
between the proposal and the implementation, shows the running game, and
describes how we used Git and Trello.

## 1. Changes since the proposal

Each item below was checked against the current source code. For every change we
explain why it was added.

### 1.1 Pause menu

* **Where:** `LevelLoader` (input handling and pause state), `LevelView`
  (`drawPauseOverlay`, `drawPauseMenuButton`) and the pause button drawn in the
  HUD by `drawTopHUD`.
* **What it does:** A pause button in the top-right corner of the HUD freezes
  input (`GameController` ignores mouse events while `isPaused()` is true) and
  shows an overlay with *Resume*, *How to Play* and *Main Menu* buttons.
* **Why:** A round of nine holes takes several minutes. Players need a way to
  stop, re-read the controls, or leave the hole without closing the program.
* **Note:** The overlay is drawn on the game canvas, not in FXML, so it stays
  consistent with the rest of the hole rendering. In the current build the pause
  menu opens from the HUD button. A hint about pausing with the ESC key was added
  to the UI earlier (commit `1f93daa`), but there is no keyboard handler for ESC in
  the code today, so the button is the supported way to pause.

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
* **What changed:** Level loading, input handling and rendering started out in one
  class. They are now separate:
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

We tracked tasks on a Trello board with the lists **Backlog → To Do → In Progress
→ Testing → Done**. Each card describes one task and is assigned to the team
member responsible. Cards were moved across the lists as the work progressed, and
a card only moved to Done after it had been tested.
