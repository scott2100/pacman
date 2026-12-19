# Pac-Man — What I'm Learning

My notes: the ideas I've picked up building this, the questions I'm still working on, and what to read next. The plan
of work is in [`PLAN.md`](PLAN.md). The reviewer's session notes (which hints were given, what was held back) are in
[`REVIEW-LOG.md`](REVIEW-LOG.md); I don't need to read those.

---

## Open questions I'm working on

Questions, not tasks. Answer them in my own words before or while coding.

- **Empty maze.** `floorMod(x, 0)` throws. Should a maze with no rows or columns be allowed to exist at all, and where
  is the one place to stop it?
- **Spawn points.** `P` and `G` would go in the level file, but are they tiles? What's under Pac-Man's start position?
  Once parsed, where does "Pac-Man starts here" go?
- **One query instead of many.** `Maze` has an `isX` method per tile type. What would a caller need to ask "what's
  here?" for any type?
- **Where does the controller live** once Key Bindings replace `KeyListener`, and what should it hand to the model: a key
  code, a `Direction`, or something else?
- **Animation.** Should the mouth chomp with *time* or with *distance moved*? Who owns the current mouth angle? (More
  questions for each animation block are in PLAN Phase A.)
- *(optional puzzle)* Why does the stall test only go red when the wall check runs before the turn check **and** the
  wall stop wastes the sub-step, but not with either change alone?
- *(optional)* Why did the four 1-px tests still pass unchanged after sub-stepping?

---

## Key ideas

### Design and architecture

- **One source of truth.** Every fact is stored once, in one form. When the same thing lives in two places (an `int[][]`
  and a `Tile` enum; a character in the enum constructor *and* in a switch), they drift apart and disagree.
- **`static` means "belongs to the class", not "there's only one".** A `static` field is shared by every object of that
  class. Even if the game has one maze, the tests build a dozen, and a `static` grid makes the last one built win for
  all of them. If each object should have its own copy, the field isn't `static`.
- **Constructors build; setters invite teleporting.** If only tests need a setter, the constructor can probably do the
  job. Removing the setter means nothing in the game can move Pac-Man behind his back.
- **Ubiquitous language.** Name things in code the way the domain does: `DOT` and `ENERGIZER`, because that's what the
  arcade and *The Pac-Man Dossier* call them. Then reading about the real game maps straight onto the code.
- **Ports and adapters.** Keep "where data comes from" apart from "what it means". `Maze.mazeFrom(String...)` is the
  core; a test's strings, a level file, or a future web request are each a small loader that produces lines and hands
  them over. Swapping platforms then only touches the small part.
- **Validate at the boundary.** Check outside data (level files, later input and config) once, where it enters, with
  errors that say exactly what and where (row, column, character). Code inside can then trust it.
- **Classpath resources, not file paths.** `Path.of("...")` is relative to wherever the program was started, and inside
  a jar there's no file at all. Files in `src/main/resources` ship with the app and are read through the class loader.
  Levels that are part of the game ship in the jar; levels players make would live outside it.
- **YAGNI ("you aren't gonna need it").** Don't build level switching before there's a level 2. A method parameter
  isn't stored state, so passing a name in later is cheap.
- **Model and view.** The model (`PacMan`, `Maze`, `Tile`, `Direction`) is what's true; the view is how it's shown.
  Dependencies point one way: the view knows the model, the model never knows the view. That's the universal part of
  MVC and all its cousins (MVP, MVVM, Elm/Redux, ECS).
- **Games bend MVC.** Classic MVC is event-driven: the model changes, then notifies the views. A game is loop-driven:
  the world moves every tick and the whole screen is redrawn every frame. Input is recorded and applied in the next
  update (`queuedDirection` already works this way). Engines use entity-component designs for the game world; MVC-style
  patterns survive in game UI and menus.
- **Make the change easy, then make the easy change** (Kent Beck). A big migration is a series of small steps where
  the tests stay green after each one, not one giant refactor.

### Testing

- **Write the test first, and watch it go red.** A test you've never seen fail proves nothing. A compile error or an
  exception counts as red, as long as it's red *for the bug you're fixing*.
- **A test needs an assertion.** A test with no assert only catches crashes; once the crash is fixed it passes whatever
  the code does.
- **Ask: what's the simplest wrong code that would still pass?** If "every tile is a wall" passes your maze test, the
  test doesn't check enough.
- **Work out expected values by hand**, never by running the code under test. Pick inputs so the expected value is one
  you can explain in a sentence.
- **Each test arranges what it needs.** Shared setup keeps only what's really shared (like the maze). A small helper in
  the test class can fill in the boring values, but whatever the test is *about* stays visible in the test itself.
- **Leaning on the compiler.** Make the change you want (like deleting setters), and the compile errors become the list
  of callers to fix. Behaviour mustn't change: fix the setup, never the expected numbers. When the unchanged numbers
  fail, they've caught a mistake (they caught three when the setters went).

### Game development

- **Simulation vs presentation.** "What happens" and "what it looks like" are separate. Simulation bugs get fixed in
  the simulation, not hidden by drawing tricks.
- **Events vs states.** A tile centre is an event you can step over at speed 3. Check crossings, or sub-step, rather
  than testing for exact equality.
