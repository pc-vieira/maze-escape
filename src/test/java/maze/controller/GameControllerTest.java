package maze.controller;

import com.googlecode.lanterna.screen.Screen;
import maze.model.GameMap;
import maze.model.Player;
import maze.view.GameView;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GameControllerTest {

    @Test
    void steppingOnBombShowsMessageAndStopsGame() throws Exception {
        GameView view = mock(GameView.class);
        GameMap map = mock(GameMap.class);
        Player player = mock(Player.class);
        Screen screen = mock(Screen.class);

        when(map.countCoins()).thenReturn(0);
        when(map.getMap()).thenReturn(new char[][]{{' '}});

        when(player.getX()).thenReturn(0);
        when(player.getY()).thenReturn(0);

        when(map.isWall(0, 0)).thenReturn(false);
        when(map.isCoin(0, 0)).thenReturn(false);
        when(map.isBomb(0, 0)).thenReturn(true);

        GameController controller = new GameController(view, map, player, screen);

        controller.movePlayer(0, 0);

        verify(view).showMessage("YOU STEPPED ON A BOMB!");
        assertFalse(controller.isRunning());
    }
}