# Pac-Man — Development Plan

**Status (2026-12-30):** `main` at `512ec66`; #3 (maze drawing) started, uncommitted in `PacManPanel`: walls now draw
one line per open side and join up into corridors. Tunnel wrap (PR #9) and the `isWall` `floorMod` refactor (PR #10) are
merged, and the LEFT wrap test is back. Clean Gradle build, 12 of 12 test runs pass; the real level loads as 28×31 with
240 dots and 4 energizers. New finding: Pac-Man can walk through the ghost door (see weak points). **Next:** tidy,
branch and commit the walls (#3), then #2, harden the level loader.

**Goal:** turn a working maze-walker into a small, clean, tested Pac-Man that looks like the real thing, without a
rewrite. Swing stays.

My notes, open questions and reading: [`LEARNING.md`](LEARNING.md). Reviewer's session notes: [`REVIEW-LOG.md`](REVIEW-LOG.md).

---

## Next up (in order)

Ranked by how much each one gets you for the effort. Do them top to bottom, one branch each.

| # | Task | Size | Why now |
|---|---|---|---|
| 2 | **Harden the level loader.** Tests for the loader (28×31, 240 dots, 4 energizers) and for bad input; reject ragged rows, unknown characters and an empty maze with row, column and character. Then one private wrapped tile lookup behind every `isX` (only `isWall` wraps today). Test-first. | ~1–2 h | Leftovers from the level-file work, while it's fresh. A short row leaves `null` tiles that walk like floor; validate at the boundary once so the rest of the code can trust the grid. |
| 3 | **Draw a proper maze** (see Phase 3b). | ~2–3 h | The real maze is on screen as blocks. Pure view work, very visible payoff, and a nice algorithm. |
| 4 | **Pac-Man comes alive** (Phase A, first block): measure the tick, a chomping Pac-Man facing his direction, mouth frozen when stopped, energizers blinking. | ~2–3 h | Cheap, all view-side, and it sets up the animation clock every later animation hangs off. Measuring first tells you how much smoothing work Phase A2 needs. |
| 5 | **Dots, score, win.** | ~2 h | The point where it becomes a game. Needs the defensive copy (eating changes the grid). |
| 6 | **Smooth motion** (Phase A2): fixed timestep + render interpolation. | ~3–4 h | Do it before ghosts, so four more moving things are built on the right clock from day one. |
| 7 | **Shared movement class + one ghost.** | bigger | Do the `move()` readability pass here, because you'll be extracting it anyway. |

Done since the last plan: #1 tunnel wrap + test-only setters removed (PR #9). Before that: level from a text file + maze-from-strings helper (PR #8). Earlier: Swing `Timer` loop
(`34bcd8e`) and its tail (PR #7); movement tests (PRs #5, #6); CI on JDK 21 and required (PR #4).

Parked on purpose (do them when you next touch the code, not as tasks of their own): magic numbers in the main code
(dot offsets and sizes in `paintComponent`), `@DisplayName` tidy-up, a comment on where the test's 27, 53 and 62 come
from, the `Timer`'s anonymous `ActionListener` (could be `e -> tick()`), unused `Tile` constructor argument, maze test
living in `PacManTest`, level name hard-coded in `mazeFromFile()` (YAGNI until level 2).

---

## Principles

1. **Fix before feature.** No new gameplay until the current rules are correct and tested.
2. **One source of truth.** Every fact is stored once, in one form.
3. **The model knows nothing about Swing.** `PacMan`, `Maze`, `Direction`, `Tile` never import `java.awt`/`javax.swing`.
4. **Separate "what happens" from "what it looks like".** Simulation bugs get fixed in the simulation.
5. **Time is explicit.** Movement advances by elapsed time, not once per loop iteration.
6. **Data is not code.** Levels, tuning numbers and spawn points live in data files.
7. **Make conditions read like sentences.** Name them; one argument order everywhere (`row, col`).
8. **Tests that bite.**
   - Write the failing test first for every bug.
   - Watch it go red once; a test you've never seen fail proves nothing. Same for asserts.
   - Ask: what's the simplest wrong code that would still pass?
   - Don't compute expected values with the code under test.
   - Test rules, not pixels.
9. **Small and green.** One branch, one idea; one commit, one reason; CI keeps `main` green. Pull before you branch.
   Branch *before* you start editing.
10. **Don't switch toolkits to solve a design problem.**
11. **Guard the seam that stays.** Put checks on the stable part (the panel's `tick()`), not the part you'll swap
    (the loop driver).
12. **Validate at the boundary.** Check outside data (level files, later input and config) once, where it enters, with
    errors that say exactly what and where. Code inside can then trust it.

---

## Phases

### Phase 0 — Foundations

Done: Gradle wrapper, Java 21 toolchain, package `io.github.scott2100.pacman`, JUnit 5, PR workflow, CI (`d4811a8`),
`main` protected by the required CI `build` check, admin bypass closed, workflow on JDK 21 (PR #4), "Automatically
delete head branches" on.

- [ ] Delete the branches merged *before* auto-delete was turned on (the setting isn't retroactive). As of the last
      local fetch, remote: `feature/assertion_for_single_threading`, `test/movement-rules`, `scott2100-patch-1`,
      `feature/reversal-mid-tile`, `feature/testin_movement_refactor`, and `feature/maze-from-strings` still shows
      locally (probably already deleted on GitHub). `git fetch --prune` first, then `git push origin --delete <name>`
      for any left. Worth a `git config --global fetch.prune true` so stale remote refs clean themselves up.
- [ ] *(question only)* When the workflow installed 17, which JDK actually compiled your code, and where in the CI log
      would you have seen it?

### Phase 1 — Finish movement

Done: `Direction` enum, buffered turns, corner stall, instant reversal, speed by sub-stepping, `Maze` query methods,
`Tile` enum, and tests for mid-tick turns, corner turns, buffered turns, and all four wall stops (PRs #5, #6), one
naming style. `Tile[][]` instead of `int[][]` (PR #8).

- [ ] *(optional puzzle)* The stall test only goes red when the wall check runs *before* the turn check **and** the
      wall stop wastes the sub-step; either change alone still passes. Work out why.
- [x] Outside the grid wraps: `isWall` wraps the looked-up tile, `PacMan` wraps its position with `floorMod` (PR #9).
- [x] Replace the test-only setters (`setPacManX/Y`, `setSpeed`) with constructor arguments (PR #9).
- [ ] Move tile size out of `PacMan`. Half there: `PacManPanel.tileSize` exists, but the panel still draws with
      `pacMan.getSize()` and `PacMan` still divides by its own size.
- [ ] Start position from the level, not `new PacMan(tileSize, tileSize, ...)` (see design question 2 in Phase 3a).
- [ ] Answer in your own words: why did the four 1-px tests still pass unchanged after sub-stepping?

**Done when:** each movement rule has a test that fails for its own bug, and nothing outside `PacMan` can set its position.

### Phase 2 — Game loop and threads

Do the threads exercises in `LEARNING.md` alongside this.

- [x] Drive the game with `javax.swing.Timer`, so one thread owns the game state (`34bcd8e`).
- [x] Start the UI with `SwingUtilities.invokeLater` (PR #7).
- [x] Remove debug `println`s; EDT `assert` at the top of `PacManPanel.tick()`; `-ea` via `applicationDefaultJvmArgs`
      (PR #7). Note: `./gradlew run -Pea` does nothing (`-P` is a Gradle project property, not a JVM flag).
- [x] Preferred size = maze size × tile size (PR #8; this also fixed the swapped width/height).
- [ ] `paintComponent`: call `super.paintComponent`, draw straight to `g`, stop creating an image every frame.
- [ ] Drop `PacManPanel`'s `public static` fields. The maze now loads in a static initializer, so a bad level file
      fails as an `ExceptionInInitializerError` before any window appears.
- [ ] Window title; centred.
- [ ] Key Bindings (or a `Map`) for directions; pause (space), restart (R).
- [ ] Add `-ea` to the IntelliJ run configuration too, or always launch via Gradle.
- Measuring the tick and the fixed timestep moved to Phase A (animation and feel).

Test idea: there's no unit test for "runs on the right thread". The `assert` is the check.

**Done when:** no game state is shared across threads and nothing is allocated per frame.

### Phase 3 — Game layer and the real maze

**3a — Game and level**

Done (PR #8): static `Maze.mazeFrom(String...)` used by every caller (panel and tests), each test can build its own
maze; `levels/level1.txt` loaded as a classpath resource (ships in the jar); `Tile[][]` is the only grid; `testMazeFromGrid`
fails an all-wall mutant.

- [ ] Loader test: `level1.txt` gives 28×31, 240 dots, 4 energizers. *(Next up #2)*
- [ ] Reject ragged rows and unknown characters with a clear error (which row, which column, which character).
      Unknown characters throw today, but without a position; ragged rows aren't checked. *(Next up #2)*
- [ ] Tile characters in one place: the `Tile` constructor's chars now match the switch, but the constructor throws
      them away, so the switch is the real list and the constructor argument is decoration. Pick one.
- [ ] One query instead of an `isX` per tile type? *Question:* what would a caller need from `Maze` to ask "what's
      here?" for any type?
- [ ] `Maze` copies what it's given (defensive copy) so eating dots can't change the level template. `mazeFrom` builds a
      fresh array; the public `Maze(Tile[][])` constructor still keeps the caller's. *(Before Next up #5)*
- [ ] `Game` class owns `Maze`, `PacMan`, score and state, with one `update()`. The panel only draws and forwards input.
      The panel's `tick()` (with its assert) then calls `game.update()`.
- [ ] Dots eaten; `Maze` counts what's left; score and HUD; win when none remain. *(Next up #5)*

*Design question still open (question rung only):* `P` and `G` would go in the file, but are they tiles? What's under
Pac-Man's start position, and what kind of information is "Pac-Man starts here"? Once parsed, where does it go?
(Question 1, where the char → `Tile` conversion lives, was answered: in `Tile`.)

Tests: loader counts; ragged rows and unknown characters rejected with position; dot adds score; last dot wins; wrap
both ways.

**3b — Draw a proper maze** *(Next up #3)*

Right now each wall tile is an outlined square. The arcade draws thin blue outlines that join up into corridors.

- [x] Dots as small circles, energizers as big ones (PR #8; the big one is drawn slightly off-centre).
- [ ] A `MazeRenderer` (view side) that draws walls from the model's queries only.
- [x] Walls that connect to their neighbours instead of separate blocks (open-edge approach; uncommitted).
- [ ] Ghost door drawn (it's in the model as `GHOST_DOOR`, nothing draws it yet).
- [ ] Draw the static walls once into a `BufferedImage` and reuse it every frame.

*Hints, one rung at a time:*
1. *Question:* to know what shape to draw, what does a single wall tile need to know about the tiles around it?
2. *Question:* if the answer is "four yes/no facts", how many different combinations are there, and how could you turn
   four yes/no facts into one number to `switch` on? (Search term: **bitmask autotiling**.)
3. *Alternative to compare:* instead of asking "what shape is this wall tile?", ask "which edges of this tile border
   an open tile?" and draw a line only there. Which is less code? Which looks more like the arcade?

**Done when:** you can finish a level, you can change the maze without recompiling, and the maze reads as Pac-Man.

### Phase A — Animation and feel (runs alongside Phases 3–5)

Smooth motion and good animation are what separate a polished game from a student project, so this is a track of its
own, not an afterthought in Polish. Each block is done when the thing it animates exists.

**The rule for the whole track:** the model decides *what happens*, the view decides *how it looks* (principle 4).
Animation frames, blink timers and interpolation live on the view side. The model only exposes the facts they need
(position, direction, moving or stopped, frightened time left, dying).

**A1 — Pac-Man comes alive** *(Next up #4)*
- [ ] Measure tick intervals with `System.nanoTime()` (min/avg/max over ~100 ticks) and ticks vs paints per second.
      16 ms ≈ 62.5 Hz, not exactly 60. Write the numbers down; A2 is judged against them.
- [ ] An animation clock on the view side, separate from game ticks.
- [ ] Pac-Man drawn as a chomping arc (`fillArc`) facing his direction, not a square.
- [ ] Mouth freezes when he's stopped against a wall and when the game is paused.
- [ ] Energizers blink.
- [ ] Anti-aliasing on (`RenderingHints`).
- *Questions, one rung at a time:* (1) Should the mouth open and close with *time* or with *distance moved*? What does
  each look like when he's stopped, or when the speed changes? (2) Which object should own "current mouth angle":
  `PacMan`, the panel, or something new? What would change if you added a second renderer?

**A2 — Smooth motion** *(Next up #6)*
- [ ] Fixed timestep: the simulation advances in fixed steps of real elapsed time, however often the `Timer` fires
      (Fiedler, "Fix Your Timestep!"; Nystrom, "Game Loop"). The panel's `tick()` stays the entry point so the EDT
      guard survives.
- [ ] Speed in px per *second* (principle 5), not px per tick.
- [ ] Render interpolation: draw each moving thing between its previous and current position, using how far you are
      into the next step.
- [ ] Re-measure with A1's numbers. Is it smoother, and by how much?
- *Questions:* (1) With interpolation, what does `move()` need to remember that it doesn't today? (2) Interpolating
  through the tunnel wrap: what goes wrong when the previous position is col 27 and the current one is col 0?

**A3 — Ghosts** *(with Phase 4)*
- [ ] Two-frame body wiggle; eyes look where the ghost is heading.
- [ ] Frightened: blue, then flashing white *before* it ends. *Question:* the flash is a warning to the player, so
      whose clock decides when it starts?
- [ ] Eaten: only the eyes travel home.

**A4 — Moments** *(with Phase 5)*
- [ ] Death: Pac-Man shrivels; the game waits for it to finish. *Question:* how does the state machine know the
      animation is done, without the model knowing about Swing?
- [ ] READY! text, score pop-ups when a ghost is eaten, maze flashes on level clear.

Draw everything yourself (arcs, shapes, your own sprites); don't lift arcade sprite sheets or other people's art.

**Done when:** motion is smooth at a measured steady rate, every moving thing animates, and nothing in the model
imports Swing or knows about animation frames.

### Phase 4 — Ghosts

**4a — One ghost**
- [ ] Extract grid movement into its own class used by Pac-Man and the ghost (composition over inheritance). Do the
      `move()` readability pass here. *Hint:* the loop body is "take one pixel step". Name it and extract it.
- [ ] At each junction the ghost picks the exit closest to its target tile and never reverses.
- [ ] Touching a ghost loses.

**4b — Four ghosts and modes**
- [ ] Targeting Strategy per ghost: Blinky (Pac-Man's tile), Pinky (4 ahead), Inky (uses Blinky), Clyde (chase, then
      retreat when close).
- [ ] Scatter/chase on a timer; reverse on mode change.
- [ ] Energizer: frightened, eatable, eyes return home.
- [ ] Simple ghost-house release (the ghost door is already in the level).

Tests: each targeting rule on a small fixture; mode timer; frightened reversal. Reading: *The Pac-Man Dossier*.

**Done when:** four ghosts behave differently and an energizer turns the tables.

### Phase 5 — Lives and game states

- [ ] State machine: READY → PLAYING → DYING → LEVEL_COMPLETE → GAME_OVER.
- [ ] Lives, position reset, next level speeds up, ghost score chain (200/400/800/1600), restart.

Tests: every transition as a plain unit test.

### Phase 6 — Polish

- [ ] HUD font. (Animation moved to Phase A.)
- [ ] Scale factor and resizable window.
- [ ] Sound (`javax.sound.sampled`); screenshot/GIF in the README.

---

## Weak points in the current code

Hints, not fixes.

| Severity | Problem | Where | Hint | Fixed by |
|---|---|---|---|---|
| Medium | Pac-Man can walk through the ghost door into the ghost house. | `Maze`, `PacMan` | Which question does `move()` ask about the tile ahead, and what does it answer for `-`? Will a ghost need the same answer? | Before Phase 4 (small enough to do now) |
| Low | Vertical wrapping is untested: deleting it, or wrapping y by the width, still passes every test. | `PacManTest` | What maze shape would make each of those go red? | When next touching tests |
| Medium | Ragged rows not rejected; a short row leaves `null` tiles that walk like floor; a long one throws without saying where. | `Maze.mazeFrom` | Trace `"#."` as the middle row. | Next up #2 |
| Medium | Tile size owned by two classes. | `PacMan`, `PacManPanel` | If a ghost were a different size, which tile size is right? | Phase 1 |
| Low | Start position hard-coded in the panel. | `PacManPanel` | Is "Pac-Man starts here" level data? | Phase 1 / 3a |
| Low | `Maze(Tile[][])` keeps the caller's array. | `Maze` | When dots get eaten, what happens to the level template? | Before Next up #5 |
| Medium | Only `isWall` wraps; `isDot`, `isEnergizer`, `isEmpty` still crash off the grid (the renderer and ghosts will call them). | `Maze` | One private "tile at (row, col), wrapped" behind every `isX`? | Next up #2 |
| Low | One `isX` query per tile type. | `Maze` | What does a caller need to ask "what's here?" for any type? | Phase 3a |
| Low | Maze loads in a static initializer; panel sizes are `public static`. | `PacManPanel` | What does a bad level file look like when it fails there? | Phase 2 |
| Low | Speed is px per tick, not per second. | `PacMan`, `PacManPanel` | Is a tick always the same length? | Phase A2 |
| Low | New image every frame. | `PacManPanel` | What does `setDoubleBuffered` already do for you? | Phase 2 |
| Low | Movement tests share one grid; the maze test sits in `PacManTest`. | `PacManTest` | Row 4 changed for one test; now every test depends on it. | When next touching tests |
| ~~High~~ | ~~Walking into the tunnel crashed the game; any code could teleport Pac-Man.~~ | `Maze`, `PacMan` | — | Done (PR #9) |
| ~~High~~ | ~~Two threads share Pac-Man's state.~~ | `PacManPanel` | — | Done (`34bcd8e`, PR #7) |
| ~~Medium~~ | ~~Tile types stored two ways (`int[][]` + `Tile`); `Maze` shared the panel's array.~~ | `Maze` | — | Done (PR #8) |
| ~~Low~~ | ~~UI built off the EDT; width/height swapped.~~ | `PacManFrame`, `PacManPanel` | — | Done (PRs #7, #8) |

---

## Decisions

| Topic | Decision |
|---|---|
| Build | Gradle 9.8 wrapper; Java 21 toolchain; `run` uses `-ea` (`applicationDefaultJvmArgs`) |
| Tests | JUnit 5; game logic only; per-direction tests via `@ParameterizedTest` + hand-written `@CsvSource`; per-test mazes from strings |
| CI | GitHub Actions on JDK 21; required check on `main`, no admin bypass |
| Repo | Head branches deleted automatically on merge |
| UI | Swing / Java2D; game loop on `javax.swing.Timer` (16 ms); `start()` owned by `PacManFrame`; UI built inside `invokeLater` |
| Loop choice | Timer (passive rendering) over own thread + `BufferStrategy`: simplest correct option for a tile game; Java2D has no reliable vsync either way. Keep the tick logic out of the panel so the driver can be swapped later. |
| Thread guard | `assert SwingUtilities.isEventDispatchThread()` at the top of `PacManPanel.tick()`: view side, so the model stays Swing-free; on the stable seam, so it survives a loop rewrite. |
| Maze | Private `Tile[][]` + query methods; built via static `Maze.mazeFrom(String...)` |
| Levels | Text files under `src/main/resources/levels/`, loaded from the classpath (ships in the jar, portable to web runtimes); player-made levels would live outside the app (later). Loaders are small adapters over `mazeFrom` (ports and adapters). |
| Level format | `#` wall, `.` dot, `o` energizer, space empty, `-` ghost door; unknown characters throw. Spawn points still to decide. |
| Naming | Arcade terms (ubiquitous language): `DOT`, `ENERGIZER` |
| Speed | Whole-pixel sub-stepping for now; px per second with a fixed timestep in Phase A2 |
| Animation | Its own track (Phase A), not polish. View-side clock and state; the model only exposes facts (position, direction, moving, timers). Own drawings, no lifted sprites. |
| Ghost AI | Target-tile chasing; one Strategy per ghost |

## Later / not doing

**Later, after the game works:** more levels, fractional arcade speeds (fixed-point position), replays, a second
renderer to prove the model is Swing-free, high scores, fruit, events/Observer for sound and score, package-by-layer.

**Not doing:** rewrites, other toolkits, multiplayer, map editor, coverage chasing, pixel-perfect authenticity,
optimising before measuring.
