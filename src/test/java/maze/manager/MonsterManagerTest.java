package maze.manager;

import maze.model.GameMap;
import maze.model.Monster;
import maze.model.Player;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MonsterManagerTest {

    @Test
    void spawnsBetween1And4MonstersDependingOnLevel() {
        GameMap map = mock(GameMap.class);
        Player player = mock(Player.class);

        when(player.getX()).thenReturn(1);
        when(player.getY()).thenReturn(1);

        char[][] grid = new char[10][10];
        for (int y = 0; y < 10; y++) for (int x = 0; x < 10; x++) grid[y][x] = ' ';
        when(map.getMap()).thenReturn(grid);

        when(map.isEmptyFloor(anyInt(), anyInt())).thenAnswer(inv -> {
            int x = inv.getArgument(0);
            int y = inv.getArgument(1);
            return x >= 0 && x < 10 && y >= 0 && y < 10 && grid[y][x] == ' ';
        });

        MonsterManager mm1 = new MonsterManager(map, player, 1);
        assertEquals(1, mm1.getMonsters().size());

        MonsterManager mm4 = new MonsterManager(map, player, 4);
        assertEquals(4, mm4.getMonsters().size());

        MonsterManager mm10 = new MonsterManager(map, player, 10);
        assertEquals(4, mm10.getMonsters().size());
    }

    @Test
    void spawnedMonsters_areNotOnPlayerPosition() {
        GameMap map = mock(GameMap.class);
        Player player = mock(Player.class);

        when(player.getX()).thenReturn(2);
        when(player.getY()).thenReturn(2);

        char[][] grid = new char[10][10];
        for (int y = 0; y < 10; y++) for (int x = 0; x < 10; x++) grid[y][x] = ' ';
        when(map.getMap()).thenReturn(grid);

        when(map.isEmptyFloor(anyInt(), anyInt())).thenReturn(true);

        MonsterManager mm = new MonsterManager(map, player, 4);
        List<Monster> monsters = mm.getMonsters();

        for (Monster m : monsters) {
            assertFalse(m.getX() == 2 && m.getY() == 2);
        }
    }
}
