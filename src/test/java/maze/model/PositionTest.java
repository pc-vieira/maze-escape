package maze.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void constructorStoresValuesCorrectly() {
        Position p = new Position(3, 5);

        assertEquals(3, p.getX());
        assertEquals(5, p.getY());
    }

    @Test
    void gettersReturnCorrectValues() {
        Position p = new Position(10, -4);

        assertEquals(10, p.getX());
        assertEquals(-4, p.getY());
    }

    @Test
    void moveReturnsNewPosition() {
        Position p = new Position(2, 2);
        Position moved = p.move(3, -1);

        assertEquals(5, moved.getX());
        assertEquals(1, moved.getY());
    }

    @Test
    void moveDoesNotModifyOriginalPosition() {
        Position p = new Position(7, 7);
        Position moved = p.move(-2, 5);

        // original must stay unchanged
        assertEquals(7, p.getX());
        assertEquals(7, p.getY());

        // moved must reflect the movement
        assertEquals(5, moved.getX());
        assertEquals(12, moved.getY());
    }

    @Test
    public void bordersAreWalls() {
        GameMap map = new GameMap();
        char[][] grid = map.getMap();

        assertTrue(map.isWall(0, 0));
        assertTrue(map.isWall(grid[0].length - 1, 0));
        assertTrue(map.isWall(0, grid.length - 1));
    }
}
