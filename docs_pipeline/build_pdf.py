"""Builds SwingArc_Project_Documentation.pdf (User's Guide, Design Overview,
Challenges / Solutions / Lessons Learned).

Run from inside docs_pipeline/:   python build_pdf.py
Needs: reportlab, pillow. Run make_diagrams.py first if the diagrams changed.
"""
import os
from reportlab.lib import colors
from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import inch
from reportlab.platypus import (Image, KeepTogether, ListFlowable, ListItem, PageBreak, Paragraph,
                                SimpleDocTemplate, Spacer, Table, TableStyle)
from PIL import Image as PILImage

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "SwingArc_Project_Documentation.pdf")
GIT = "https://github.com/liamb2535004/SwingArc"
TRELLO = "https://trello.com/b/vIRhXr9u/swingarc"
NAVY = colors.HexColor("#1F2A44")

ss = getSampleStyleSheet()
body = ParagraphStyle("body", parent=ss["BodyText"], fontSize=10.5, leading=14.5, spaceAfter=6)
small = ParagraphStyle("small", parent=body, fontSize=9, leading=11.5, spaceAfter=0)
h1 = ParagraphStyle("h1", parent=ss["Heading1"], fontSize=21, leading=26, textColor=NAVY, spaceBefore=4, spaceAfter=8)
h2 = ParagraphStyle("h2", parent=ss["Heading2"], fontSize=14.5, leading=18, textColor=NAVY, spaceBefore=12, spaceAfter=5)
h3 = ParagraphStyle("h3", parent=ss["Heading3"], fontSize=11.5, leading=14, textColor=colors.HexColor("#2E3744"), spaceBefore=8, spaceAfter=3)
cap = ParagraphStyle("cap", parent=body, fontSize=9, leading=11.5, textColor=colors.HexColor("#444444"), alignment=1, spaceAfter=10)
title = ParagraphStyle("title", parent=h1, fontSize=30, leading=36, alignment=1, spaceBefore=120)
center = ParagraphStyle("center", parent=body, alignment=1, fontSize=12, leading=17)


def P(text, style=body):
    return Paragraph(text, style)


def bullets(items):
    return ListFlowable([ListItem(P(t), leftIndent=14) for t in items], bulletType="bullet", start="•", leftIndent=14)


def steps(items):
    return ListFlowable([ListItem(P(t), leftIndent=18) for t in items], bulletType="1", leftIndent=18)


def img(name, width=6.3 * inch, caption=None, folder=""):
    path = os.path.join(HERE, folder, name)
    w, h = PILImage.open(path).size
    out = [Image(path, width=width, height=width * h / w)]
    if caption:
        out.append(P(caption, cap))
    return KeepTogether(out)


def table(rows, widths, header=True):
    data = [[P(c, small) for c in r] for r in rows]
    t = Table(data, colWidths=widths, repeatRows=1 if header else 0)
    style = [("GRID", (0, 0), (-1, -1), 0.5, colors.HexColor("#9AA5B1")), ("VALIGN", (0, 0), (-1, -1), "TOP"),
             ("TOPPADDING", (0, 0), (-1, -1), 4), ("BOTTOMPADDING", (0, 0), (-1, -1), 4)]
    if header:
        style.append(("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#E5E9F0")))
    t.setStyle(TableStyle(style))
    return t


def code(t):
    return f'<font name="Courier" size="9.5">{t}</font>'


S = []

# ------------------------------------------------------------------ title page
S += [P("SwingArc", title), P("Project Documentation", ParagraphStyle("sub", parent=center, fontSize=18, leading=24)),
      Spacer(1, 24),
      P("Program Development in a Graphical Environment · Fall 2026<br/>Prof. Nagat Drawel · Vanier College", center),
      Spacer(1, 14), P("Kian Dehghani · Yoonchan Rhie · Liam Bohdjalian", center), Spacer(1, 24),
      P(f'Git repository: <link href="{GIT}" color="#1155CC">{GIT}</link><br/>'
        f'Trello board: <link href="{TRELLO}" color="#1155CC">{TRELLO}</link>', center),
      Spacer(1, 30),
      P("Contents: 1. User's Guide · 2. Design Overview · 3. Challenges, Solutions and Lessons Learned", center),
      PageBreak()]

