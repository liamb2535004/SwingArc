# Deliverable 4 — Changes Since the Proposal

SwingArc · Program Development in a Graphical Environment · Fall 2026
Team: Kian, Yoonchan, Liam

SwingArc is a 2D golf game built with Java and JavaFX. You drag the ball back and release to hit it, a dashed line previews the shot while you aim, and a power gauge shows how hard you're pulling. The course has nine holes, each loaded from a JSON file. This document covers what changed between the proposal and the finished game, shows the game running, and explains how we used Git and Trello.

## 1. Changes since the proposal

The proposal (Deliverable 1, 14 September 2026) promised nine holes, a side view with a scrolling camera, click-and-drag aiming with a preview line and a power bar, wind, a scorecard, and a menu, level select, HUD and results screen. All of that is in the game. The differences are in how we built it and in a few things we added along the way. I checked every item below against the current code.

### 1.0 Proposed classes and what we ended up with

| Proposal | Implementation | Notes |
|---|---|---|
| `MainApp` | `App` | Starts the app and the background music. |
| `SceneManager` | `MasterController` | Loads each FXML scene and puts the click sound on every button. |
| `GameLoop` (planned as an `AnimationTimer`) | A 60 FPS fixed-timestep `Timeline` inside `GameController` | Each tick steps the physics and then redraws the canvas. |
| `PhysicsEngine`, `Vector2D`, `Ball`, `Level`, `CollisionDetector` | Same names | `Ball` gained `inWater` and `grounded` flags. `PhysicsEngine` gained global power and gravity multipliers. |
| `Obstacle` (`SandTrap`, `Water`, `Wall`) | `Obstacle`, `TerrainSegment` and the `TerrainType` enum (`FAIRWAY`, `ROUGH`, `SAND`, `WATER`, `WALL`) | One enum with a friction and bounce value per surface replaced three subclasses. |
| `InputController` | `GameController` (press, drag, release), with canvas events routed by `LevelLoader` | Aiming, the trajectory preview and launching all live in `GameController`. |
| `ScoreManager` | `ScorecardData` (scores for the current run) and `PlayerDataManager` (saved best scores) | See 1.3. |
| `LevelLoader` | `LevelLoader` and `LevelView` | See 1.6. |
| (not planned) | `BaseController`, `MainMenuController`, `LevelSelectController`, `OptionsController`, `HowToPlayController`, `EndScreenController`, `SoundEffect` | One controller per FXML screen, plus the Options and How to Play screens. |

A few other things differ from the proposal. We wrote Java 17 in the proposal, but the project compiles at language level 16 (see `pom.xml`) and the README asks for JDK 17 or newer. The proposal planned JUnit 5 tests for the physics and score counting. The suite now has 48 tests covering `Ball`, `PhysicsEngine`, `CollisionDetector`, `Vector2D`, the environment classes and `LevelLoader`. We also called sound and saved best scores optional extras "if we finish early". We finished both (see 1.2 and 1.3).

The rest of this section covers each addition and why we made it.

### 1.1 Pause menu

The pause button in the top-right corner of the HUD opens the pause menu, and so does the ESC key. While the menu is open the ball stops moving and aiming is blocked. The overlay offers Resume, How to Play and Return to menu, with a line at the bottom saying "Press ESC to resume". Pressing ESC again, or clicking Resume, continues the hole.

A round of nine holes takes a few minutes, and players need a way to stop, reread the controls or leave without closing the program. The code is in `LevelLoader` (input and pause state) and `LevelView` (`drawPauseOverlay`, `drawPauseMenuButton`).

The button, the Resume button and the ESC key all go through one method, `LevelLoader.togglePause()`. If the player is partway through a drag when the game pauses, the aim is cancelled and no stroke is counted (`GameController.cancelAim()`). Pausing is ignored while a water-hazard reset or a hole-completion animation is playing (`GameController.canPause()`), so the menu can't cut those off. The key handler is attached to the scene that holds the hole, so ESC does nothing on the other screens. The overlay is drawn on the game canvas rather than in FXML, which keeps it consistent with the rest of the hole rendering.

### 1.2 Background music and sound effects (`SoundEffect`)

`SoundEffect` wraps a JavaFX `MediaPlayer`. Its static methods start one looping music track (`/sounds/music.mp3`) for all scenes and set a shared master volume. Instances play short effects: the button click, a ball hit that sounds different depending on how hard the ball is struck, a splash when it lands in water, and a sound when it drops into the cup. `App` starts the music, `MasterController` plays the click, and the volume slider in `OptionsController` changes the master volume.

Sound makes the menus feel responsive and gives the game some atmosphere. Because the volume is shared, one slider lowers or mutes everything.

### 1.3 Saved high scores (`PlayerDataManager`)

