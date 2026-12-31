# Pac-Man — Review Log

The reviewer's session notes, newest first: what was reviewed, how it was checked, which hints were given and which
answers were held back, so later reviews don't repeat hints or give answers away. Scott's own notes are in
[`LEARNING.md`](LEARNING.md); the plan is in [`PLAN.md`](PLAN.md).

- **2026-12-30 (maze drawing, re-check)** — Scott wrote all four open-side rules himself after the "fence panel per side"
  model. Verified: build clean, 12/12 test runs, headless render shows clean joined outlines. He asked why the bottom
  line is flat (reads the `drawLine` arguments as a move down). Hint given: work out the four numbers for (4,5), label
  them, see which changes; recheck the start corner. Not given: the answer. Left: ghost door undrawn, old comments and
  commented-out code, still on `main`.
- **2026-12-30 (maze drawing, WIP on `main`)** — Uncommitted `PacManPanel` wall drawing, #3 started ahead of #2. Verified:
  clean Gradle build, 12/12 test runs (none cover drawing); panel rendered headless to an image, and each wall tile's
  drawn edges compared with its open-neighbour edges: 80 of 488 match. Scott's comments show he already has the two
  questions "which tiles ask?" (answered: walls) and "what do you do with `isWall`'s answer?" (open). Findings: lines are
  drawn where neighbours *are* walls; only the left and top edges can ever be drawn; leftover probe line; edits on
  `main`. Hints given: trace of (3,3) and (4,3), four questions vs two lines, concept "a wall outline is a boundary"
  (coastline analogy). Not given: the condition, the four line coordinates, code.
- **2026-12-27 (re-check after pull, `512ec66`)** — The reviewer first reviewed a stale clone (`beeb3d5`) without fetching;
  its findings (sticking at x=39, `speed` ignored, key-array exception, two threads) are all fixed on `main`. Verified:
  clean Gradle build, 12/12 test runs; scratch harness on the real level for wall stops and the tunnel both ways.
  Mutants: x wrap, col wrap, reversal and wall stop are caught; no y wrap, y wrapped by width, and no row wrap in
  `isWall` all survive. New: Pac-Man walks through the ghost door, (260,220) DOWN → (260,300). Hints given (question
  rung): what does `move()` ask about the tile ahead, what is the answer for `-`, would a ghost want the same one;
  which maze shape turns the vertical mutants red. README is stale (threading, window size, level layout, pill names):
  left to Scott. Not given: code, or the shape of the door fix.
- **2026-12-18 (docs restored, isWall refactor)** — The old folder was deleted; Scott re-cloned into
  `~/personal-projects/pacman`. Code recovered from the reviewer's staged copies; he then merged PR #9 (`a7d9760`,
  tunnel wrap + setters removed). Docs restored from the reviewer's copies (this log lost its 2026-12-17 entries;
  summary below). His `isWall` refactor: two `floorMod` lines. First version wrapped row by `width()` and col by
  `height()` (swapped; tests passed by luck on the 4×3 maze); then a `width() − 1` detour (size vs last index,
  explained with a table; he was annoyed not to find it himself; told that writing down values is how debugging
  works). Final: row by `height()`, col by `width()`, no `−1`: correct, all 15 harness checks pass. LEFT wrap case
  commented out in the test; told to restore it (it passes). Also discussed: "works but amateur" frustration; tips
  given (second-pass checklist, write first then compare, small green refactors, Beck/Ousterhout/Fowler).
- **2026-12-17 (summary, entries lost)** — `isWall` never needs `PacMan` (it gets the coordinates asked about; a
  Maze → PacMan dependency avoided); two jobs: the maze answers for any (row, col), `PacMan` wraps its own pixel x;
  row 1 / col −1 → col 27 is `#`, so one wrap rule also handles solid edges (the renderer will ask); the position
  wrap needs no wall check; pixels vs tiles; floorMod misconception (44 mod 80 = 44, not 0) corrected with a table
  and `jshell`; first wrap used tiles as the modulus and passed by luck (1-px sub-steps); `>` vs `>=`; LEFT crashed
  via `col = length`; then `floorMod` everywhere, both directions green.
- **2026-12-14 22:57 (docs split)** — Scott asked whether LEARNING.md is for him or for the reviewer. Answer: both,
  drifted toward the reviewer. Split: this log moved here verbatim; LEARNING.md rewritten for Scott (open questions,
  key ideas grouped by topic including everything since the threads track, exercises, reading), written without
  answers to open questions. PLAN links updated.
- **2026-12-14 22:39 (tests re-check)** — Setter refactor now right: plain-Java run of all 10 old test runs passes
  with the original start positions (40,20 / 40,60 / 40,20 / 20,60 / 40,40). Nit: two tests assign the leftover
  `pacman` field, the others use locals. Tunnel test now asserts (0,20) after 21 moves at speed 3 from x=20: hint to
  recompute by hand (20 + 63 = 83 in a maze 80 px wide). `isWall` guard now compares the right dimensions but labels
  are swapped, negatives unchecked, and it still indexes after printing. Advice on pushing: setter refactor green →
  its own branch/PR; tunnel test + `isWall` stay local until green; docs on their own branch.