# ------------------------------------------------------------------ 1. user's guide
S += [P("1. User's Guide", h1), P("1.1 What SwingArc is", h2),
      P("SwingArc is a 2D golf game seen from the side, like a cross-section of the course. You pull the ball back with the "
        "mouse and let go. The direction and length of the pull decide where the ball goes and how hard it is hit. "
        "There are nine holes, and the goal on each one is to sink the ball in as few strokes as possible. Sand slows the "
        "ball down, water costs you a stroke, walls bounce it, and on most holes the wind pushes it while it is in the air. "
        "After every hole the game shows a scorecard, and it remembers your best score on each hole between sessions."),
      P("1.2 How to run it", h2),
      P("You need a JDK (version 17 or newer) and Maven. JavaFX and the other libraries are downloaded by Maven the first time."),
      steps([f"Clone the project: {code('git clone ' + GIT)} and open the folder in a terminal.",
             f"Start the game with {code('mvn javafx:run')}. You can also open the project in NetBeans or IntelliJ and run the class {code('swingarc.App')}.",
             f"To run the tests, use {code('mvn clean test')}. All 48 tests should pass.",
             f"To build the Javadoc pages, use {code('mvn javadoc:javadoc')}. Open {code('target/site/apidocs/index.html')} in a browser."]),
      P("1.3 Playing the game, step by step", h2),
      P("<b>Main menu.</b> The game opens on the main menu. <i>PLAY – Level 1</i> starts the course, <i>LEVEL SELECT</i> lets you "
        "pick any hole, <i>OPTIONS</i> opens the settings, and <i>QUIT</i> closes the game. Background music starts "
        "automatically and every button makes a click sound."),
      img("screenshot_main_menu.png", 5.6 * inch, "Figure 1 — Main menu"),
      P("<b>Level select.</b> The nine thumbnails show each hole. Click one to start on that hole."),
      img(os.path.join("screens", "scr_level_select.png"), 5.4 * inch, "Figure 2 — Level select"),
      P("<b>Playing a hole.</b> The top bar shows the hole number, the par, your strokes, the wind and your score so far "
        "(strokes minus par, added up over the holes you have finished). The red flag marks the cup."),
      steps(["Make sure the ball is not moving, then press the mouse button anywhere below the top bar and hold it.",
             "Drag <i>away</i> from where you want the ball to go. A dashed arc previews the flight and the power gauge at the "
             "bottom fills up. The longer the drag, the more power, up to a maximum.",
             "Let go of the mouse button to hit the ball. Very short drags are ignored, so a stray click does not cost a stroke.",
             "Wait for the ball to stop, then line up the next shot. Check the wind in the top bar: it pushes the ball while it is "
             "in the air.",
             "The hole ends when the ball drops into the cup. If it is going too fast it rolls past instead of dropping in."]),
      img("screenshot_gameplay.png", 6.3 * inch, "Figure 3 — A hole in progress: HUD, trajectory preview, power gauge, sand and water"),
      P("<b>Terrain.</b> Fairway lets the ball roll freely. Rough slows it more. Sand slows it a lot and barely lets it bounce. "
        "If the ball lands in water, it is put back where you last hit it from and you get a one-stroke penalty. Walls bounce "
        "the ball back."),
      P("<b>Pausing.</b> Click the pause button in the top-right corner or press the <b>ESC</b> key. The ball freezes and a menu "
        "offers <i>HOW TO PLAY</i>, <i>RESUME</i> and <i>RETURN TO MENU</i>. Press ESC again or click Resume to carry on. "
        "If you pause in the middle of a drag, the shot is cancelled and costs nothing."),
      img(os.path.join("screens", "scr_pause.png"), 5.4 * inch, "Figure 4 — Pause menu"),
      P("<b>Scorecard.</b> After each hole the scorecard shows par and your strokes for all nine holes. The <i>BEST</i> row is "
        "your best result on each hole from all earlier rounds. <i>Next hole</i> continues the course and <i>Return to menu</i> "
        "ends the round. After hole 9 the card starts a fresh round from hole 1."),
      img(os.path.join("screens", "scr_end_screen.png"), 5.4 * inch,
          "Figure 5 — Scorecard (this screenshot uses sample scores, not a real round)"),
      P("<b>Options.</b> The volume slider changes the music and sound effects. The power multiplier changes how hard shots "
        "launch, and the gravity multiplier changes how fast the ball falls. Both start at 1.0x and apply to every hole until you "
        "change them."),
      img(os.path.join("screens", "scr_options.png"), 5.4 * inch, "Figure 6 — Options"),
      P("<b>How to play.</b> The pause menu and the main menu both lead to a short help screen that repeats the controls and "
        "describes each terrain type."),
      P("1.4 Troubleshooting", h2),
      table([["Problem", "What to do"],
             ["The build fails with “cannot find symbol” on methods like <i>getStrokes()</i> or <i>setBallPos()</i>.",
              "The project uses Lombok to generate getters and setters. On JDK 23 and newer, Lombok has to be listed as an "
              "annotation processor, which <i>pom.xml</i> now does. Pull the latest <i>main</i>, or run with JDK 17 to 21."],
             ["The console prints warnings about “restricted methods” or a JavaFX API version mismatch (26 vs 21).",
              "These are harmless. The game runs normally."],
             ["The Javadoc folder is missing.", f"Run {code('mvn javadoc:javadoc')} again. {code('mvn clean')} deletes the "
              f"{code('target')} folder, including the Javadoc."],
             ["The ball does not move when I drag.",
              "The ball must be stopped, the game must not be paused, and the press has to start below the top bar. Drags that "
              "are too short count as accidental clicks."],
             ["There is no sound.", "Check the volume slider in Options and your system volume. The music is a looping file "
              "that starts when the game opens."],
             ["The scorecard shows scores I did not play.",
              "Best scores are saved in a file named <i>saves.csv</i> in the <i>.swingarc</i> folder inside your user folder. "
              "Some of the unit tests also write to that file. Delete it to start from a clean slate. The game recreates it."],
             ["The ball keeps landing in water.", "Lower the power multiplier in Options or aim for a shorter first shot. "
              "A water landing puts the ball back at the spot of your last shot."]],
            [2.5 * inch, 4.2 * inch]),
      PageBreak()]