`PlayerDataManager` is a singleton that keeps the best score for each hole in a file called `saves.csv`. The file sits in a `.swingarc` folder in the user's home directory. On the first run it is copied from a default file packaged in the resources. `saveHoleScore` only overwrites a hole's entry when the new score is better, and the scorecard shown after each hole reads these values.

Improving your own score is most of the fun in golf. Storing the file outside the jar means the scores survive between sessions and rebuilds. The classes involved are `PlayerDataManager`, `ScorecardData` and `EndScreenController`.

### 1.4 Lombok

We added Lombok 1.18.42 (scope `provided` in `pom.xml`, `requires static lombok` in `module-info.java`). It is used in `LevelLoader` and `PlayerDataManager`, where `@Getter` and `@Setter` generate the accessors at compile time. The commit that introduced it, "Slashed boilerplate code in LevelLoader in favor of Lombok", deleted the hand-written getters and setters from `LevelLoader`.

`LevelLoader` carries a lot of session state: the current level, ball position, strokes, total score and selected hole. Without Lombok that is a long run of trivial methods.

Lombok has to be registered as an annotation processor. JDK 23 and newer no longer pick processors up from the classpath, so the build broke on those versions. We added `annotationProcessorPaths` to the compiler plugin, and the project now builds on both older and newer JDKs.

### 1.5 Power and gravity sliders in Options

The Options screen has two sliders next to the volume slider. One scales how hard a shot launches and the other scales gravity. Each shows its current value as text (for example `1.0x`), and the setting stays in place from hole to hole. The code is in `OptionsController`, `options.fxml`, and `PhysicsEngine` (`setPowerMultiplier` and `setGravityMultiplier` with their getters).

We wanted to tune the feel of the ball during testing without editing constants and recompiling. The sliders turned out to work as a simple difficulty setting too.

### 1.6 `LevelLoader` split into `LevelLoader` and `LevelView`

The proposal listed one `LevelLoader` that reads a hole's data. Over time it also held session state, input handling and all the drawing. On 6 December 2026 the drawing code moved into a new class, `LevelView`.

`LevelLoader` now extends `BaseController`. It loads the hole JSON with Gson, owns the session state and routes canvas mouse events. `LevelView` only draws. Its `render(...)` method receives everything it needs as arguments (terrain, obstacles, cup, ball, trajectory dots, strokes, score, power ratio, pause flag) and keeps no game state of its own. The model is in `swingarc.environment` and `swingarc.physics`, and none of it depends on JavaFX.

The course requires a clear Model–View–Controller split. With the drawing in `LevelView`, the controller has no rendering code left in it.

## 2. Snapshots of output

**Figure 1 — Main Menu**

![Figure 1 — Main Menu](docs_pipeline/screenshot_main_menu.png)

**Figure 2 — A hole in progress**

The ball is mid-drag. You can see the HUD (hole, par, strokes, wind, score and the pause button), the dashed trajectory preview, the sand and water hazards, the cup with its flag, and the power gauge at the bottom.

![Figure 2 — A hole in progress](docs_pipeline/screenshot_gameplay.png)

## 3. Git usage

The repository is at <https://github.com/liamb2535004/SwingArc>. The history runs from 15 September 2026 to 7 December 2026 and has about 160 commits.

We worked on topic branches named after the feature, such as `main-menu-ui`, `level-select-ui`, `game-ui`, `options-ui`, `end-screen-ui`, `ui-sfx`, `physics-engine`, `Level-Data-&-Obstacles`, `controller-organization`, `player-saves`, `lombok-impl` and `obstacle-color-change`. Each branch went into `main` through a GitHub pull request, so a teammate could look at the change before it landed. There are more than 25 pull requests, numbered from #1 in the history.

Commit messages say what changed, for example "Created data manager class and added lombok to dependencies" and "Made scorecard appear after each hole finish". All three of us have commits in the repository. The README's Teamwork Summary describes who did what.

## 4. Trello usage

Our board is at <https://trello.com/b/vIRhXr9u/swingarc>. It has four lists: Backlog, To Do, In Progress and Done. The proposal also planned a Testing list, but we ended up tracking testing on a "Final Testing" card and its checklist. All 11 cards are in Done.

Each card names one task and is assigned to the people who did it. Several have checklists that were fully ticked off: 5/5 on "Physics Engine/Collisions" and on "Graphics and UI/UX", 3/3 on the build setup card, 2/2 on "Data storage" and 12/12 on "Final Testing".

Setup is covered by "Initialize GitHub repo", "Trello board organization" and "Pull current remote code. Configure Java, JavaFX & Maven versions to match pom file". The feature cards are "Physics Engine/Collisions", "Hook up Physics engine to rendering", "Graphics and UI/UX", "Map designs (9+)", "Data storage" and "Sound design". "Merge PR requests and solve conflicts" and "Final Testing" were shared by all three of us.
