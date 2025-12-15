package maze.view;

import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.googlecode.lanterna.TerminalSize;

import java.io.IOException;

public class GameView {
    private final Terminal terminal;
    private final Screen screen;

    public GameView() throws IOException {
        DefaultTerminalFactory terminalFactory = new DefaultTerminalFactory();
        terminalFactory.setInitialTerminalSize(new TerminalSize(120, 40));
        terminal = terminalFactory.createTerminal();
        screen = new com.googlecode.lanterna.screen.TerminalScreen(terminal);
        screen.startScreen();
        screen.setCursorPosition(null);
    }

    public void renderTime(long remainingMs) throws IOException {
        String text = "Time: " + (remainingMs / 1000) + "s";
        screen.newTextGraphics().putString(2, 1, text);
        screen.refresh();
    }

    public Terminal getTerminal() {
        return terminal;
    }

    public Screen getScreen() {
        return screen;
    }

    public void render(char[][] map, int playerX, int playerY) throws IOException {
        screen.clear();

        int offsetX = Math.max(0, (screen.getTerminalSize().getColumns() - map[0].length) / 2);
        int offsetY = Math.max(0, (screen.getTerminalSize().getRows() - map.length) / 2);

        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                char c = (x == playerX && y == playerY) ? '@' : map[y][x];
                screen.setCharacter(x + offsetX, y + offsetY, new TextCharacter(c));
            }
        }

        screen.refresh();
    }
    public void showMessage(String msg) throws IOException {
        screen.clear();

        int x = screen.getTerminalSize().getColumns() / 2 - msg.length() / 2;
        int y = screen.getTerminalSize().getRows() / 2;

        screen.newTextGraphics().putString(x, y, msg);

        screen.refresh();
    }
}