- **Size vs last index.** Indexes count from 0, sizes from 1: a maze 4 wide has columns 0–3, so the last index is
  size − 1. Wrap by the *size* (`floorMod(col, width())`): its results are exactly the valid indexes.
- **`x % n` for 0 ≤ x < n is x itself** (it's division that gives 0). `floorMod(83, 80)` = 3, `floorMod(80, 80)` = 0,
  `floorMod(−3, 80)` = 77. Check in `jshell` when unsure.
- **Wrapping keeps the overshoot.** Walking off one edge doesn't snap you to the other; you come out as far past the
  edge as you went in. That's a remainder, which is why the answer is modulo the maze width.
- **Speed in px per tick isn't speed.** A tick isn't always the same length, so movement should advance by elapsed time
  (fixed timestep), and drawing can interpolate between steps for smooth motion.
- **Animation lives on the view side.** Frames, blink timers and interpolation belong to the view; the model only
  exposes facts (position, direction, moving or stopped, timers).

### Threads and the Swing event loop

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
- **An assert guards a rule against future code.** An assert I've never seen fire proves nothing, same as a test I've
  never seen go red. (My first run "passed" only because `-ea` wasn't reaching the JVM.)
- **Put the guard on the seam that stays, not the part you'll swap.** The loop driver (`Timer`, thread, fixed timestep)
  gets replaced; the panel's own tick method survives every replacement.
- **A flag only works if something on the other end reads it.** `./gradlew run`: `-P`/`-D` go to Gradle and the build
  script; `JAVA_OPTS`/`GRADLE_OPTS` to Gradle's JVM; `-ea` for the game has to go in the `run` task
  (`applicationDefaultJvmArgs`). `JAVA_TOOL_OPTIONS` reaches every JVM (one-off use).
- **Read the thread off a stack trace.** `Thread.run` → `tick` with no `EventDispatchThread` frames = not the EDT.
- **Day-one questions for any framework:** what threads exist, who calls my code and on which thread, what may I touch
  from where? (The same questions apply to Unity's main thread, WPF's UI thread, Android's main looper and the browser's
  event loop.)

### Java details

- **`+` joins strings at compile time.** `"###" + "#.#"` is one string; varargs need commas.
- **`String.valueOf(list)`** gives `"[a, b, c]"`, brackets and all. `list.toArray(String[]::new)` gives an array.
- **Enum constants exist exactly once**, so compare them with `==`.
- **Integer division and `%` round toward zero:** `-1 / 20` is `0` and `-1 % 20` is `-1`. `Math.floorDiv` and
  `Math.floorMod` round down instead.
- **Off-by-one at the edge:** an array of length 28 has indexes 0–27, so index 28 is already out of bounds.
- **Exceptions in a `static` initializer** surface as `ExceptionInInitializerError`, wrapping the real error, before
  any window appears.

### Git and process

- **Branch before you start editing.** `git switch -c <name>` keeps uncommitted work.
- **One branch, one idea; one commit, one reason.** Code and docs in separate commits; unrelated changes on separate
  branches.
- **Check `git log` and `git status` before you trust what you think the state is.** (Applies to reviewers too.)
- **Uncommitted work lives in exactly one folder.** A local commit on a branch, even a messy one, survives deleting or
  re-cloning; uncommitted changes don't. Commit early on a branch, tidy later.
- **The second pass.** When it works, before committing: one sentence for what it does, anything stated twice, the
  edges (0, −1, last index, empty), leftovers (prints, stale comments, commented-out code), names.
- **Don't force-push shared history.**

---

## Exercises

- [ ] **Measure the jerkiness.** Log tick intervals with `System.nanoTime()` (min/avg/max over ~100 ticks) and count
  ticks vs paints per second. Now the first item of PLAN Phase A1.
- [ ] *(optional)* **See the event loop.** Put a breakpoint in `keyPressed` and read the stack down to
  `EventDispatchThread.pumpEvents`. Compare with the `AssertionError` trace from `Thread-0`.
- [ ] *(optional)* **Field/thread table.** For every field `move()` touches: who writes it, who reads it, and on which
  thread (old code vs new). The old race can be run with `git switch --detach 678a13c`.
- [ ] *(optional)* **Slow-motion mode** (500 ms per tick). Good for *seeing* sub-stepping vs the naive stride at speed 3.
- [x] Swap to `Timer` (`34bcd8e`); remove the `println`s (`9953fe8`); EDT assert in `tick()` seen firing, `-ea`,
  `invokeLater` in `main` (PR #7).

---

## Reading

- Oracle Java Tutorial → "Concurrency in Swing".
- Robert Nystrom, *Game Programming Patterns* → "Game Loop", "Update Method", "Observer", "State", "Component".
- Glenn Fiedler, "Fix Your Timestep!" (PLAN Phase A2).
- Jamey Pittman, *The Pac-Man Dossier* (Phase 4: ghost targeting and modes).
- Optional: Brian Goetz et al., *Java Concurrency in Practice*, chapters 1–3 and 9.
- Kent Beck, *Tidy First?*; John Ousterhout, *A Philosophy of Software Design*; Martin Fowler, *Refactoring* (dip in).
- Mutation testing: PIT (pitest.org) automates the "break it on purpose" check done by hand in reviews.
