package maze.view;

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;
import java.io.IOException;

public class MenuView implements MenuViewPort {

    private final Screen screen;

    public MenuView(Screen screen) {
        this.screen = screen;
    }

    @Override
    public void renderStartMenu(boolean highlightStart) throws IOException {
        screen.clear();
        TextGraphics g = screen.newTextGraphics();

        String title = "Maze Escape";
        putCentered(g, 6, title);

        String startText = highlightStart ? "[  START  ]" : "           ";
        putCentered(g, 12, startText);

        putCentered(g, 16, "Press ENTER to start");
        putCentered(g, 18, "Press ESC to quit");

        screen.refresh();
    }

    @Override
    public void renderLevelMenu(String[] options, int selectedIndex, long tick) throws IOException {
        screen.clear();
        TextGraphics g = screen.newTextGraphics();

        putCentered(g, 4, "Choose your map");
        putCentered(g, 6, "(W/S or ↑/↓) ENTER to select  ESC to back");

        int baseY = 12;

        for (int i = 0; i < options.length; i++) {
            int jitter = ((tick / 6 + i) % 2 == 0) ? 0 : 1;
            String prefix = (i == selectedIndex) ? "> " : "  ";
            String text = prefix + options[i];
            putCenteredWithOffset(g, baseY + i * 2, text, jitter);
        }

        screen.refresh();
    }

    @Override
    public KeyStroke pollInput() throws IOException {
        return screen.pollInput();
    }

    private void putCentered(TextGraphics g, int y, String text) {
        int cols = screen.getTerminalSize().getColumns();
        int x = Math.max(0, cols / 2 - text.length() / 2);
        g.putString(x, y, text);
    }

    private void putCenteredWithOffset(TextGraphics g, int y, String text, int dx) {
        int cols = screen.getTerminalSize().getColumns();
        int x = Math.max(0, cols / 2 - text.length() / 2 + dx);
        g.putString(x, y, text);
    }
}
