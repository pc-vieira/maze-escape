package maze.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

class MonsterRandomMovementTest {

    @Test
    void monsterMovesIntoOnlyWalkableNeighbor() {
        GameMap map = mock(GameMap.class);

        when(map.isWalkable(anyInt(), anyInt())).thenAnswer(invocation -> {
            int x = invocation.getArgument(0);
            int y = invocation.getArgument(1);
            return x == 2 && y == 1;
        });

        Monster monster = new Monster(1, 1);

        monster.moveRandom(map);

        assertEquals(2, monster.getX());
        assertEquals(1, monster.getY());
    }
}
