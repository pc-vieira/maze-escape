package maze.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameMapTest {
    @Test
    public void countCoinsMatchesMapContents() {
        GameMap map = new GameMap();
        char[][] grid = map.getMap();

        int expected = 0;
        for (char[] row : grid) {
            for (char c : row) {
                if (c == 'o') expected++;
            }
        }

        assertEquals(expected, map.countCoins());
    }

    @Test
    public void removeCoinRemovesCoinAndDecreasesCount() {
        GameMap map = new GameMap();
        char[][] grid = map.getMap();

        int coinX = -1, coinY = -1;

        // encontrar uma moeda qualquer
        outer:
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] == 'o') {
                    coinX = x;
                    coinY = y;
                    break outer;
                }
            }
        }

        assertNotEquals(-1, coinX, "Mapa deve ter pelo menos uma moeda");

        int before = map.countCoins();
        assertTrue(map.isCoin(coinX, coinY));

        map.removeCoin(coinX, coinY);

        assertFalse(map.isCoin(coinX, coinY));
        assertEquals(before - 1, map.countCoins());
    }

    @Test
    public void isWallTrueForHashesAndFalseForSpaces() {
        GameMap map = new GameMap();
        char[][] grid = map.getMap();

        int wallX = -1, wallY = -1;
        int emptyX = -1, emptyY = -1;

        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] == '#' && wallX == -1) {
                    wallX = x; wallY = y;
                }
                if (grid[y][x] == ' ' && emptyX == -1) {
                    emptyX = x; emptyY = y;
                }
            }
        }

        assertTrue(map.isWall(wallX, wallY));
        assertFalse(map.isWall(emptyX, emptyY));
    }

    @Test
    public void exitCellIsRecognizedByIsExit() {
        GameMap map = new GameMap();
        char[][] grid = map.getMap();

        int exitX = -1, exitY = -1;

        outer:
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] == 'E') {
                    exitX = x;
                    exitY = y;
                    break outer;
                }
            }
        }

        assertNotEquals(-1, exitX, "Mapa deve ter uma saída 'E'");
        assertTrue(map.isExit(exitX, exitY));
    }
}
