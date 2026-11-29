# Pac-Man — Learning Log

The companion to [`PLAN.md`](PLAN.md): the learning track, the reading list and the review log. The review log records
which hints have been given, so later reviews don't repeat them or give away answers.

---

## Learning track — threads and the Swing event loop

**Status:** started. Do alongside PLAN "Next up" #1 (Swing Timer). Exercises 1–3 first, on the current code.

### Key ideas

- **A `Runnable` is not a thread.** Any thread can call any object's methods.
- **The caller decides the thread, not the class.**
- **The event dispatch thread (EDT) is a loop that Swing runs.** It delivers input and paint events (the Observer pattern).
- **`repaint()` doesn't paint.** It queues a request on the EDT.
- **Two threads + shared fields + no coordination = a data race.**
- **Games prefer one thread and one loop:** input → update → draw. In Swing, that's `javax.swing.Timer`.
- **How bugs get found:** logic bugs by tests and slow motion; structural bugs by knowing the rules.

### Exercises

- [ ] **See the threads.** Write down which thread name each of the two `println`s in `PacManPanel` prints, then remove them.
- [ ] **See the event loop.** Put a breakpoint in `keyPressed` and read the stack down to `EventDispatchThread.pumpEvents`.
- [ ] **Field/thread table.** For every field `move()` touches: who writes it, who reads it, and on which thread.
- [ ] **Slow-motion mode** (500 ms per tick). Good for *seeing* sub-stepping vs. the naive stride at speed 3.
- [ ] **Swap to `Timer`**, then rerun the thread-name exercise.
- [ ] **Assert it stays fixed:** `assert SwingUtilities.isEventDispatchThread();`, run with `-ea`.

**Done when:** you can explain which thread runs each method in `PacManPanel`, why the old version raced, and why the
`Timer` version doesn't.

---

## Reading

- Oracle Java Tutorial → "Concurrency in Swing".
- Robert Nystrom, *Game Programming Patterns* → "Game Loop", "Update Method", "Observer", "State", "Component".
- Glenn Fiedler, "Fix Your Timestep!" (Phase 2).
- Jamey Pittman, *The Pac-Man Dossier* (Phase 4: ghost targeting and modes).
- Optional: Brian Goetz et al., *Java Concurrency in Practice*, chapters 1–3 and 9.
- Mutation testing (Phase 1 aside): what PIT (pitest.org) automates is exactly the "break it on purpose" check you do by hand.

---

## Review log

Newest first.

- **2026-11-28 (evening)** — Plan review, no code changed. `main` at `678a13c`, tree clean: PRs #5 and #6 merged
  the movement tests (5 methods / 9 runs, green on CI). Old Next up #1 and #2 closed; Swing `Timer` is now #1. Verified
  from git: 27/53/62 still uncommented (parked), merged branches still around (list updated in Phase 0), local
  `refactoring` already gone. Not verifiable from git: whether each new test was watched going red, so it stays open.
  Hints given for the `Timer` swap (Phase 2), rungs 1–2 only: where to look (constructor + `run()`), which thread runs
  the `ActionListener`, `repaint()`-before-`move()` ordering, `sleep` vs `Timer` timing guarantees, why an `assert`
  and not a unit test. Not given: any `Timer` code. Advice: do thread exercises 1–3 on the *current* code first,
  because after the swap there's no race left to observe. Minor process note: `8016a19` mixed test renames and docs
  in one commit (principle 9).