# ------------------------------------------------------------------ 2. design overview
S += [P("2. Design Overview", h1),
      P("This part is for a programmer who needs to change or extend SwingArc.", body),
      P("2.1 Architecture", h2),
      P("The project follows Model–View–Controller. The <b>model</b> holds the game data and rules: the course "
        "(<i>swingarc.environment</i>), the ball and physics (<i>swingarc.physics</i>) and the scores (<i>ScorecardData</i>, "
        "<i>PlayerDataManager</i>). None of these classes use JavaFX. The <b>views</b> are the FXML screens in "
        "<i>src/main/resources/scenes</i>, styled by <i>styles.css</i>, plus <i>LevelView</i>, which draws a hole on a canvas. "
        "The <b>controllers</b> in <i>swingarc.controllers</i> react to the mouse and buttons and update the model."),
      P("A hole is played like this. <i>LevelLoader</i> reads <i>holeN.json</i> with Gson into a <i>Level</i> and keeps the session "
        "state. <i>GameController</i> turns mouse events into a launch velocity and runs a 60 FPS <i>Timeline</i>. On each tick it "
        "calls <i>PhysicsEngine.update</i>, which moves the <i>Ball</i> and asks <i>CollisionDetector</i> to resolve hits with the "
        "terrain and obstacles. Then <i>LevelLoader.render()</i> hands the current state to <i>LevelView</i>, which redraws the "
        "canvas. When the ball drops into the cup, the result goes to <i>ScorecardData</i> and <i>PlayerDataManager</i> and the "
        "scorecard screen opens."),
      P("2.2 Class diagrams", h2),
      P("Diagram A covers the model: the course data, the ball, the physics and the scoring. Diagram B covers the controllers "
        "and the hole view. Neither shows getters and setters for every field."),
      img("diagramA_final.png", 6.7 * inch, "Diagram A — model, physics and scoring"),
      img("diagramB_final.png", 6.7 * inch, "Diagram B — controllers and the hole view"),
      P("2.3 Classes and their roles", h2)]