- **2026-12-14 (tunnel test + setter removal, WIP on `main`)** — `git log` checked: still `50a9a9a`, uncommitted
  setter removal + tunnel test + `isWall` bounds attempt mixed on `main`. Ran a plain-Java copy of the tests on his
  code: the first two tests NPE (`pacman` field never built now); `testNoStallOnCornerTurns` moved to (20,60) instead
  of the old (40,20) → 47,60 not 60,27; wall test moved to (40,60) instead of (40,40) → RIGHT/LEFT fail (60,60 /
  20,60). Lesson: the unchanged expectations caught the setup mistakes (tests bite). New tunnel test: red for the
  right reason (AIOOBE index 4 from the look-ahead) but has no assertion, so any non-crashing behaviour would pass;
  41 moves unexplained. `isWall` guard: compares `col` to row count and `row` to column count, `>` not `>=`, no
  negatives, `println` in the model, then indexes anyway. Scott's plan: set x to "the opposite column". Hints: the
  setter is gone (assign inside `PacMan`); "opposite column" is modulo width (plan already names `floorMod`); the
  crash is the look-ahead from col 3, so wrapping the position alone won't turn this test green. Not given: code.
- **2026-12-13 21:27 (where does out-of-bounds live?)** — Scott proposed checking bounds in movement (wrap first,
  then `isWall`), keeping `isWall` a pure wall check. Answer: split into two questions. Moving his position across the
  edge is movement's job (his instinct, right). But "what's at col −1?" is a question about the maze, and it's asked
  *before* he's out of bounds (look-ahead from col 0). Arguments against movement-only: every caller (ghosts, ghost
  targeting, the 3b renderer's neighbour checks) must repeat the guard; which edges wrap is level data the maze owns.
  His option noted as valid with a guard in one shared helper. Decision left to him. Question: list every place that
  will ask about a neighbouring tile by Phase 4.
