# Pac-Man — Reviewer's Memory

For the reviewer, so later reviews don't repeat hints or give answers away. Scott doesn't need to read it. Plan:
[`PLAN.md`](PLAN.md). His notes: [`LEARNING.md`](LEARNING.md).

**Keeping it short:** one entry per review, three lines at most: what was checked, hints given, what was held back. When
a topic is finished, delete its hints. Git has the code history.

---

## Before every review

- The live clone is `~/projects/java/pacman/pacman`. Older paths (`pacmanold`, `~/personal-projects`) are gone.
- Run `git status` and `git log` first, and compare with GitHub. Several past reviews were wrong because of a stale
  clone or a stale plan.
- The docs in the repo's `docs/` are the real ones. Edit them there first, then update the Claude project copies to
  match. If the two disagree, the repo wins.
- If Gradle can't run in the review environment, compile the model and the tests with plain `javac` (JDK 21). Say what
  was and wasn't run.
- Baseline: 12 test runs; `level1.txt` is 28×31 with 240 dots and 4 energizers.

## How Scott likes to work

- Hints, not code. Start with a question or a place to look, and go further only when he asks. He pushed back when given
  a full example test.
- He learns well from written-out values (a small table, a trace, `jshell`) and from "what's the simplest wrong code that
  passes?".
- He challenges work that has no clear payoff, and is often right. Argue from risk, not from best practice.

---

## Still open: don't give these away

| Topic | Hints given so far | Held back |
|---|---|---|
| Ghost door is walkable ((260,220) DOWN → (260,300)) | What does `move()` ask about the tile ahead? What's the answer for `-`? Would a ghost want the same one? | The shape of the fix, code |
| Vertical wrap untested (no y wrap, y wrapped by width, no row wrap in `isWall` all pass) | Which maze shape turns those red? | The maze |
| One query for any tile | What would a caller need to ask "what's here?"; what would the four `isX` share if each wrapped? | `tileAt` |
| Spawn points | Are `P` and `G` tiles? What's under the start position? | That they're level data, not tiles; where they go |
| Level validation (parked) | Which row sizes the array? How many ways into `Maze` skip a check in `mazeFrom`? Who knows the position when `Tile` throws? | Validation code, where the check goes, the exception type |
| Chomp animation | Time or distance? Who owns the mouth angle? | Answers |
| Interpolation | What must `move()` remember? What happens across the tunnel wrap? | Answers |
| Frightened flash, death animation | Whose clock? How does the state machine know it's done? | Answers |
| Key Bindings | Where does the controller live, and what does it hand to the model? | Answer |

---

## Log

- **2027-01-01 (docs clean-up)** — Read all code on `main` (`b1cc64c`); nothing was run. The project and repo copies of
  the docs had drifted apart (Dec 19 decisions in one, Dec 27–30 reviews in the other); merged and cut down. Level
  hardening stays parked, as Scott decided on 2026-12-19, although the repo plan still listed it as next. Dropped two
  old optional puzzles (the stall test, the 1-px tests). Nit found: unused `wallLeft/Right/Up/Down` in `paintComponent`.
- **2026-12-30 (maze walls, PRs #12 and #13)** — Scott wrote the four open-side rules himself, after the "fence panel per
  side" model. Ghost door still undrawn.
- **2026-12-27 (re-check)** — 12/12 runs pass. Found the ghost door bug and the untested vertical wrap. README is stale;
  left to Scott.
- **2026-12-19 (level hardening parked)** — He asked whether every bad input needs handling. Agreed it doesn't: only he
  writes levels, and only a short row fails quietly.
- **2026-12-18 (PRs #9 to #11)** — Tunnel wrap, setters removed, `isWall` reduced to two `floorMod` lines. He first
  swapped width and height, and the tests passed by luck on a 4×3 maze.
- **2026-12-13 (PR #8)** — Level file, `Tile[][]`, arcade names. Animation became a priority: he wants polish to set the
  project apart.
- **2026-11-28 to 29 (PRs #4 to #7)** — Swing `Timer` replaced the game thread; EDT assert seen firing; movement tests;
  CI required.
- **2026-11-08 to 24** — First plan; buffered turns, reversal, sub-stepping, `Maze` encapsulated.