rows = [["Class", "Package", "Role"],
        ["App", "swingarc", "JavaFX entry point. Creates the <i>MasterController</i>, starts the background music and opens the main menu."],
        ["SoundEffect", "swingarc", "Wraps a JavaFX <i>MediaPlayer</i>. Plays short effects, loops the music, and holds one shared master volume."],
        ["PlayerDataManager", "swingarc", "Singleton that stores the best score for each hole in <i>saves.csv</i> in the user's <i>.swingarc</i> folder. Only a better score replaces an old one."],
        ["MasterController", "controllers", "Loads each FXML scene into the window, hands itself to the new controller, and adds the click sound to every button."],
        ["BaseController", "controllers", "Abstract parent of the screen controllers. Keeps the reference to <i>MasterController</i>."],
        ["MainMenuController", "controllers", "Handles Play, Level Select, Options and Quit on the main menu."],
        ["LevelSelectController", "controllers", "Draws the nine hole thumbnails and starts the chosen hole."],
        ["OptionsController", "controllers", "Connects the volume, power and gravity sliders to <i>SoundEffect</i> and <i>PhysicsEngine</i>."],
        ["HowToPlayController", "controllers", "Help screen. Returns to the game or to the menu."],
        ["EndScreenController", "controllers", "Shows the scorecard after a hole and moves on to the next hole or back to the menu."],
        ["GameController", "controllers", "Turns press, drag and release into an aimed shot, previews the trajectory, runs the physics timeline, and handles water hazards and finishing a hole."],
        ["Level", "environment", "Data for one hole: number, par, name, wind, tee, cup, terrain segments, obstacles and course width. Filled from JSON."],
        ["TerrainSegment", "environment", "One straight piece of ground, with a start point, an end point and a terrain type."],
        ["TerrainType", "environment", "Enum of FAIRWAY, ROUGH, SAND, WATER and WALL, each with a friction and a bounce value."],
        ["Obstacle", "environment", "A shape on the course (box or polygon) with its own friction and bounce."],
        ["Vector2D", "environment", "Small 2D vector class with add, subtract, scale, magnitude and copy, used everywhere in the physics."],
        ["LevelLoader", "level", "Controller of the hole scene. Loads hole JSON with Gson, keeps strokes, score, ball position and pause state, and routes canvas input."],
        ["LevelView", "level", "The view for a hole. Draws terrain, obstacles, cup, ball, trajectory, HUD, power gauge and pause menu. Holds no game state."],
        ["ScorecardData", "level", "Static store of par and strokes for the nine holes, with totals and the score relative to par."],
        ["Ball", "physics", "State of the ball: position, velocity, radius and flags for moving, on the ground and in the water."],
        ["PhysicsEngine", "physics", "Fixed-step simulation. Applies gravity, wind and surface friction, launches the ball, and owns the power and gravity multipliers."],
        ["CollisionDetector", "physics", "Resolves collisions with terrain, sand, water and walls, and tells whether the ball is in the cup."],
        ["module-info", "(root)", "Declares the Java module, the JavaFX, Gson and Lombok dependencies and which packages are open to FXML."]]
S += [table(rows, [1.5 * inch, 1.0 * inch, 4.2 * inch]),
      P("2.4 Other parts of the project", h2),
      bullets([f"<b>Hole files:</b> {code('src/main/resources/levels/hole1.json')} to {code('hole9.json')} describe the terrain, hazards, tee, cup and wind of each hole. A new hole needs only a new file and a matching thumbnail in {code('images/')}.",
               f"<b>Tests:</b> JUnit 5 tests in {code('src/test/java')} cover the ball, the physics engine, collisions, vectors, the environment classes and the level loader.",
               f"<b>Build:</b> {code('pom.xml')} configures JavaFX 21, Gson, Lombok, JUnit 5 and the compiler at language level 16."]),
      PageBreak()]

