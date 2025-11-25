package maze.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

public class GameView {

    private Terminal terminal;

    public GameView() throws Exception {
        terminal = new DefaultTerminalFactory()
                .setInitialTerminalSize(new TerminalSize(50, 20))
                .createTerminal();
    }

    public Terminal getTerminal() {
        return terminal;
    }

    public void showMessage(String message) throws Exception {
        terminal.clearScreen();
        terminal.setCursorPosition(10, 10);
        for (char c : message.toCharArray()) {
            terminal.putCharacter(c);
        }
        terminal.flush();
    }

    public void render(char[][] map, int playerX, int playerY) throws Exception {
        terminal.clearScreen();

        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[0].length; x++) {
                terminal.setCursorPosition(x, y);
                terminal.putCharacter(map[y][x]);
            }
        }

        terminal.setCursorPosition(playerX, playerY);
        terminal.putCharacter('@');

        terminal.flush();
    }
}
