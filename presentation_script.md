# SwingArc — Presentation Script

Total time: about 10 to 12 minutes (limit 15). Demo 5–8 min, programmer's overview
3–5 min, Javadoc shown during the overview.

## Before you go on stage (checklist)

- [ ] `mvn clean test` passes (47 tests).
- [ ] Run `mvn javadoc:javadoc`, then open `target/site/apidocs/index.html` in a
      browser tab. (`mvn clean` deletes it, so generate it after the last clean.)
- [ ] Game started once with `mvn javafx:run` so the first launch is not cold.
- [ ] `docs_pipeline/diagramA_final.png` and `docs_pipeline/diagramB_final.png`
      open in an image viewer, next to the Javadoc tab.
- [ ] Laptop power adapter and projection cable.
- [ ] Volume up a little (the game has background music and click sounds).

---

## Part 1 — Live demo (Kian leads, about 6 minutes)

**Opening (20 s)**
Say: "SwingArc is a 2D cross-section golf game in JavaFX. You drag the ball to aim,
release to shoot, and try to sink it in the cup in as few strokes as possible. There
are nine holes."

| Time | Click / do | Say |
|---|---|---|
| 0:20 | Start the game. The **Main Menu** is showing. | "This is the main menu: Play, Level Select, Options and Quit. Music starts automatically and every button makes a click sound." |
| 0:50 | Click **OPTIONS**. | "Options has a volume slider and two sliders we added for tuning: a power multiplier and a gravity multiplier. They change the physics engine live." |
| 1:20 | Move the **gravity** slider up, then back to 1.0x. Go back. | "Higher gravity means a heavier-feeling ball. I'll reset it to normal." |
| 1:40 | Click **LEVEL SELECT**, look at the holes, pick **Hole 1** (or use **PLAY – Level 1**). | "Level Select lets us jump to any hole. The hole layouts are JSON files that we load at runtime." |
| 2:00 | On the hole, point at the **HUD**: hole, par, strokes, wind, score. | "The top bar shows the hole number, par, strokes taken, wind in mph and the running score." |
| 2:20 | **Press and hold on the ball and drag** backwards. Keep holding. | "While I drag, I get a dashed trajectory preview and the power gauge on the right fills up. The further I drag, the harder the shot." |
| 2:50 | Release. Let the ball fly and roll. | "Release to shoot. The physics engine handles gravity, wind and friction, and the collision code handles the terrain." |
| 3:20 | Point out **sand** and **water**. Hit a shot into the **water** on purpose. | "Different surfaces behave differently. Each surface has its own friction. If you land in water, the ball is put back at its last safe spot." |
| 3:50 | Click the **pause button** (top right), or press **ESC**. | "The pause menu stops the game and lets us resume, open How to Play, or go back to the main menu. ESC pauses and resumes from the keyboard." |
| 4:10 | Press **ESC** again (or click **Resume**). Play the hole to the cup (have a good shot rehearsed). | "Resume puts us right back where we were." |
| 4:50 | The **scorecard** appears after the hole. | "After each hole we get a scorecard. Our best score for every hole is saved to a file in the user's home folder, so it is still there next time." |
| 5:20 | Optionally go to **Level Select** and show a harder hole with obstacles (red). | "Later holes add obstacles and more hazards." |
| 5:45 | Wrap up. | "That is the game. Now we'll walk through how it is built." |

**If something goes wrong:** keep talking, restart with `mvn javafx:run`, and say what
you expected to happen. Do not debug on stage.

---

## Part 2 — Programmer's overview (all three, about 4 minutes)

Show **Diagram A** and **Diagram B** (`docs_pipeline/diagramA_final.png`,
`docs_pipeline/diagramB_final.png`) and the Javadoc home page
(`target/site/apidocs/index.html`) as each person talks.

> Diagram A is the model: course data, ball, physics and scoring. Diagram B is the
> controllers and the hole view. The class names below match the current code.

**Intro (Liam, 20 s):** "The project follows Model–View–Controller. There are four
packages: `swingarc.controllers`, `swingarc.environment` and `swingarc.physics` for
the model and logic, and `swingarc.level` for the hole view and loading. Each of us
will cover our own part."