# ------------------------------------------------------------------ 3. challenges
S += [P("3. Challenges, Solutions and Lessons Learned", h1),
      P("3.1 Challenges and how we solved them", h2),
      P("<b>Getting the project to build and run.</b> The first weeks went into setup problems. Packages were nested one folder "
        "too deep, a scene file had the wrong name and path, the CSS path was broken, and fonts did not load. In November the "
        "build failed because a module was not declared. We fixed each one in turn (the module fix went in as pull request #11) "
        "and added a Trello card to make everyone's Java, JavaFX and Maven versions match <i>pom.xml</i>."),
      P("<b>Merging three people's work.</b> We each built our part on a separate branch, and the branches touched shared files "
        "such as the controllers and the module descriptor. We had several merge conflicts. We moved to small feature branches "
        "and pull requests, and we kept a Trello card for merging pull requests and resolving conflicts."),
      P("<b>Making the ball behave.</b> The physics has to look right at every frame. We use a fixed 1/60-second step so the "
        "result does not depend on the frame rate. The cup only captures a ball that is slow enough, so a fast shot rolls past instead of "
        "teleporting in. Collisions with obstacles gave wrong results until a fix on 6 December. Water needed its own rule: "
        "the ball waits briefly and then returns to the spot of the last shot with a penalty stroke."),
      P("<b>One class doing too much.</b> <i>LevelLoader</i> started as a loader for hole data and ended up handling input, state "
        "and drawing. The course asks for a clean MVC design, so on 6 December we moved all drawing into <i>LevelView</i>. "
        "That also made the controller code shorter."),
      P("<b>Testing.</b> Early on, the test files sat in a package that stopped us running all the tests at once. We moved them "
        "and fixed the code they showed was broken. Late in the project we found that some tests write to the real "
        "<i>saves.csv</i> in the user's folder, so running the tests can change the saved best scores."),
      P("<b>Interface details.</b> The sliders in Options jittered when the text beside them changed, and the Play button had "
        "formatting errors. We fixed both in late November."),
      P("<b>A newer JDK broke the build.</b> On JDK 23 and later the compiler no longer finds Lombok by itself, so the generated "
        "getters and setters were missing and nothing compiled. Javadoc also failed on the same setup. We listed Lombok as an "
        "annotation processor in <i>pom.xml</i>, matched the source level, and fixed one invalid Javadoc tag."),
      P("3.2 Lessons learned", h2),
      bullets(["<b>Set up the build first.</b> Most of our early time went to paths, modules and versions. Agreeing on one setup "
               "on day one would have saved days.",
               "<b>Keep branches small.</b> Short branches and pull requests meant fewer conflicts, and having a teammate read "
               "each change caught mistakes before they reached <i>main</i>.",
               "<b>Separate the model from the screen early.</b> Because the physics classes know nothing about JavaFX, we could "
               "unit test them quickly. The class that mixed everything together was the hardest one to change.",
               "<b>Test on more than one setup.</b> The JDK problem only showed up on a newer Java version, and the tests that "
               "touch a real file only caused trouble once someone else ran them.",
               "<b>Use the board.</b> Cards with owners and checklists made it clear who was doing what, and moving them to "
               "Done made progress easy to see.",
               "<b>Start documentation and Javadoc earlier.</b> Writing it at the end was harder than writing it as each class was finished."]),
      ]


def footer(c, d):
    c.saveState()
    c.setFont("Helvetica", 8)
    c.setFillColor(colors.grey)
    c.drawString(0.8 * inch, 0.5 * inch, "SwingArc — Project Documentation")
    c.drawRightString(letter[0] - 0.8 * inch, 0.5 * inch, f"Page {d.page}")
    c.restoreState()


SimpleDocTemplate(OUT, pagesize=letter, leftMargin=0.8 * inch, rightMargin=0.8 * inch, topMargin=0.8 * inch,
                  bottomMargin=0.8 * inch, title="SwingArc — Project Documentation",
                  author="Kian Dehghani, Yoonchan Rhie, Liam Bohdjalian").build(S, onFirstPage=footer, onLaterPages=footer)
print("wrote", OUT)
