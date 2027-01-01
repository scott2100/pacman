# Pac-Man — What I'm Learning

Ideas I've picked up building this, questions I'm still working on, and what to read. The work itself is in
[`PLAN.md`](PLAN.md).

---

## Open questions

Answer in my own words before or while coding. Step-specific questions sit with their step in the plan.

- **Spawn points.** `P` and `G` could go in the level file, but are they tiles? What's under Pac-Man's start position?
  Once parsed, where does "Pac-Man starts here" go?
- **One query instead of many.** What would a caller need to ask `Maze` to learn "what's here?" for any tile type?
- **Where does the controller live** once Key Bindings replace `KeyListener`, and what should it hand to the model: a key
  code, a `Direction`, or something else?
- **Empty maze.** `floorMod(x, 0)` throws. Should a maze with no rows be allowed to exist, and where's the one place to
  stop it?

---

## Key ideas

### Design

- **One source of truth.** When a fact lives in two places (a character in the enum constructor *and* in a switch), they
  drift apart and disagree.
- **`static` means "belongs to the class", not "there's only one".** The game has one maze, but the tests build a dozen; a
  `static` grid makes the last one built win for all of them.
- **Constructors build; setters invite teleporting.** If only tests need a setter, the constructor can do the job.
- **Ubiquitous language.** Use the domain's own words (`DOT`, `ENERGIZER`), so reading about the real game maps onto the
  code.
- **Ports and adapters.** Keep "where data comes from" apart from "what it means". `Maze.mazeFrom(String...)` is the core;
  a test's strings or a level file are small loaders that feed it.
- **Validate at the boundary.** Check outside data once, where it enters, with errors that say what and where. The
  stronger form is **parse, don't validate**: make a type that can't exist unless it's valid, so having a `Maze` is
  itself the proof that the grid is good.
- **Not every bad input needs handling.** Ask who writes the input, and whether it fails loudly or quietly.
- **Model and view.** The view knows the model; the model never knows the view. That's the part shared by MVC and all its
  cousins.
- **Games bend MVC.** Classic MVC reacts to events. A game is a loop: input is recorded, applied in the next update
  (`queuedDirection`), and the whole screen is redrawn.
- **Count the cases before writing ifs.** Four yes/no neighbours make 16 shapes. Splitting the problem into independent
  parts (one line per open side) needs only four rules.
- **Method or class?** Does it need to remember something between calls? Would it change for a different reason than the
  code around it? Methods that share the same parameters are often a class waiting to be named.
- **Make it work, make it right, make it fast**, in that order. At the *second* similar `if`, ask whether it's one rule
  or many.
- **Make the change easy, then make the easy change.** A big migration is a series of small green steps.
- **YAGNI.** Don't build level switching before there's a level 2.

### Testing

- **Watch it go red first.** A test I've never seen fail proves nothing. It has to be red for the bug I'm fixing.
- **No assertion, no test.** It would only catch crashes.
- **What's the simplest wrong code that would still pass?** If "every tile is a wall" passes, the test is too weak.
- **Work out expected values by hand**, never by running the code under test.
- **Each test arranges what it needs.** Whatever the test is *about* stays visible in the test.
- **Lean on the compiler.** Delete the setter, and the errors are the list of callers to fix. Fix the setup, never the
  expected numbers.

### Game development

- **Simulation vs presentation.** Fix simulation bugs in the simulation, not with drawing tricks. Animation frames and
  blink timers belong to the view.
- **Events vs states.** A tile centre is an event you can step over at speed 3. Sub-step or check for crossings; don't
  test for exact equality.
- **Size vs last index.** A maze 4 wide has columns 0–3. Wrap by the *size*: `floorMod(col, width())` gives exactly the
  valid indexes.
- **Wrapping keeps the overshoot.** You come out as far past the edge as you went in. That's a remainder:
  `floorMod(83, 80)` = 3, `floorMod(80, 80)` = 0, `floorMod(-3, 80)` = 77.
- **Px per tick isn't speed.** Speed in px/s = px per tick × ticks per second, and ticks vary. Move by elapsed time.
- **Smooth motion = the same step on every screen refresh.** Jerkiness is usually uneven timing. 60 Hz is 16.67 ms; a
  16 ms timer is 62.5 Hz.

### Threads and Swing

- **The caller decides the thread, not the class.** A `Runnable` is not a thread.
- **The event dispatch thread (EDT) is a loop that Swing runs.** It delivers input and paint events. `repaint()` only
  queues a request on it.
- **Two threads + shared fields + no coordination = a data race.** Games prefer one thread and one loop:
  input → update → draw.
- **Logic bugs are found by tests; structural bugs by knowing the rules.**
- **Print to explore, assert to enforce.** An `assert` guards a rule against future code. It's off unless the JVM gets
  `-ea`, so watch it fire once.
- **Put the guard on the part that stays** (the panel's `tick()`), not the part I'll swap (the timer).
- **Read the thread off a stack trace.** No `EventDispatchThread` frames means it's not the EDT.
- **Day-one questions for any framework:** what threads exist, who calls my code and on which one, what may I touch from
  where?

### Java

- **`/` and `%` round toward zero:** `-1 / 20` is `0`, `-1 % 20` is `-1`. `Math.floorDiv` and `Math.floorMod` round down.
- **`"###" + "#.#"` is one string.** Varargs need commas.
- **`String.valueOf(list)`** gives `"[a, b]"`. `list.toArray(String[]::new)` gives an array.
- **Enum constants exist exactly once**, so compare with `==`.
- **Classpath resources, not file paths.** `Path.of(...)` depends on where the program was started, and inside a jar
  there's no file at all.
- **An exception in a `static` initializer** surfaces as `ExceptionInInitializerError`, wrapping the real one.

### Git

- **Branch before editing.** `git switch -c <name>` keeps uncommitted work.
- **One commit, one reason.** Code and docs go in separate commits.
- **Check `git fetch`, `git log` and `git status`** before trusting what I think the state is.
- **Commit early on a branch, tidy later.** Uncommitted work lives in exactly one folder.
- **The second pass, before committing:** say what it does in one sentence; look for anything stated twice, the edges
  (0, −1, last, empty), leftovers, names.
- **Throwing work away doesn't need a commit.** `git restore .` discards it; `git stash` parks it.
- **Don't force-push shared history.**

---

## Exercises

- [ ] **Measure the jerkiness.** It's the first item of step 2 in the plan.
- [ ] *(optional)* **See the event loop.** Put a breakpoint in `keyPressed` and read the stack down to
  `EventDispatchThread.pumpEvents`.
- [ ] *(optional)* **Slow motion.** Run at 500 ms per tick and watch the sub-stepping.

---

## Reading

**When the plan gets there**
- Step 2: Robert Nystrom, *Game Programming Patterns* (Game Loop, Update Method, State, Component).
- Step 4: Glenn Fiedler, "Fix Your Timestep!".
- Step 5: Jamey Pittman, *The Pac-Man Dossier* (ghost targeting and modes).

**To dip into**
- John Ousterhout, *A Philosophy of Software Design*.
- Kent Beck, *Tidy First?*; Martin Fowler, *Refactoring*.
- Alexis King, "Parse, don't validate" (Haskell examples, but the idea is the point).
- Oracle Java Tutorial, "Concurrency in Swing"; Brian Goetz, *Java Concurrency in Practice*, chapters 1–3.