### Kian — physics and collisions (`swingarc.physics`, about 80 s)

- "The ball is a `Ball`: position, velocity, radius, and flags like `isMoving`,
  `isGrounded` and `isInWater`."
- "`PhysicsEngine.update(ball, dt, ...)` runs one fixed time step. It applies
  gravity (980 units per second squared, scaled by the gravity multiplier), wind
  and surface friction. `launch` turns the drag into a starting velocity, scaled by
  the power multiplier."
- "`CollisionDetector.resolve(...)` checks the ball against the terrain segments and
  obstacles and fixes its position and velocity. `isInCup(...)` tells us when the
  hole is finished, and `findSegmentAtX` looks up which terrain segment is under
  the ball."
- "These classes have no JavaFX code in them, so they are easy to unit test.
  `BallTest`, `PhysicsEngineTest` and `CollisionDetectorTest` cover them."
- "I also extended the `Vector2D` math helpers the physics needs, and wrote the unit
  tests for all of this."
- *(Show: Diagram A, physics classes. Javadoc: `PhysicsEngine`, `CollisionDetector`.)*

### Yoonchan — UI and controllers (`swingarc.controllers`, about 80 s)

- "Every screen has an FXML file in `scenes/` and a controller. `BaseController` is
  an abstract class with the shared behaviour, and `MainMenuController`,
  `LevelSelectController`, `OptionsController`, `HowToPlayController` and
  `EndScreenController` extend it."
- "`MasterController` loads scenes and plays the global button click sound.
  `OptionsController` connects the sliders to `SoundEffect` and `PhysicsEngine`."
- "`GameController` turns mouse events into a shot: press starts aiming, drag
  updates the trajectory preview and power, release launches the ball. It then
  steps the physics engine and checks for water and the cup."
- "Styling is in `styles.css`, using the Outfit font. I also built
  `PlayerDataManager`, which saves best scores to `saves.csv`, and the Lombok
  clean-up of `LevelLoader`."
- *(Show: Diagram B, controllers. Javadoc: `BaseController`, `GameController`.)*

### Liam — level loading and the MVC refactor (`swingarc.level`, `swingarc.environment`, about 80 s)

- "`Level`, `TerrainSegment`, `TerrainType` and `Obstacle` in
  `swingarc.environment` are the model. A hole is described in `hole1.json` to
  `hole9.json` and loaded with Gson."
- "`LevelLoader` is the controller for an active hole. It loads the JSON, keeps
  the session state (strokes, total score, ball position, pause flag) and routes
  canvas input to `GameController`."
- "`LevelView` is the view. Its `render(...)` method draws terrain, obstacles, the
  cup, ball, trajectory, HUD and pause overlay from the values it is given, and
  it keeps no game state. Splitting the original `LevelLoader` into these two
  classes is what gave us a clean MVC separation."
- "`ScorecardData` collects the nine-hole scores for the end screen."
- "I also built the in-game HUD, the power gauge, the pause menu (button or ESC key)
  and the background music."
- "Everything is documented with Javadoc, which I'll show now."
- *(Show: Diagram A / B, then the Javadoc package list.)*

### Javadoc (Liam, 30 s)

Open `target/site/apidocs/index.html`. Say: "This is the Javadoc generated by
`mvn javadoc:javadoc`. It covers every class in all four packages. For example,
here is `LevelLoader`, with its description, fields and method documentation."
Click one class page, then go back.

### Close (Kian, 15 s)

"The project builds with Maven and has 47 passing JUnit tests. Thank you, we're
happy to answer questions."

---

## Likely questions

- **Why Lombok?** It removes boilerplate getters and setters from `LevelLoader` and
  `PlayerDataManager`.
- **Where are scores stored?** In `saves.csv` under a `.swingarc` folder in the
  user's home directory. `PlayerDataManager` only overwrites a score when the new
  one is better.
- **How is MVC kept separate?** The model and physics classes have no JavaFX code,
  `LevelView` only draws, and the controllers handle input.
- **How do you test it?** JUnit 5 tests for the physics, collisions, environment
  classes, vectors and `LevelLoader`.
