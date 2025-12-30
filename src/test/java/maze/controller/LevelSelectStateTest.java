package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import maze.view.MenuViewPort;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LevelSelectStateTest {

    static class TestMenuController extends MenuController {
        Integer finishedLevel = null;
        boolean cancelled = false;

        TestMenuController(MenuViewPort view) { super(view); }

        @Override void finishWithLevel(int level) { this.finishedLevel = level; }
        @Override void cancel() { this.cancelled = true; }
    }

    @Test
    void arrowDownThenEnter_finishesWithLevel2() throws Exception {
        MenuViewPort view = mock(MenuViewPort.class);

        KeyStroke down = mock(KeyStroke.class);
        when(down.getKeyType()).thenReturn(KeyType.ArrowDown);

        KeyStroke enter = mock(KeyStroke.class);
        when(enter.getKeyType()).thenReturn(KeyType.Enter);

        when(view.pollInput()).thenReturn(down).thenReturn(enter);

        TestMenuController ctx = new TestMenuController(view);
        LevelSelectState s = new LevelSelectState();

        s.update(ctx);
        assertNull(ctx.finishedLevel);

        s.update(ctx);
        assertEquals(2, ctx.finishedLevel);
        assertFalse(ctx.cancelled);
    }

    @Test
    void escape_cancels() throws Exception {
        MenuViewPort view = mock(MenuViewPort.class);

        KeyStroke esc = mock(KeyStroke.class);
        when(esc.getKeyType()).thenReturn(KeyType.Escape);
        when(view.pollInput()).thenReturn(esc);

        TestMenuController ctx = new TestMenuController(view);
        LevelSelectState s = new LevelSelectState();

        s.update(ctx);

        assertTrue(ctx.cancelled);
        assertNull(ctx.finishedLevel);
    }

    @Test
    void wrapUpFromZero_goesToLastOptionThenEnter_finishesWithLevel4() throws Exception {
        MenuViewPort view = mock(MenuViewPort.class);

        KeyStroke up = mock(KeyStroke.class);
        when(up.getKeyType()).thenReturn(KeyType.ArrowUp);

        KeyStroke enter = mock(KeyStroke.class);
        when(enter.getKeyType()).thenReturn(KeyType.Enter);

        when(view.pollInput()).thenReturn(up).thenReturn(enter);

        TestMenuController ctx = new TestMenuController(view);
        LevelSelectState s = new LevelSelectState();

        s.update(ctx);
        s.update(ctx);

        assertEquals(4, ctx.finishedLevel);
    }
}
