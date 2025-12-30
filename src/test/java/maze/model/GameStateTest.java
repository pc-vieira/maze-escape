package maze.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    @Test
    void totalCoinsMatchesMapCount() {
        GameMap map = new GameMap();
        int expected = map.countCoins();

        GameState state = new GameState(map, new Player(), new ArrayList<>());

        assertEquals(expected, state.getTotalCoins());
    }

    @Test
    void collectCoinIncrementsCoinsCollected() {
        GameMap map = new GameMap();
        GameState state = new GameState(map, new Player(), new ArrayList<>());

        assertEquals(0, state.getCoinsCollected());

        state.collectCoin();

        assertEquals(1, state.getCoinsCollected());
    }
}
