package maze.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void initialPositionIsCorrect() {
        Player player = new Player();
        assertEquals(1, player.getX());
        assertEquals(1, player.getY());
    }

    @Test
    void setPositionUpdatesCoordinates() {
        Player player = new Player();

        player.setPosition(5, 7);

        assertEquals(5, player.getX());
        assertEquals(7, player.getY());
    }

    @Test
    void moveChangesPositionCorrectly() {
        Player player = new Player();
        player.move(2, -1);

        assertEquals(3, player.getX());
        assertEquals(0, player.getY());
    }

    @Test
    void multipleMovesAccumulateCorrectly() {
        Player player = new Player();

        player.move(1, 1);
        player.move(2, 3);

        assertEquals(4, player.getX());
        assertEquals(5, player.getY());
    }
}
