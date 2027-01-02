# Pac-Man: Plan

**Goal:** turn a working maze-walker into a small, clean, tested Pac-Man that looks like the real thing. Swing stays.

## Next three

1. **Harden the level loader.** Tests first: the real level is 28×31 with 240 dots and 4 energizers. Reject short or
   long rows, unknown characters and an empty maze, saying which row, column and character.
2. **Dots, score, win.** Dots disappear when eaten, the score goes up, and clearing the maze wins.
   *Question:* who knows where Pac-Man is, what's on that tile, and the score?
3. **Pac-Man comes alive.** A chomping mouth facing his direction, frozen when he stops; blinking energizers.

## Known bugs and loose ends

- Pac-Man can walk through the ghost door, and the door isn't drawn. *Question:* what's missing from `isWall(row, col)`
  if a ghost needs a different answer?
- Only `isWall` wraps; `isDot`, `isEnergizer` and `isEmpty` crash off the grid.
- `Maze(Tile[][])` keeps the caller's array. Sort this out before dots get eaten.
- No test covers the wall-drawing rule or vertical wrapping.
- `PacMan` and `PacManPanel` both own the tile size; the start position is hard-coded in the panel.
- `paintComponent` creates a new image every frame and has unused `wallLeft...` variables.
- The README is out of date (threading, window size, level file, tile names).

## Roadmap

- **Smooth motion:** fixed timestep, speed in pixels per second, interpolated drawing. Do this before ghosts.
- **One ghost:** movement code shared with Pac-Man; touching it loses.
- **Four ghosts:** a chase style each, scatter/chase modes, energizers turn the tables.
- **Lives and game states:** ready, playing, dying, level complete, game over, restart.
- **Polish:** HUD, sound, resizable window, README screenshot.

## House rules

- The model (`PacMan`, `Maze`, `Tile`, `Direction`) never imports Swing or AWT.
- Write the failing test first. For visual changes, run the game from the commit you're merging.
- One branch, one idea. Pull before you branch.