- **2026-11-28 (follow-up)** — Scott had already pulled, branched (`test/movement-rules`), pushed `116fbf9`, moved the
  workflow to JDK 21 (PR #4) and made CI a required check; the earlier review ran before those commits landed. Branch
  protection taken on his word (not visible from git). Uncommitted: test renames to one `test…` style, typo, `i < 1`
  loop. Open hint carried over: why the stall mutant needs both changes to fail.
- **2026-11-28 (code review)** — Reviewed the uncommitted `PacManTest` changes. Gradle not run (no JUnit or network in
  the review VM); the model classes plus a plain-Java copy of every test were compiled and run on JDK 21: all 9 runs
  pass. Mutation check, by hand: naive stride (`x += dx*speed`) fails 7 of 9; refused turn clears the queue fails
  `bufferedTurnWorksCorrectly`; `DOWN.dy = -1` fails 3; **stall** mutants: wall-stop `continue` alone passes everything,
  swapping the two `if`s alone passes everything, both together fail `noStallOnCornerTurns` (26 vs 27), `midTick` and
  `buffered`. The old plan note claiming `continue` alone breaks it was wrong; corrected. Hint given: work out why
  neither change alone is enough (question rung only, no answer). Process finding: local `main` is at `96277be`, one
  commit behind GitHub (`d4811a8`, the CI commit), same as the 11-24 review; told to `git pull` before branching. The
  two old wall tests are already deleted in the working tree. Test count is 5 methods / 9 runs, not 7 / 10.
- **2026-11-28** — Plan cleanup, no code reviewed (no folder connected). Added a ranked "Next up" table at the top of
  PLAN. Order: land tests → required CI → Swing Timer → level file + string-maze helper → maze drawing → pellets/score →
  shared movement + ghost. Folded the four test principles into one, cut principles 15 → 10, parked cosmetic test
  tidy-ups, merged duplicate weak-point rows. New Phase 3b "Draw a proper maze": hints given up to rung 2 (what does a
  wall tile need to know about its neighbours; four yes/no facts → one number; search term "bitmask autotiling"), plus an
  alternative to compare (draw only edges that border open tiles). Not given: the 16-case mapping or any drawing code.
- **2026-11-24** — Full review and plan rewrite. Compiled the model classes in a scratch harness (JDK 21; Gradle not
  run): all 5 tests pass; every speed from 1 to 25 stops exactly on x=60 at a wall; an open row off the grid edge throws
  `ArrayIndexOutOfBoundsException` at x=0. New weak points, each given as a hint only: torn x/y reads across threads,
  tile size owned by `PacMan`, `int[][]` vs `Tile` (two representations), test-only public setters, swapped
  width/height, `-1 / 20 == 0` for the tunnel. The reviewer first said there was no CI: wrong, because the local copy
  was one commit behind GitHub, where `d4811a8` added "Java CI with Gradle". Open: make it a required check, and check
  JDK 17 (workflow) vs 21 (toolchain). Concept given: "who owns this?". Plan restructured: phases reordered (ghosts
  before art), tests folded into each phase, plain checkboxes, review log and learning track moved here.
- **2026-11-22 (evening)** — Sub-stepping implemented in `move()`; game runs at speed 3. The new speed test can't tell
  sub-stepping from the naive stride (both give 55); hint given, not the answer. `Tiles.java` renamed to `Tile.java`.
  Added principles 13 and 14. Position representation decided for now: sub-stepping.
- **2026-11-22** — `main` green (`41cfd80`). Reversal on `feature/reversal-mid-tile` (`ad31099`). Two new tests. Speed
  discussed: the bug is skipping the tile-centre *event*, not rendering. Hint given: sub-stepping. Added principle 12.
- **2026-11-21 (evening)** — `Maze` encapsulated; three row/col or negation bugs found and fixed; added principle 11.
- **2026-11-21 (code review)** — `main` red after the PR #1 merge; CI promoted to Phase 0. Decided: ASCII level
  resource, reversal via `Direction.opposite()`, CI. Added principle 10.
- **2026-11-20** — A test was passing by accident; decided `Maze(int[][] grid)`; added principle 9.
- **2026-11-18** — Corner stall fixed; added principle 8 and the threads learning track.
- **2026-11-17** — Added movement sub-phases and a `Game` class to the plan.
- **2026-11-08** — First version of the plan.
