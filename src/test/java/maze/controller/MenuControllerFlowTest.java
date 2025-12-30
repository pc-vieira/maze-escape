package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import maze.view.MenuViewPort;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MenuControllerFlowTest {

    @Test
    void chooseLevel_enterDownEnter_returns2() throws Exception {
        MenuViewPort view = mock(MenuViewPort.class);

        KeyStroke enter1 = mock(KeyStroke.class);
        when(enter1.getKeyType()).thenReturn(KeyType.Enter);

        KeyStroke down = mock(KeyStroke.class);
        when(down.getKeyType()).thenReturn(KeyType.ArrowDown);

        KeyStroke enter2 = mock(KeyStroke.class);
        when(enter2.getKeyType()).thenReturn(KeyType.Enter);

        when(view.pollInput()).thenReturn(enter1, down, enter2);

        MenuController menu = new MenuController(view);
        int level = menu.chooseLevel();

        assertEquals(2, level);
        verify(view, atLeastOnce()).renderStartMenu(anyBoolean());
        verify(view, atLeastOnce()).renderLevelMenu(any(String[].class), anyInt(), anyLong());
    }

    @Test
    void chooseLevel_escapeOnStart_returns0() throws Exception {
        MenuViewPort view = mock(MenuViewPort.class);

        KeyStroke esc = mock(KeyStroke.class);
        when(esc.getKeyType()).thenReturn(KeyType.Escape);

        when(view.pollInput()).thenReturn(esc);

        MenuController menu = new MenuController(view);
        int level = menu.chooseLevel();

        assertEquals(0, level);
        verify(view, atLeastOnce()).renderStartMenu(anyBoolean());
    }
}
