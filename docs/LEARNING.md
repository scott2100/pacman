# Pac-Man — Learning Log

The companion to [`PLAN.md`](PLAN.md): the learning track, the reading list and the review log. The review log records
which hints have been given, so later reviews don't repeat them or give away answers.

---

## Learning track — threads and the Swing event loop

**Status:** core track done. `Timer` loop (`34bcd8e`), EDT guard in `tick()` + `-ea` + `invokeLater` (PR #7), assert
seen firing. Optional leftovers below (exercises 1–4); measuring moves to Phase 2. If you want to see the old race,
`git switch --detach 678a13c` runs the old version.

**Why this was worth it beyond Swing:** every UI framework and most game engines have one thread that owns the screen
(Unity's main thread, WPF/WinForms' UI thread with `Dispatcher`/`Invoke`, Android's main looper, browsers' event loop).
Go and C# make starting concurrent work easy, which makes the "who owns this state?" question come up even more often.
The same day-one questions carry across.

### Key ideas

- **A `Runnable` is not a thread.** Any thread can call any object's methods. (`this::tick` is a `Runnable` too.)
- **The caller decides the thread, not the class.**
- **The event dispatch thread (EDT) is a loop that Swing runs.** It delivers input and paint events (the Observer pattern).
- **`repaint()` doesn't paint.** It queues a request on the EDT. (It's also safe to call from any thread.)
- **Two threads + shared fields + no coordination = a data race.**
- **Games prefer one thread and one loop:** input → update → draw. In Swing, that's `javax.swing.Timer`.
- **How bugs get found:** logic bugs by tests and slow motion; structural bugs by knowing the rules.
- **Smooth motion = the same step on every screen refresh.** Jerkiness is usually uneven or mismatched timing, not the
  choice of loop.
- **Period = 1000 ms ÷ frequency.** 60 Hz → 16.67 ms; 16 ms → 62.5 Hz. Speed in px/s = px per tick × ticks per second.
- **Print to explore, assert to enforce.** `assert` is silent until a rule breaks; off by default, on with `-ea`.
- **An assert guards a rule against future code.** An assert you've never seen fire proves nothing, same as a test
  you've never seen go red. (Scott's first run "passed" only because `-ea` wasn't reaching the JVM.)
- **Put the guard on the seam that stays, not the part you'll swap.** The loop driver (`Timer`, thread, fixed timestep)
  gets replaced; the panel's own tick method survives every replacement.
- **A flag only works if something on the other end reads it.** `./gradlew run`: `-P`/`-D` go to Gradle and the build
  script; `JAVA_OPTS`/`GRADLE_OPTS` to Gradle's JVM; `-ea` for the game has to go in the `run` task
  (`applicationDefaultJvmArgs`). `JAVA_TOOL_OPTIONS` reaches every JVM (one-off use).
- **Read the thread off a stack trace.** `Thread.run` → `tick` with no `EventDispatchThread` frames = not the EDT.
- **Day-one questions for any framework:** what threads exist, who calls my code and on which thread, what may I touch
  from where?

### Exercises

- [ ] *(optional)* **See the threads.** Old code: which thread name each `println` printed.
- [ ] *(optional)* **See the event loop.** Put a breakpoint in `keyPressed` and read the stack down to
  `EventDispatchThread.pumpEvents`. Compare with the `AssertionError` trace from `Thread-0`.
- [ ] *(optional)* **Field/thread table.** For every field `move()` touches: who writes it, who reads it, and on which
  thread (old code vs new).
- [ ] *(optional)* **Slow-motion mode** (500 ms per tick). Good for *seeing* sub-stepping vs. the naive stride at speed 3.
- [ ] **Measure the jerkiness.** Log tick intervals with `System.nanoTime()` (min/avg/max over ~100 ticks) and count
  ticks vs. paints per second. Deferred to the start of Phase 2's timestep work.
