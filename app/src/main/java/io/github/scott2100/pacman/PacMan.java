package io.github.scott2100.pacman;

class PacMan {
	private int pacmanX;
	private int pacmanY;
	private final int speed;
	private final int size;
	private Direction direction = Direction.STOPPED;
	private Direction queuedDirection = Direction.STOPPED;
	private final Maze maze;

	public void move() {
		for (int i = 0; i < this.getSpeed(); i++) {
			if (this.direction.opposite() == this.queuedDirection) {
				this.direction = this.queuedDirection;
			}

			if (isPacmanIsLinedUpWithTile()) {
				if (getNextTileType(queuedDirection) != Tile.WALL
						&& getNextTileType(queuedDirection) != Tile.GHOST_DOOR) {
					this.direction = this.queuedDirection;
				}

				if (getNextTileType(direction) == Tile.WALL
						|| getNextTileType(direction) == Tile.GHOST_DOOR) {
					this.direction = Direction.STOPPED;
				}
			}

			this.pacmanX = this.getPacManX() + direction.getDx();
			this.pacmanY = this.getPacManY() + direction.getDy();
			this.pacmanX = Math.floorMod(this.pacmanX, (maze.width() * size));
			this.pacmanY = Math.floorMod(this.pacmanY, (maze.height() * size));
		}
	}

	public boolean isPacmanIsLinedUpWithTile(){
		return this.getPacManX() % this.getSize() == 0 && this.getPacManY() % this.getSize() == 0;
	}

	public Tile getNextTileType(Direction d){
		return maze.getTileAtCoordinate(getNextTileCoordinate(this.getPacManY(), d.getDy()),
				getNextTileCoordinate(this.getPacManX(), d.getDx()));
	}

	public int getNextTileCoordinate(int coordinate, int delta){
        return getAdjustedCoordinate(coordinate) + delta;
	}

    public PacMan(int x, int y, int size, int speed, Maze maze) {
		this.pacmanX = x;
		this.pacmanY = y;
		this.size = size;
		this.speed = speed;
		this.maze = maze;
	}

	public int getSpeed() {
		return this.speed;
	}

	public int getPacManX() {
		return pacmanX;
	}

	public int getPacManY() {
		return pacmanY;
	}

	public void setQueuedDirection(Direction queuedDirection) {
		this.queuedDirection = queuedDirection;
	}

	public int getSize() {
		return size;
	}

	public int getAdjustedCoordinate(int coordinate) {
		return coordinate / this.getSize();
	}
}
