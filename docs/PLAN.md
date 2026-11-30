# Pac-Man — Development Plan

**Status (2026-11-28, late):** `main` at `34bcd8e`: the Swing `Timer` game loop landed (pushed straight to `main`, not
via a PR, so check CI went green on it in the Actions tab). The cross-thread race is gone: move, paint and input all
run on the EDT. **Next:** finish Next up #1's tail on a new branch (remove `println`s, add the EDT `assert`, measure tick
timing, `invokeLater`), then Next up #2.

**Goal:** turn a working maze-walker into a small, clean, tested Pac-Man that looks like the real thing, without a
rewrite. Swing stays.

Learning track, reading list and review log: [`LEARNING.md`](LEARNING.md).

---

## Next up (in order)

Ranked by how much each one gets you for the effort. Do them top to bottom, one branch each.

| # | Task | Size | Why now |
|---|---|---|---|
| 1 | ~~**`javax.swing.Timer` game loop.**~~ Done (`34bcd8e`). **Tail, on a new branch:** remove the debug `println`s (incl. the one committed in `PacMan.move()`), add the EDT `assert` in the right place, run with `-ea`, measure tick intervals, start the UI with `invokeLater`. | ~1 h | Locks the fix in so it can't silently regress. |
| 2 | **Level from a text file + maze-from-strings test helper.** | ~3 h | Several Phase 1 tasks fall out of it for free: `Tile[][]`, defensive copy, ragged-row check, per-test mazes. And you get the real arcade layout. |
| 3 | **Draw a proper maze** (see Phase 3b). | ~2–3 h | Now there's a real maze to draw. Pure view work, very visible payoff, and a nice algorithm. |
| 4 | **Pellets, score, win.** | ~2 h | The point where it becomes a game. |
| 5 | **Shared movement class + one ghost.** | bigger | Do the `move()` readability pass here, because you'll be extracting it anyway. |

