package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import maze.view.MenuViewPort;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StartMenuStateTest {

    static class TestMenuController extends MenuController {
        MenuState changedTo = null;
        boolean cancelled = false;

        TestMenuController(MenuViewPort view) { super(view); }

        @Override void changeState(MenuState next) { this.changedTo = next; }
        @Override void cancel() { this.cancelled = true; }
    }

    @Test
    void enter_changesToLevelSelectState() throws Exception {
        MenuViewPort view = mock(MenuViewPort.class);

        KeyStroke enter = mock(KeyStroke.class);
        when(enter.getKeyType()).thenReturn(KeyType.Enter);
        when(view.pollInput()).thenReturn(enter);

        TestMenuController ctx = new TestMenuController(view);
        StartMenuState s = new StartMenuState();

        s.update(ctx);

        verify(view).renderStartMenu(anyBoolean());
        assertNotNull(ctx.changedTo);
        assertTrue(ctx.changedTo instanceof LevelSelectState);
        assertFalse(ctx.cancelled);
    }

    @Test
    void escape_cancels() throws Exception {
        MenuViewPort view = mock(MenuViewPort.class);

        KeyStroke esc = mock(KeyStroke.class);
        when(esc.getKeyType()).thenReturn(KeyType.Escape);
        when(view.pollInput()).thenReturn(esc);

        TestMenuController ctx = new TestMenuController(view);
        StartMenuState s = new StartMenuState();

        s.update(ctx);

        assertTrue(ctx.cancelled);
        assertNull(ctx.changedTo);
    }

    @Test
    void otherKey_doesNothing() throws Exception {
        MenuViewPort view = mock(MenuViewPort.class);

        KeyStroke other = mock(KeyStroke.class);
        when(other.getKeyType()).thenReturn(KeyType.Tab);
        when(view.pollInput()).thenReturn(other);

        TestMenuController ctx = new TestMenuController(view);
        StartMenuState s = new StartMenuState();

        s.update(ctx);

        assertFalse(ctx.cancelled);
        assertNull(ctx.changedTo);
    }
}
