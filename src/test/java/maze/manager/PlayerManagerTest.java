package maze.manager;

import maze.model.GameMap;
import maze.model.GameState;
import maze.model.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

class PlayerManagerTest {

    private PlayerManager createManager(GameState state,
                                        GameMap map,
                                        MonsterManager mm,
                                        Player player) {
        when(state.getPlayer()).thenReturn(player);
        when(state.getMap()).thenReturn(map);
        return new PlayerManager(state, mm);
    }

    private void mockEmptyMap(GameMap map) {
        char[][] grid = {
                {' ', ' ', ' '},
                {' ', ' ', ' '},
                {' ', ' ', ' '}
        };
        when(map.getMap()).thenReturn(grid);
        when(map.isWall(anyInt(), anyInt())).thenReturn(false);
        when(map.isCoin(anyInt(), anyInt())).thenReturn(false);
        when(map.isBomb(anyInt(), anyInt())).thenReturn(false);
        when(map.isExit(anyInt(), anyInt())).thenReturn(false);
    }

    @Test
    void steppingOnCoin_callsCollectCoinAndRemovesCoin() {
        GameState state = mock(GameState.class);
        GameMap map = mock(GameMap.class);
        MonsterManager mm = mock(MonsterManager.class);
        Player player = new Player();

        mockEmptyMap(map);
        when(map.isCoin(anyInt(), anyInt())).thenReturn(true);

        PlayerManager pm = createManager(state, map, mm, player);

        pm.movePlayer(1, 0);

        verify(state).collectCoin();
        verify(map).removeCoin(anyInt(), anyInt());
    }

    @Test
    void steppingOnBomb_throwsBOMB() {
        GameState state = mock(GameState.class);
        GameMap map = mock(GameMap.class);
        MonsterManager mm = mock(MonsterManager.class);
        Player player = new Player();

        mockEmptyMap(map);
        when(map.isBomb(anyInt(), anyInt())).thenReturn(true);

        PlayerManager pm = createManager(state, map, mm, player);

        RuntimeException ex =
                assertThrows(RuntimeException.class, () -> pm.movePlayer(1, 0));

        assertEquals("BOMB", ex.getMessage());
    }

    @Test
    void steppingOnExit_withoutAllCoins_throwsESCAPE_WITHOUT_ALL_COINS() {
        GameState state = mock(GameState.class);
        GameMap map = mock(GameMap.class);
        MonsterManager mm = mock(MonsterManager.class);
        Player player = new Player();

        mockEmptyMap(map);
        when(map.isExit(anyInt(), anyInt())).thenReturn(true);
        when(state.getCoinsCollected()).thenReturn(0);
        when(state.getTotalCoins()).thenReturn(5);

        PlayerManager pm = createManager(state, map, mm, player);

        RuntimeException ex =
                assertThrows(RuntimeException.class, () -> pm.movePlayer(1, 0));

        assertEquals("ESCAPE_WITHOUT_ALL_COINS", ex.getMessage());
    }

    @Test
    void steppingOnExit_withAllCoins_throwsESCAPED() {
        GameState state = mock(GameState.class);
        GameMap map = mock(GameMap.class);
        MonsterManager mm = mock(MonsterManager.class);
        Player player = new Player();

        mockEmptyMap(map);
        when(map.isExit(anyInt(), anyInt())).thenReturn(true);
        when(state.getCoinsCollected()).thenReturn(3);
        when(state.getTotalCoins()).thenReturn(3);

        PlayerManager pm = createManager(state, map, mm, player);

        RuntimeException ex =
                assertThrows(RuntimeException.class, () -> pm.movePlayer(1, 0));

        assertEquals("ESCAPED", ex.getMessage());
    }

    @Test
    void steppingOnMonster_throwsHIT_MONSTER() {
        GameState state = mock(GameState.class);
        GameMap map = mock(GameMap.class);
        MonsterManager mm = mock(MonsterManager.class);
        Player player = new Player();

        mockEmptyMap(map);
        when(mm.playerHitsMonster(any(Player.class))).thenReturn(true);

        PlayerManager pm = createManager(state, map, mm, player);

        RuntimeException ex =
                assertThrows(RuntimeException.class, () -> pm.movePlayer(1, 0));

        assertEquals("HIT_MONSTER", ex.getMessage());
    }
}
