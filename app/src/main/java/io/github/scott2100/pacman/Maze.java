package io.github.scott2100.pacman;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

class Maze {

	private final Tile[][] tiles;

    public Maze(Tile[][] tiles) {
        this.tiles = tiles;
	}

    public static Maze mazeFromFile() {
		List<String> rows;
        String level = "level1";
        try(InputStream is = Maze.class.getClassLoader().getResourceAsStream("levels/" + level + ".txt")) {
			if (is == null) {
				throw new IllegalArgumentException("File not found: levels/" + level + ".txt");
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
	        rows = reader.lines().toList();

		} catch (IOException e) {
            throw new RuntimeException(e);
        }
		return mazeFrom(rows.toArray(String[]::new));
    }

    public boolean isWall(int row, int col) {
		if (row > this.tiles.length - 1) {
			row = 0;
		} else if (row < 0) {
			row = this.tiles.length - 1;
		} else if (col > this.tiles[0].length - 1) {
			col = 0;
		} else if (col < 0){
			col = this.tiles[0].length - 1;
		}
		return this.tiles[row][col] == Tile.WALL;
	}

	public boolean isDot(int row, int col) {
		return this.tiles[row][col] == Tile.DOT;
	}

	public boolean isEnergizer(int row, int col) {
		return this.tiles[row][col] == Tile.ENERGIZER;
	}

	public boolean isEmpty(int row, int col) {
		return this.tiles[row][col] == Tile.EMPTY;
	}

	public int height() {
		return this.tiles.length;
	}

	public int width() {
		return this.tiles[0].length;
	}

	public static Maze mazeFrom(String... rows){
		int rowIndex = 0;
		Tile[][] tiles = new Tile[rows.length][rows[0].length()];

		for(String row: rows){
			for (int i = 0; i < row.length(); i++) {
				tiles[rowIndex][i] = Tile.convertStringToTile(row.charAt(i));
			}
			rowIndex++;
		}
        return new Maze(tiles);
	}
}
