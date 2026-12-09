"""Draws the two UML-style class diagrams used in the project documentation.

Run from inside docs_pipeline/:  python make_diagrams.py
Needs: matplotlib. Writes diagramA_final.png and diagramB_final.png next to this file.
"""
import os
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import Rectangle, Polygon

HERE = os.path.dirname(os.path.abspath(__file__))
LINE_H = 1.9      # height of one text line, in diagram units
HEAD_H = 3.4      # height of the title strip
PAD = 1.0
CHAR_W = 0.78     # approximate width of one character

COLORS = {"class": "#EAF1FB", "abstract": "#FFF4D6", "enum": "#EDEDED", "util": "#E8F5E9"}


class Box:
    def __init__(self, name, x, y, attrs=(), methods=(), kind="class", stereotype=None):
        self.name, self.x, self.y = name, x, y
        self.attrs, self.methods, self.kind = list(attrs), list(methods), kind
        self.stereotype = stereotype
        body = self.attrs + self.methods
        self.w = max([len(t) * 0.88 for t in body] + [len(name) * 1.15, 14]) + 2 * PAD
        head = HEAD_H + (LINE_H * 0.8 if stereotype else 0)
        self.head = head
        self.h = head + LINE_H * len(self.attrs) + LINE_H * len(self.methods) + 2 * PAD
        if not self.attrs:
            self.h += 0
    @property
    def cx(self): return self.x + self.w / 2
    @property
    def cy(self): return self.y + self.h / 2

    def draw(self, ax):
        ax.add_patch(Rectangle((self.x, self.y), self.w, self.h, fc=COLORS[self.kind], ec="#33415C", lw=1.4, zorder=3))
        top = self.y + self.h
        ty = top - PAD - 0.4
        if self.stereotype:
            ax.text(self.cx, ty, f"«{self.stereotype}»", ha="center", va="top", fontsize=7.5, style="italic", zorder=4)
            ty -= LINE_H * 0.8
        ax.text(self.cx, ty, self.name, ha="center", va="top", fontsize=10.5, weight="bold", zorder=4,
                style="italic" if self.kind == "abstract" else "normal")
        line_y = top - self.head
        ax.plot([self.x, self.x + self.w], [line_y, line_y], color="#33415C", lw=1, zorder=4)
        y = line_y - PAD * 0.6
        for a in self.attrs:
            ax.text(self.x + PAD, y, a, ha="left", va="top", fontsize=8, family="monospace", zorder=4)
            y -= LINE_H
        if self.methods:
            sep = y + LINE_H * 0.15
            ax.plot([self.x, self.x + self.w], [sep, sep], color="#33415C", lw=1, zorder=4)
            y -= PAD * 0.3
            for m in self.methods:
                ax.text(self.x + PAD, y, m, ha="left", va="top", fontsize=8, family="monospace", zorder=4)
                y -= LINE_H

    def edge(self, tx, ty):
        """Point where the line from the box centre to (tx, ty) leaves the box."""
        dx, dy = tx - self.cx, ty - self.cy
        if dx == 0 and dy == 0:
            return self.cx, self.cy
        sx = (self.w / 2) / abs(dx) if dx else float("inf")
        sy = (self.h / 2) / abs(dy) if dy else float("inf")
        s = min(sx, sy)
        return self.cx + dx * s, self.cy + dy * s


def arrow(ax, a, b, kind="assoc", label=None, label_off=(0, 0)):
    x1, y1 = a.edge(b.cx, b.cy)
    x2, y2 = b.edge(a.cx, a.cy)
    style = "--" if kind == "dep" else "-"
    ax.plot([x1, x2], [y1, y2], style, color="#33415C", lw=1.3, zorder=2)
    import math
    ang = math.atan2(y2 - y1, x2 - x1)
    L, W = 1.9, 0.9
    bx, by = x2 - L * math.cos(ang), y2 - L * math.sin(ang)
    px, py = -math.sin(ang) * W, math.cos(ang) * W
    if kind == "inherit":
        ax.add_patch(Polygon([(x2, y2), (bx + px, by + py), (bx - px, by - py)], fc="white", ec="#33415C", lw=1.3, zorder=5))
    else:
        ax.plot([bx + px, x2, bx - px], [by + py, y2, by - py], color="#33415C", lw=1.3, zorder=5)
    if label:
        ax.text((x1 + x2) / 2 + label_off[0], (y1 + y2) / 2 + label_off[1], label, fontsize=7.5, ha="center",
                va="center", color="#7A1F1F", zorder=6,
                bbox=dict(fc="white", ec="none", pad=0.6, alpha=0.9))