- **2026-12-13 20:14 (MVC for games?)** — Concept Q&A, no code. Scott asked whether this is MVC and whether MVC fits
  games. Answer: the split is real (model = `PacMan`/`Maze`/`Tile`/`Direction`; `PacManPanel` = view + controller +
  loop driver, like Swing's own merged UI delegates). Games keep the separation but not classic MVC's shape: loop-driven
  and redraw every frame instead of observer-driven, input buffered and applied in `update()` (his `queuedDirection`
  already is this). Engines use entity-component/ECS; MVC/MVVM survives in game UI; networked games make the split
  literal (server sim, client views). Universal part: separation + dependency direction (view → model, never back).
  Variants named: MVP, MVVM, unidirectional (Elm/Redux), ECS; web "MVC" differs again. Question left open: when Key
  Bindings arrive, where does the controller live, and what does it hand to the model?
- **2026-12-13 20:04 (animation track)** — Scott asked whether the plan covers proper animation: only one Polish line.
  He wants polish and smooth motion to set the project apart. Added Phase A (animation and feel) running alongside
  Phases 3–5: A1 Pac-Man comes alive (measure, view-side animation clock, chomping arc facing his direction, frozen when
  stopped, blinking energizers), A2 smooth motion (fixed timestep, px per second, render interpolation, re-measure),
  A3 ghosts, A4 moments (death, READY!, pop-ups, level flash). Measuring and the timestep moved out of Phase 2. Next up
  now: tunnel, loader, maze drawing, A1, dots/score, A2, ghost. Questions given (question rung only): time vs distance
  for the chomp; who owns the mouth angle; what `move()` must remember for interpolation; interpolating across the
  tunnel wrap; whose clock starts the frightened flash; how the state machine learns the death animation is done.
  Not given: answers or code.
- **2026-12-13 20:00 (plan vs code)** — Scott pointed out the plan still listed #2 as open: right. He'd committed
  `04bd982` and merged PR #8 (`50a9a9a`) at 19:53, and the 19:46–19:56 reviews hadn't checked `git log`, so the plan
  was updated against a stale picture (reviewer's miss). Re-read all code on `main`: rename done (`isDot`,
  `isEnergizer`), `Tile` chars now match the switch (constructor still drops them), `SPACE` gone, panel size fixed (also
  fixes the old swapped width/height). New **High**, verified in a `javac` harness: walking left into the row-14 tunnel
  throws `ArrayIndexOutOfBoundsException` (index −1) at x=0, so the old edge-of-grid weak point is now reachable.
  PLAN rewritten: #2 done; Next up is now tunnel/edges (#1), harden the loader (#2), draw a proper maze (#3), dots
  and score (#4), movement class + ghost (#5). Added principle 12, validate at the boundary. Docs in `docs/` are
  uncommitted on `main`: told to branch for them. Lesson for the reviewer: check `git log`/`status` every review.
- **2026-12-13 19:46 (review, #2 nearly done)** — Gradle can't run on device (wrapper download blocked); compiled
  `Maze`/`Tile`/`PacMan`/`Direction` with plain `javac` in a scratch harness: `level1.txt` loads 28×31, 240 dots,
  4 energizers; `testMazeFromGrid` asserts all true; an all-`WALL` mutant now fails it (test bites); old movement
  setup still stops at x=60. Q&A before: real names dots/energizers (Popeye origin, paku-paku), concept named:
  ubiquitous language. Findings: rename half done (`isPill`/`isPellet` vs `DOT`/`ENERGIZER`); enum constructor chars
  still contradict the switch, `SPACE` unused (principle 2); ragged rows (question: `"#."` in the middle → `null`
  tile → `isWall` false → walkable hole); unknown-char error lacks row/col; no test for the loader or for the throw;
  maze test lives in `PacManTest`. Concept: validate at the boundary. Suggested: commit now (code, then docs;
  `git add` the untracked resources). Question asked: how many places to add a tile type? Scott: 4 (file, maze, panel,
  enum). Answer: file and drawing are legitimate; `Tile` is really 2 today; `Maze` needing an `isX` per type is the
  smell (question: what would a caller need to ask "what's here?" for any type?). Not given: `tileAt`. PLAN updated
  (project and repo `docs/`).
- **2026-12-13 18:53–19:15 (quick reviews)** — Classpath loading done well by Scott: class loader +
  `getResourceAsStream`, null check, try-with-resources, UTF-8, `lines().toList()`, `toArray(String[]::new)`. He
  converted the test grid to strings himself. Findings along the way: switch didn't know `o`/space/`-` (throws inside
  a static initializer → game won't start), `.` mapped to `EMPTY` so no dots; nested try; "File not found" without
  the name. 19:05: switch complete, try flattened, panel size × `tileSize`. Scott asked whether a level-name variable
  is YAGNI: right instinct; a parameter isn't stored state; a local puts the name in the error message. 19:15: `.` →
  `PILL`, `o` → `PELLET`, `isPellet` drawn; hints: test now red (expectation vs code), enum chars contradict the
  switch (principle 2), big pellet off-centre, names don't say which is big. Not given: code.
- **2026-12-13 18:01 (file loading)** — `int[][]` gone, `Maze(Tile[][])` only, `tiles` no longer static,
  `height/width` from tiles, panel loads via `Maze.mazeFromFile()`. Shape confirmed right (read lines → same
  `mazeFrom`, thin wrapper). Hints: `String.valueOf(rows)` makes one `"[..., ...]"` string; `Path.of(...)` is
  relative to the working dir and isn't a file inside a jar — concept named: classpath resource; tile names vs file
  meaning; panel sizes in tiles used as pixels; unused import. Follow-up Q&A: ship levels in the jar (game content;
  player levels external); browsers have no disk, so classpath resources port better; concept named: ports and
  adapters. Not given: `getResourceAsStream`/`toArray` code.
- **2026-12-13 (migration worry, static)** — `mazeFrom` working in shape: static, sized from input, two loops,
  `Tile.convertStringToTile(char)` with a throwing switch. Findings: **High** `private static Tile[][] tiles`; old
  callers passed `null` tiles (NPE); `height/width` read `grid`; test joined rows with `+`. Scott worried the swap needs
  a big refactor: only two `new Maze(...)` call sites; two green paths described (move callers to strings, or a
  temporary int→`Tile` bridge). Concept: "make the change easy, then make the easy change" (Beck). Scott pushed back
  on static ("only one maze"): every test builds its own, level 2/restart build new ones, last one wins for all.
  Hint (question): simplest wrong `mazeFrom` that passes the test? On request, converted the panel's `int[][]` to
  strings and wrote `app/src/main/resources/levels/level1.txt` (arcade 28×31, PLAN format, checked by script; no
  `P`/`G`, so design question 2 stays open).
- **2026-12-12 (#2 direction check, WIP)** — Uncommitted `Maze`/`Tile` on `main`. Verdict: right direction on `Tile`
  (each tile carries its char, answering design question 1), wrong shape on `Maze` (instance `mazeFrom`, three grids,
  `row.isWall()`). Reviewer over-gave once (a full example test with static `Maze.mazeFrom`); Scott pushed back — keep
  to hints. He then proposed loop → char → `Tile` → `Tile[][]`: confirmed. Hints: two loops; size the array first;
  let `Tile` answer "which tile is this char?" (on `Tile`, not `Direction`; static, not per-constant). Process: branch
  first (he did: `feature/maze-from-strings`).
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