Done since the last plan: Swing `Timer` loop (`34bcd8e`); movement tests landed (PRs #5, #6); CI on JDK 21 and required
(PR #4).

Parked on purpose (do them when you next touch the code, not as tasks of their own): magic numbers in the main code,
`@DisplayName` tidy-up, a comment on where the test's 27, 53 and 62 come from.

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
   - Watch it go red once; a test you've never seen fail proves nothing.
   - Ask: what's the simplest wrong code that would still pass?
   - Don't compute expected values with the code under test.
   - Test rules, not pixels.
9. **Small and green.** One branch, one idea; one commit, one reason; CI keeps `main` green. Pull before you branch.
   Branch *before* you start editing.
10. **Don't switch toolkits to solve a design problem.**

---

## Phases

### Phase 0 — Foundations

Done: Gradle wrapper, Java 21 toolchain, package `io.github.scott2100.pacman`, JUnit 5, PR workflow, CI (`d4811a8`).

- [x] Protect `main`: require the CI `build` check.
- [ ] **Close the admin bypass.** A direct push to `main` (`34bcd8e`) was accepted despite the required check, so the
      rule lets admins bypass it. Settings → Branches/Rules → "Do not allow bypassing the above settings". Make the
      mistake impossible rather than relying on memory.
- [x] Workflow installs JDK 21 (PR #4). Still worth answering: when it installed 17, which JDK actually compiled your
      code, and where in the CI log would you have seen it?
- [ ] Delete merged branches. Local: `test/movement-rules`. Remote: `test/movement-rules`, `scott2100-patch-1`,
      `feature/reversal-mid-tile`, `feature/testin_movement_refactor`. (`git branch --merged main` and
      `git push origin --delete <name>`; or turn on "Automatically delete head branches" in the repo settings.)

### Phase 1 — Finish movement

Done: `Direction` enum, buffered turns, corner stall, instant reversal, speed by sub-stepping, `Maze` query methods,
`Tile` enum, and tests for mid-tick turns, corner turns, buffered turns, and all four wall stops.

- [x] Delete `testMovingLeftStopsWhenItHitsAWall` / `testMovingUpStopsWhenItHitsAWall`.
- [x] Commit the tests (PRs #5, #6).
- [ ] See each new test fail against its own wrong code, once. Note: the stall test only goes red
      when the wall check runs *before* the turn check **and** the wall stop wastes the sub-step. Either change alone
      still passes. Work out why.
- [x] One naming style, "Direciton" typo, `i < 1` loop. (The 27/53/62 comment is parked; see Next up.)
- [ ] Replace the test-only setters (`setPacManX/Y`, `setSpeed`) with constructor arguments.
- [ ] Move tile size out of `PacMan`.
- [ ] Decide what `isWall` answers outside the grid (needed for the tunnel).
- [ ] Answer in your own words: why did the four 1-px tests still pass unchanged after sub-stepping?
- Comes free with Phase 3 level loading: `Tile[][]` instead of `int[][]`, defensive copy, reject ragged rows.

**Done when:** each movement rule has a test that fails for its own bug, and nothing outside `PacMan` can set its position.

### Phase 2 — Game loop and threads

Do the threads exercises in `LEARNING.md` alongside this.

- [x] Drive the game with `javax.swing.Timer`, so one thread owns the game state (`34bcd8e`: 16 ms delay, `start()`
      called by `PacManFrame` after `setVisible`).
- [ ] `paintComponent`: call `super.paintComponent`, draw straight to `g`, stop creating an image every frame (this also
      removes the swapped width/height bug).
- [ ] Preferred size = maze size × tile size; drop `PacManPanel`'s `public static` sizes.
- [ ] Start the UI with `SwingUtilities.invokeLater`; window title; centred. *(Next up #1 tail)*
- [ ] Key Bindings (or a `Map`) for directions; pause (space), restart (R).
- [ ] Remove debug `println`s; `assert SwingUtilities.isEventDispatchThread()` in the tick (not in the model), run with
      `-ea`. *(Next up #1 tail)* Open question: why would it break the JUnit suite if it lived in `PacMan.move()`?
- [ ] Measure tick intervals with `System.nanoTime()` (min/avg/max). 16 ms ≈ 62.5 Hz, not exactly 60.
- [ ] Later: fixed timestep + render interpolation (Fiedler, "Fix Your Timestep!"). Speed is still px *per tick*: the
      swap made Pac-Man ~25 % faster (~145 → ~187 px/s) without touching his speed.

Test idea: there's no unit test for "runs on the right thread". The `assert` in the list above is the check. Ask yourself why
that's the right tool here and a JUnit test isn't.

**Done when:** no game state is shared across threads and nothing is allocated per frame.

### Phase 3 — Game layer and the real maze

**3a — Game and level**
- [ ] `Game` class owns `Maze`, `PacMan`, score and state, with one `update()`. The panel only draws and forwards input.
- [ ] Level from `src/main/resources/levels/level1.txt` (`#` wall, `.` pellet, `o` power pellet, `P` start, `G` ghost
      start, space = empty). Start with the real 28×31 arcade layout. *(Next up #2)*
- [ ] Maze-from-strings test helper; it grows into the level parser. *(Next up #2)*
- [ ] Pellets eaten; `Maze` counts what's left; score and HUD; win when none remain. *(Next up #4)*
- [ ] Tunnel wrap. *Hint:* in Java `-1 / 20` is `0` and `-1 % 20` is `-1`. Look at `Math.floorDiv` / `Math.floorMod`.

Tests: pellet adds score; last pellet wins; wrap both ways; a level file parses to the expected maze.

**3b — Draw a proper maze** *(Next up #3)*

Right now each wall tile is a filled square. The arcade draws thin blue outlines that join up into corridors.

- [ ] A `MazeRenderer` (view side) that draws walls from the model's `isWall` queries only.
- [ ] Walls that connect to their neighbours instead of filled blocks.
- [ ] Pellets as small dots, power pellets as big ones.
- [ ] Draw the static walls once into a `BufferedImage` and reuse it every frame.

*Hints, one rung at a time:*
1. *Question:* to know what shape to draw, what does a single wall tile need to know about the tiles around it?
2. *Question:* if the answer is "four yes/no facts", how many different combinations are there, and how could you turn
   four yes/no facts into one number to `switch` on? (Search term: **bitmask autotiling**.)
3. *Alternative to compare:* instead of asking "what shape is this wall tile?", ask "which edges of this tile border
   an open tile?" and draw a line only there. Which is less code? Which looks more like the arcade?

**Done when:** you can finish a level, you can change the maze without recompiling, and the maze reads as Pac-Man.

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
- [ ] Power pellet: frightened, eatable, eyes return home.
- [ ] Simple ghost-house release.

Tests: each targeting rule on a small fixture; mode timer; frightened reversal. Reading: *The Pac-Man Dossier*.

**Done when:** four ghosts behave differently and a power pellet turns the tables.

### Phase 5 — Lives and game states

- [ ] State machine: READY → PLAYING → DYING → LEVEL_COMPLETE → GAME_OVER.
- [ ] Lives, position reset, next level speeds up, ghost score chain (200/400/800/1600), restart.

Tests: every transition as a plain unit test.

### Phase 6 — Polish

- [ ] Anti-aliasing; Pac-Man as a chomping arc facing his direction; ghosts with eyes; HUD font.
- [ ] Scale factor and resizable window.
- [ ] Sound (`javax.sound.sampled`); screenshot/GIF in the README.

---

## Weak points in the current code

Hints, not fixes.

| Severity | Problem | Where | Hint | Fixed by |
|---|---|---|---|---|
| ~~High~~ | ~~Two threads share Pac-Man's state uncoordinated.~~ Fixed by the `Timer` loop (`34bcd8e`). | `PacManPanel` | — | Done |
| Medium | Moving off the grid edge crashes (`ArrayIndexOutOfBoundsException` at x=0). | `Maze.isWall` | What *should* outside the grid mean? | Phase 1, tunnel |
| Medium | Tile size owned by the wrong class. | `PacMan`, `PacManPanel` | If a ghost were a different size, which tile size is right? | Phase 1 |
| Medium | Tile types stored two ways (`int[][]` + `Tile`). | `Maze` | What should the grid hold? | Next up #2 |
| Medium | Any code can teleport Pac-Man. | `PacMan` setters | Could the constructor do their job? | Phase 1 |
| Medium | `Maze` shares the panel's array. | `Maze` | When pellets get eaten, what happens to the level template? | Next up #2 |
| Low | UI built off the EDT (`main` calls `new PacManFrame()` directly). | `PacManFrame` | Which thread runs `main`? | Next up #1 tail |
| Low | All tests share one grid. | `PacManTest` | Row 4 changed for one test; now every test depends on it. | Next up #2 |
| Low | Speed is px per tick, not per second; new image every frame; width/height swapped. | `PacManPanel` | Is a tick always the same length? | Phase 2 |

---

## Decisions

| Topic | Decision |
|---|---|
| Build | Gradle 9.8 wrapper; Java 21 toolchain |
| Tests | JUnit 5; game logic only; per-direction tests via `@ParameterizedTest` + hand-written `@CsvSource` |
| CI | GitHub Actions on JDK 21; required check on `main` |
| UI | Swing / Java2D; game loop on `javax.swing.Timer` (16 ms); `start()` owned by `PacManFrame` |
| Loop choice | Timer (passive rendering) over own thread + `BufferStrategy`: simplest correct option for a tile game; Java2D has no reliable vsync either way. Keep the tick logic out of the panel so the driver can be swapped later. |
| Maze | Private grid + query methods; ASCII level resource |
| Speed | Whole-pixel sub-stepping for now |
| Ghost AI | Target-tile chasing; one Strategy per ghost |

## Later / not doing

**Later, after the game works:** more levels, fractional arcade speeds (fixed-point position), replays, a second
renderer to prove the model is Swing-free, high scores, fruit, events/Observer for sound and score, package-by-layer.

**Not doing:** rewrites, other toolkits, multiplayer, map editor, coverage chasing, pixel-perfect authenticity,
optimising before measuring.