def render(boxes, edges, title, subtitle, size, out):
    fig, ax = plt.subplots(figsize=size)
    for b in boxes.values():
        b.draw(ax)
    for e in edges:
        arrow(ax, boxes[e[0]], boxes[e[1]], *e[2:])
    xs = [b.x for b in boxes.values()] + [b.x + b.w for b in boxes.values()]
    ys = [b.y for b in boxes.values()] + [b.y + b.h for b in boxes.values()]
    ax.set_xlim(min(xs) - 3, max(xs) + 3)
    ax.set_ylim(min(ys) - 6, max(ys) + 9)
    ax.set_aspect("equal"); ax.axis("off")
    ax.text((min(xs) + max(xs)) / 2, max(ys) + 6.5, title, ha="center", fontsize=15, weight="bold")
    ax.text((min(xs) + max(xs)) / 2, max(ys) + 3.6, subtitle, ha="center", fontsize=9, color="#444444")
    ax.text(min(xs), min(ys) - 3.5,
            "solid arrow: has / uses a field      dashed arrow: depends on      hollow triangle: extends",
            fontsize=8, color="#444444")
    fig.savefig(os.path.join(HERE, out), dpi=170, bbox_inches="tight", facecolor="white")
    plt.close(fig)


def diagram_a():
    B = {
        "Level": Box("Level", 0, 52, ["holeNumber, par, name", "wind, courseWidth", "teePosition, cupPosition", "terrain, obstacles"],
                     ["getTerrain()", "getObstacles()", "getCupPosition()"]),
        "TerrainSegment": Box("TerrainSegment", 50, 70, ["start, end", "type"], ["getStart()", "getEnd()", "getType()"]),
        "TerrainType": Box("TerrainType", 50, 40, ["FAIRWAY, ROUGH, SAND", "WATER, WALL", "friction, bounce"], ["getFriction()", "getBounce()"], "enum", "enumeration"),
        "Obstacle": Box("Obstacle", 0, 22, ["type, vertices", "x, y, width, height", "friction, bounce"], ["getVertices()", "getFriction()"]),
        "Vector2D": Box("Vector2D", 100, 70, ["x, y"], ["add(other)", "subtract(other)", "multiply(k)", "magnitude()", "copy()"]),
        "Ball": Box("Ball", 100, 38, ["position, velocity, radius", "moving, grounded, inWater", "surfaceFriction"], ["launch(vx, vy)", "stop()", "isMoving()"]),
        "PhysicsEngine": Box("PhysicsEngine", 50, 8, ["GRAVITY = 980", "powerMultiplier (static)", "gravityMultiplier (static)"], ["update(ball, dt, level)", "launch(ball, velocity)"]),
        "CollisionDetector": Box("CollisionDetector", 100, 8, [], ["resolve(ball, terrain, obstacles)", "isInCup(ball, cup, radius)", "findSegmentAtX(terrain, x)"]),
        "ScorecardData": Box("ScorecardData", 0, -14, [], ["recordHole(hole, par, strokes)", "getTotalScore()", "reset()", "loadFromSave()"], "util", "static utility"),
        "PlayerDataManager": Box("PlayerDataManager", 50, -14, ["saves.csv in ~/.swingarc"], ["getInstance()", "saveHoleScore(hole, score)"], "util", "singleton"),
    }
    E = [("Level", "TerrainSegment", "assoc", "terrain 1..*", (0, 1.2)), ("Level", "Obstacle", "assoc", "obstacles 0..*", (-4, 0)),
         ("TerrainSegment", "TerrainType", "assoc"), ("TerrainSegment", "Vector2D", "assoc"),
         ("Ball", "Vector2D", "assoc"),
         ("PhysicsEngine", "CollisionDetector", "assoc", "owns", (0, 1.2)),
         ("PhysicsEngine", "Ball", "dep"), ("PhysicsEngine", "Level", "dep"),
         ("CollisionDetector", "Ball", "dep"), ("ScorecardData", "PlayerDataManager", "dep", "saves best", (0, 1.2))]
    render(B, E, "SwingArc — Diagram A: model, physics and scoring",
           "packages swingarc.environment, swingarc.physics, swingarc.level (ScorecardData) and swingarc (PlayerDataManager)",
           (13, 11), "diagramA_final.png")


