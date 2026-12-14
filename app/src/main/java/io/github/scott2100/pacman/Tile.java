package io.github.scott2100.pacman;

enum Tile {
    DOT('.'), WALL('#'), EMPTY(' '),
    ENERGIZER('o'), GHOST_DOOR('-');

    Tile(char p) {
    }

    public static Tile convertStringToTile(char character){
        return switch (character) {
            case '#' -> WALL;
            case '.' -> DOT;
            case 'o' -> ENERGIZER;
            case ' ' -> EMPTY;
            case '-' -> GHOST_DOOR;
            default -> throw new IllegalStateException("Unexpected value: " + character);
        };
    }
}