- [x] **Swap to `Timer`** (`34bcd8e`).
- [x] **Remove the `println`s** (`9953fe8`).
- [x] **Assert it stays fixed:** `tick()` extracted in `PacManPanel` with the assert on its first line, called from the
  `Timer`; `-ea` via `applicationDefaultJvmArgs`; seen firing from `new Thread(this::tick)` (PR #7).
- [x] **`invokeLater` in `main`** (PR #7).

**Done when:** you can explain which thread runs each method in `PacManPanel`, why the old version raced, and why the
`Timer` version doesn't. (Effectively met in the 2026-11-29 session.)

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

- **2026-11-29 (late, #2 intro + housekeeping)** — Concept Q&A, no code reviewed. Explained the maze-from-strings helper
  (characters, not words; same format as the level file; per-test mazes; the loader is a thin wrapper over the same
  code) and confirmed `Tile[][]` replaces `int[][]` (char = file format, `Tile` = meaning; principle 2). Two design
  questions given, question rung only: where the char → `Tile` conversion lives; whether `P`/`G` are tiles or spawn
  data. Not given: either answer. Scott closed the admin bypass and turned on auto-delete head branches (on his word);
  told it isn't retroactive. Asked whether "see each test fail" is needed: dropped as a retroactive chore (the
  2026-11-28 hand mutation check already covered it), kept as a habit for new tests; stall puzzle made optional.
  Docs copied into the repo's `docs/` (uncommitted; Scott's in-progress `PacManPanel.java` change left alone).
- **2026-11-29 (assert fired, PR #7)** — Read Scott's working tree mid-experiment: `tick()` extracted with the assert,
  `Timer` commented out, `start()` running `new Thread(this::tick)` once, `invokeLater` in `main`. Assert didn't fire:
  IntelliJ run config has no VM options and `build.gradle.kts` had no JVM args; `./gradlew run -Pea` sets a Gradle
  project property, not a JVM flag. Explained the three layers (Gradle/build script, Gradle's JVM, the `run` task's
  JVM). Given: `applicationDefaultJvmArgs = listOf("-ea")` (config, not a learning answer) and `JAVA_TOOL_OPTIONS=-ea`
  for one-offs. He added the line and got `AssertionError` from `Thread-0` at `PacManPanel.java:59`; stack trace read
  together (no EDT frames). Then restored the `Timer`, merged as PR #7 (`dd07019`, merge `1c53e1b`), tree clean. Next
  up #1 closed. Nit parked: anonymous `ActionListener` could be `e -> tick()`. Still open: IntelliJ run config lacks
  `-ea`; delete `feature/assertion_for_single_threading`. Scott wondered whether Swing/threading is wasted time; answer:
  the model transfers (UI threads everywhere, Unity main thread, C#/Go concurrency), Swing specifics don't need to.
- **2026-11-29 (assert placement)** — Concept Q&A, no code reviewed. Scott asked whether Next up #1's tail is still
  worth it for a non-production project. Answer: remove `println`s + `invokeLater` yes (cheap, Swing's own rule); the
  assert is mainly valuable as the design question; measuring deferred to Phase 2. Scott's reasoning, mostly his own:
  ruled out `PacMan.move()` (JUnit calls it off the EDT; principle 3) and picked `PacManPanel`; guessed `paintComponent`,
  then corrected himself (`repaint()` only queues). Hints: "would it fire on the old code?" (my wording was loose; meant
  the equivalent call site, the old `run()` loop); `keyPressed` fails like `paintComponent`. He found `actionPerformed`
  and pushed back fairly: today it only re-checks Swing's own promise. Explained: the assert guards the rule against
  future code. Hint: what happens to an assert in `actionPerformed` when Phase 2 replaces the `Timer`? He got the purpose
  (guard the `move`/`repaint` calls against future threads). **Answer given:** it gets deleted with the `Timer`, so
  extract a panel tick method and assert there. Minor correction: `repaint()` is thread-safe; `move()` is what matters.
- **2026-11-28 (Timer landed)** — Scott fixed both findings himself before re-review: `this.timer = ...` (shadowing gone)
  and delay `16`. Swap is correct: move, paint and input all on the EDT. Not run by the reviewer. Explained: period vs
  frequency (he'd guessed 60 Hz = 1 ms); why it now runs ~25 % faster (~145 → ~187 px/s, speed is px per tick); 16 ms
  ≠ exactly 60 Hz. Explained `assert` + `-ea` (IntelliJ VM options; Gradle `applicationDefaultJvmArgs`; Gradle tests
  already enable assertions). Question left open: where should the EDT assert live, given JUnit calls `move()` off the
  EDT and the model shouldn't know Swing (principle 3)? Process: committed and pushed `34bcd8e` straight to `main`
  (code + docs mixed, `println` included). Advice: leave it, don't force-push shared history; check CI on that commit;
  don't delete a branch whose name already exists, switch to it or pick a new name. Finding: the direct push was
  accepted despite the required check, so admin bypass is on; added to Phase 0. PLAN updated: Next up #1 done except
  its tail. Open from before: `invokeLater` in `main`; the option-B read-then-clear question.
- **2026-11-28 (Timer review, uncommitted)** — Reviewed Scott's first `Timer` swap in the working tree, on `main` (not
  yet branched). Good: `javax.swing.Timer` import, `Runnable`/`run()` removed, `move()` then `repaint()`, separate
  `start()` called by the owner (`PacManFrame`) after `setVisible`. Findings, as hints only: (1) line 48 declares a
  *local* `Timer timer` that shadows the field, so `start()` will throw an NPE; hint given: "how many variables named
  `timer` are there?" (concept name "shadowing" given). (2) Delay `0`: question asked, what does 0 mean and what does it
  do to speed in px/second; pointer back to the 60 Hz reasoning. (3) `main` still builds the frame off the EDT; question
  only, pointer to `invokeLater`. Process: on `main` with code + docs changes mixed; told to `git switch -c
  fix/swing-timer-loop` (keeps uncommitted work) and commit code and docs separately. Asked whether exercises 1–3 were
  done before the swap. Not run (didn't build on device).
- **2026-11-28 (late, smoothness)** — Read `PacManPanel` (no changes). Scott asked whether option A (Timer) looks worse
  than B (`BufferStrategy`), since motion is jerky. Answer: the jerkiness is mostly not A vs B. Suspects named:
  `sleep(20)` after the work gives an uneven ~45–50 Hz tick against a 60 Hz (or 120 Hz ProMotion) display, so 3 px steps
  land as 3/3/0/3 per refresh; the race (paint mid-`move()`); `repaint()` coalescing; line 51 allocating a new image
  every frame (garbage, and duplicates `setDoubleBuffered`). Honest limit: Java2D has no reliable vsync, so even B isn't
  perfect; that's why LWJGL/LibGDX exist. Arcade Pac-Man was smooth because its step was locked to the display. Plan:
  Timer swap for correctness, then measure (new exercise), then Phase 2 timestep/interpolation. Also covered: implementing
  `KeyListener` ≠ registering (`addKeyListener`), key events go OS → window → focus manager → focus owner; option-B
  mailbox: `volatile` latest-intent fits a joystick; queue fits when every event counts; challenge left open: the
  read-then-clear race with two writers (pointer: `AtomicReference.getAndSet`). Constructors build, owners start:
  `start()` called by whoever does `new PacManPanel()`. Also: learning worry ("I'd never have found the race alone")
  answered with unknown unknowns + day-one framework questions. Not given: any `Timer` code.
- **2026-11-28 (late)** — Concept Q&A, no code reviewed. Explained the six key ideas. Scott restated the model
  correctly (Thread-0 runs `run()` → `move()`; `repaint()` posts; EDT calls `paintComponent`; torn x/y). Corrections
  given: "the thread calls `run()`", not "the run thread"; `repaint()` itself runs on Thread-0, only the paint runs on
  the EDT. Separated two issues: *starting a thread in the constructor* (leaking `this` before construction finishes)
  vs. *having a second thread at all* (the real cause of the race). Why tutorials do it: the `Runnable` game-thread
  pattern is sound with active rendering (`BufferStrategy`, drawing on your own thread) and gives timing control; mixed
  with Swing's passive `repaint()` it races, but rarely enough to look fine. Hint given (question rung only): x/y are
  not the only shared fields; the field/thread table will find the other. Advice: no big reading detour; read
  "Concurrency in Swing" only, then exercises 1–3, then the swap. Still not given: any `Timer` code.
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