def layout_row(boxes, names, y, x0=0, gap=5):
    x = x0
    for n in names:
        boxes[n].x, boxes[n].y = x, y
        x += boxes[n].w + gap
    return x - gap


def diagram_b():
    B = {
        "App": Box("App", 0, 70, [], ["start(stage)", "stop()"]),
        "MasterController": Box("MasterController", 0, 70, ["stage", "buttonClick"], ["loadScene(fxml, title)", "applyButtonSfx(root)"]),
        "SoundEffect": Box("SoundEffect", 0, 70, ["masterVolume (static)"], ["play()", "stop()", "startBackgroundMusic(path)", "setVolume(v)"]),
        "BaseController": Box("BaseController", 0, 46, ["masterController"], ["setMasterController(master)"], "abstract", "abstract"),
        "MainMenuController": Box("MainMenuController", 0, 22, [], ["switchToGame()", "switchToLevels()", "switchToOptions()", "quit()"]),
        "LevelSelectController": Box("LevelSelectController", 0, 22, [], ["initialize()"]),
        "OptionsController": Box("OptionsController", 0, 22, ["volumeSlider", "powerSlider", "gravitySlider"], ["initialize()"]),
        "HowToPlayController": Box("HowToPlayController", 0, 22, [], ["returnToMenu()", "returnToGame()"]),
        "EndScreenController": Box("EndScreenController", 0, 22, [], ["advanceHole()", "returnToMenu()"]),
        "LevelLoader": Box("LevelLoader", 0, 22, ["selectedHole, currentLevel", "ballPos, strokes, totalScore", "isPaused"],
                           ["loadLevel(n) (static)", "startHole(n)", "togglePause()", "render()"]),
        "GameController": Box("GameController", 0, -14, ["ball, physicsEngine", "physicsTimeline (60 FPS)", "isAiming, isTransitioning"],
                              ["onMousePressed/Dragged/Released()", "start(), stop()", "canPause(), cancelAim()"]),
        "LevelView": Box("LevelView", 0, -14, ["canvas (1920x1080)"], ["render(level, ball, dots, power,", "       strokes, score, paused,", "       cameraX)"]),
    }
    right = layout_row(B, ["MainMenuController", "LevelSelectController", "OptionsController",
                           "HowToPlayController", "EndScreenController", "LevelLoader"], 22)
    layout_row(B, ["App", "MasterController", "SoundEffect"], 70, 0, 28)
    B["BaseController"].x = right / 2 - B["BaseController"].w / 2
    B["MasterController"].x = B["BaseController"].x - 4
    B["SoundEffect"].x = right - B["SoundEffect"].w
    B["LevelView"].x = right - B["LevelView"].w
    B["GameController"].x = B["LevelView"].x - B["GameController"].w - 6
    E = [("App", "MasterController", "assoc", "creates", (0, 1.2)), ("MasterController", "SoundEffect", "assoc"),
         ("MasterController", "BaseController", "dep", "injects itself", (9, 1.2)),
         ("MainMenuController", "BaseController", "inherit"), ("LevelSelectController", "BaseController", "inherit"),
         ("OptionsController", "BaseController", "inherit"), ("HowToPlayController", "BaseController", "inherit"),
         ("EndScreenController", "BaseController", "inherit"), ("LevelLoader", "BaseController", "inherit"),
         ("LevelLoader", "GameController", "assoc", "owns", (4, 0)),
         ("LevelLoader", "LevelView", "assoc", "draws with", (7, 0)),
         ("OptionsController", "SoundEffect", "dep")]
    render(B, E, "SwingArc — Diagram B: controllers and the hole view",
           "packages swingarc.controllers and swingarc.level (see Diagram A for the model and physics classes)",
           (16, 11), "diagramB_final.png")


if __name__ == "__main__":
    diagram_a()
    diagram_b()
    print("diagrams written to", HERE)
