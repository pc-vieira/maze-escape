package maze.manager;

import maze.model.GameMap;
import maze.model.Monster;
import maze.model.Player;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MonsterManagerCollisionTest {

    @Test
    void playerHitsMonsterReturnsTrueWhenOnSamePosition() {
        GameMap map = mock(GameMap.class);
        Player playerForSpawn = mock(Player.class);

        when(map.getMap()).thenReturn(new char[0][0]);

        MonsterManager manager = new MonsterManager(map, playerForSpawn, 1);

        List<Monster> monsters = manager.getMonsters();
        monsters.clear();
        monsters.add(new Monster(5, 5));

        Player player = mock(Player.class);
        when(player.getX()).thenReturn(5);
        when(player.getY()).thenReturn(5);

        assertTrue(manager.playerHitsMonster(player));
    }

    @Test
    void playerHitsMonsterReturnsFalseWhenOnDifferentPosition() {
        GameMap map = mock(GameMap.class);
        Player playerForSpawn = mock(Player.class);

        when(map.getMap()).thenReturn(new char[0][0]);

        MonsterManager manager = new MonsterManager(map, playerForSpawn, 1);

        List<Monster> monsters = manager.getMonsters();
        monsters.clear();
        monsters.add(new Monster(5, 5));

        Player player = mock(Player.class);
        when(player.getX()).thenReturn(1);
        when(player.getY()).thenReturn(1);

        assertFalse(manager.playerHitsMonster(player));
    }
}
