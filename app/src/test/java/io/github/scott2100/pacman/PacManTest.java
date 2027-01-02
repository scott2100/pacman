package io.github.scott2100.pacman;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

public class PacManTest {

    private PacMan pacman;
    private Maze maze;

    @BeforeEach
    public void setup() {
        maze = Maze.mazeFrom(
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "###.#",
                "#####"
        );
    }

    @Test
    public void testReverseMovementInTheMiddleOfATileRightToLeft() {
        PacMan pacman = new PacMan(40, 20, 20, 1, maze);
        pacman.setQueuedDirection(Direction.RIGHT);

        for (int i = 0; i < 5; i++) {
            pacman.move();
        }
        pacman.setQueuedDirection(Direction.LEFT);
        pacman.move();
        assertEquals(44, pacman.getPacManX());
        assertEquals(20, pacman.getPacManY());

    }

    @Test
    public void testShouldNotTurn90DegreesWhenNotCenteredOnTile() {
        PacMan pacman = new PacMan(40, 20, 20, 1, maze);
        pacman.setQueuedDirection(Direction.RIGHT);

        for (int i = 0; i < 5; i++) {
            pacman.move();
        }
        pacman.setQueuedDirection(Direction.UP);
        pacman.move();
        assertEquals(46, pacman.getPacManX());
        assertEquals(20, pacman.getPacManY());
    }

    @Test
    public void testShouldTurnAtTileCentreWhenCrossingItMidTick() {
        PacMan pacman = new PacMan(40, 60, 20, 3, maze);
        pacman.setQueuedDirection(Direction.RIGHT);

        for (int i = 0; i < 6; i++) {
            pacman.move();
        }
        pacman.setQueuedDirection(Direction.UP);
        for (int i = 0; i < 3; i++) {
            pacman.move();
        }

        assertEquals(60, pacman.getPacManX());
        assertEquals(53, pacman.getPacManY());

    }

    @Test
    public void testNoStallOnCornerTurns() {
        pacman = new PacMan(40, 20, 20, 3, maze);
        pacman.setQueuedDirection(Direction.RIGHT);

        for (int i = 0; i < 6; i++) {
            pacman.move();
        }
        pacman.setQueuedDirection(Direction.DOWN);
        for (int i = 0; i < 3; i++) {
            pacman.move();
        }
        assertEquals(60, pacman.getPacManX());
        assertEquals(27, pacman.getPacManY());
    }

    @Test
    public void testBufferedTurnWorksCorrectly() {
        pacman = new PacMan(20, 60, 20, 3, maze);
        pacman.setQueuedDirection(Direction.RIGHT);

        pacman.move();

        pacman.setQueuedDirection(Direction.DOWN);
        for (int i = 0; i < 13; i++) {
            pacman.move();
        }
        assertEquals(60, pacman.getPacManX());
        assertEquals(62, pacman.getPacManY());
    }

    @ParameterizedTest
    @CsvSource({
        "UP, 40, 20",
        "DOWN, 40, 60",
        "RIGHT, 60, 40",
        "LEFT, 20, 40"
    })
    void testMovingInAnyDirectionHitsAWall(Direction direction, int x, int y){
        PacMan pacman = new PacMan(40, 40, 20, 3, maze);
        pacman.setQueuedDirection(direction);

        for(int i = 0; i < 20; i++){
            pacman.move();
        }
        assertEquals(x, pacman.getPacManX());
        assertEquals(y, pacman.getPacManY());
    }

    @Test
    public void testMazeFromGrid(){
        Maze maze = Maze.mazeFrom("###",
                "#.#",
                "# #");
        assertTrue(maze.isWall(0,0));
        assertTrue(maze.isEmpty(2, 1));
        assertTrue(maze.isDot(1,1));
    }

    @ParameterizedTest
    @CsvSource({
            "RIGHT, 23, 20",
            "LEFT, 57, 20"
    })
    void testMovingOffMazeEdgeWrapsAround(Direction direction, int x, int y){
        Maze maze = Maze.mazeFrom(
                "####",
                       "    ",
                       "####");
        PacMan pacman = new PacMan(40, 20, 20, 3, maze);
        pacman.setQueuedDirection(direction);

        for(int i = 0; i < 21; i++){
            pacman.move();
        }

        assertEquals(x, pacman.getPacManX());
        assertEquals(y, pacman.getPacManY());
    }
    @ParameterizedTest
    @CsvSource({
            "DOWN, 40, 20"
    })
    void testPacmanCantPassThroughGhostDoor(Direction direction, int x, int y){
        Maze maze = Maze.mazeFrom(
                "####",
                "    ",
                "  - ",
                "####");
        PacMan pacman = new PacMan(x, y, 20, 3, maze);
        pacman.setQueuedDirection(direction);

        for(int i = 0; i < 10; i++){
            pacman.move();
        }

        assertEquals(x, pacman.getPacManX());
        assertEquals(y, pacman.getPacManY());
    }

    @Test
    void testPacmanCantPassThroughGhostDoorWhenTurningDown(){
        Maze maze = Maze.mazeFrom(
                "####",
                "    ",
                "##-#",
                "####");
        PacMan pacman = new PacMan(20, 20, 20, 3, maze);
        pacman.setQueuedDirection(Direction.RIGHT);
        pacman.move();
        pacman.setQueuedDirection(Direction.DOWN);

        for(int i = 0; i < 13; i++){
            pacman.move();
        }

        assertEquals(62, pacman.getPacManX());
        assertEquals(20, pacman.getPacManY());
    }
}
