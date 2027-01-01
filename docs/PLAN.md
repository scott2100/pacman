# Pac-Man — Plan

**Goal:** a small, clean, tested Pac-Man that looks like the real thing. Swing stays, no rewrites.

**Status (2027-01-01, `main` at `b1cc64c`):** Pac-Man moves, turns, reverses, stops at walls and wraps through the
tunnel. The level loads from a text file and the walls draw as joined outlines. Nothing can be eaten yet.

My notes: [`LEARNING.md`](LEARNING.md). Reviewer's memory: [`REVIEW-LOG.md`](REVIEW-LOG.md). History lives in git, not here.

---

## Next up

Top to bottom, one branch each.

### 1. Ghost door (~1 h)
- [ ] Bug: Pac-Man can walk through the ghost door into the ghost house. Failing test first.
      *Hint:* which question does `move()` ask about the tile ahead, and what's the answer for `-`? Will a ghost need
      the same answer?
- [ ] Draw the door (nothing draws `GHOST_DOOR` today).
- [ ] While in `paintComponent`: remove the four unused `wallLeft/Right/Up/Down` variables.

### 2. Pac-Man comes alive (~2–3 h)
- [ ] Measure first: tick intervals with `System.nanoTime()` (min/avg/max over ~100 ticks), ticks vs paints per second.
      Write the numbers down; step 4 is judged against them.
- [ ] An animation clock on the view side, separate from game ticks.
- [ ] A chomping arc (`fillArc`) facing his direction. The mouth freezes when he's stopped.
- [ ] Energizers blink. Anti-aliasing on.
- *Questions:* should the mouth move with *time* or *distance*? Who owns the mouth angle, and what would change if
  there were a second renderer?

### 3. Dots, score, win (~2 h)
- [ ] `Maze` copies the grid it's given, so eating dots can't change the level template.
- [ ] A `Game` class owns `Maze`, `PacMan`, score and state, with one `update()`. The panel only draws and forwards
      input; its `tick()` keeps the thread assert and calls `game.update()`.
- [ ] Dots eaten, score shown, win when none are left.
- Tests: a dot adds score; the last dot wins.

### 4. Smooth motion (~3–4 h)
Before ghosts, so everything that moves is built on the right clock.
- [ ] Fixed timestep: the simulation advances in fixed steps of real elapsed time.
- [ ] Speed in px per second, not px per tick.
- [ ] Render interpolation between the previous and current position. Re-measure against step 2.
- *Questions:* what must `move()` remember that it doesn't today? What goes wrong when interpolating from col 27 to
  col 0?

### 5. One ghost (bigger)
- [ ] Extract grid movement into its own class, used by Pac-Man and the ghost (composition, not inheritance).
      *Hint:* the loop body in `move()` is "take one pixel step". Name it.
- [ ] At each junction the ghost takes the exit closest to its target, and never reverses.
- [ ] Touching a ghost loses.

---

## After that

**Four ghosts.** One targeting strategy each: Blinky (Pac-Man's tile), Pinky (4 ahead), Inky (uses Blinky), Clyde
(chase, then retreat when close). Scatter/chase timer with a reverse on mode change; energizers and frightened mode;
eyes return home; simple ghost-house release. Body wiggle, eyes that look ahead, a white flash before frightened ends.
*Question:* whose clock decides when the flash starts?

**Lives and game states.** READY → PLAYING → DYING → LEVEL_COMPLETE → GAME_OVER. Lives, restart, pause, faster next
level, ghost score chain (200/400/800/1600), death animation, READY! text, score pop-ups.
*Question:* how does the state machine know the death animation is done without the model knowing about Swing?

**Polish.** HUD font, window scaling, sound, README screenshot.

---

## Known weak points

Fix each one when you're next in that code, unless it says otherwise.

| Problem | Where | Hint | When |
|---|---|---|---|
| Tile size is owned by two classes. | `PacMan`, `PacManPanel` | If a ghost were a different size, which tile size is right? | Before step 5 |
| Start position is hard-coded in the panel. | `PacManPanel` | Is "Pac-Man starts here" a tile, or something else the level knows? | Before step 5 |
| A new image is created every frame, and the walls never change. | `PacManPanel` | What does `setDoubleBuffered` already do? What could be drawn once and reused? | Step 2 |
| `public static` fields; the maze loads in a static initializer. | `PacManPanel` | What does a bad level file look like when it fails there? | Step 3 |
| Only `isWall` wraps; the other `isX` methods crash off the grid. | `Maze` | What could sit behind every `isX`? | When a caller needs it |
| One `isX` per tile type. | `Maze` | What would a caller ask to learn "what's here?" for any type? | Step 3 |
| `Tile`'s constructor throws its character away; the switch is the real list. | `Tile` | One source of truth. | When next in `Tile` |
| Vertical wrapping is untested: deleting it still passes every test. | `PacManTest` | What maze shape would turn that red? | When next touching tests |
| Arrow keys use `KeyListener`. | `PacManPanel` | Key Bindings; what should they hand to the model? | With pause/restart |
| Bad level files: a short row becomes an invisible walkable hole; other errors don't say where. | `Maze` | Trace `"#."` as the middle row. | **Parked:** only I write levels. Pick up if a strange hole appears, or at level 2. |
| README is out of date (pills, 400×400 window, hard-coded maze, second thread). | `README.md` | | Any quiet moment |

Housekeeping: delete the merged branches still on the remote list (`git fetch --prune` first) and the throwaway local
branch (`git branch -D fix/tunnel-wrap`).

---

## Principles

1. Fix before feature.
2. One source of truth: every fact is stored once, in one form.
3. The model (`PacMan`, `Maze`, `Direction`, `Tile`) never imports Swing or AWT.
4. The model decides what happens; the view decides how it looks.
5. Levels and tuning numbers are data, not code.
6. Conditions read like sentences. Arguments are always `(row, col)`.
7. Every bug gets a failing test first. Test rules, not pixels.
8. One branch, one idea. Branch before editing. `main` stays green.

---

## Decisions

| Topic | Decision |
|---|---|
| Build | Java 21, Gradle wrapper, JUnit 5; GitHub Actions build is a required check on `main` |
| Loop | `javax.swing.Timer` at 16 ms, everything on Swing's event thread. Chosen over a game thread + `BufferStrategy` as the simplest correct option |
| Thread guard | `assert` at the top of `PacManPanel.tick()`; `./gradlew run` turns it on with `-ea` (IntelliJ needs `-ea` in its own run configuration) |
| Maze | Private `Tile[][]` behind query methods, built by `Maze.mazeFrom(String...)`; tests build their own |
| Levels | Text files in `src/main/resources/levels/`, read from the classpath. `#` wall, `.` dot, `o` energizer, space empty, `-` ghost door. Spawn points undecided |
| Walls | Each wall tile draws a line only on the sides that border an open tile |
| Movement | Whole-pixel sub-stepping until step 4 |
| Names | Arcade terms: `DOT`, `ENERGIZER` |
| Art | Own drawings only, no lifted sprites |

**Not doing:** other toolkits, multiplayer, map editor, coverage chasing, pixel-perfect authenticity, optimising before
measuring.
