package maze.view;

import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.googlecode.lanterna.TerminalSize;
import maze.model.Monster;
import java.util.List;
import com.googlecode.lanterna.TextColor;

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

    public void renderTime(long remainingMs) {
        String text = "Time: " + (remainingMs / 1000) + "s";
        screen.newTextGraphics().putString(2, 1, text);
    }


    public Terminal getTerminal() {
        return terminal;
    }

    public Screen getScreen() {
        return screen;
    }

    public void render(char[][] map, int playerX, int playerY,
                       List<Monster> monsters,
                       int coins, int totalCoins,
                       long remainingMs) throws IOException {
        screen.clear();
        int offsetX = Math.max(0, (screen.getTerminalSize().getColumns() - map[0].length) / 2);
        int offsetY = Math.max(0, (screen.getTerminalSize().getRows() - map.length) / 2);
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                char c = map[y][x];
                TextCharacter tc;
                if (c == 'o') {
                    tc = TextCharacter.fromCharacter('o', new TextColor.RGB(255, 215, 0), TextColor.ANSI.BLACK)[0];
                } else if (c == 'X') {
                    tc = TextCharacter.fromCharacter('X', new TextColor.RGB(200, 200, 200), TextColor.ANSI.BLACK)[0];
                } else if (c == 'E') {
                    tc = TextCharacter.fromCharacter('E', new TextColor.RGB(160, 82, 45), TextColor.ANSI.BLACK)[0];
                } else if (c == '#') {
                    tc = TextCharacter.fromCharacter('#', TextColor.ANSI.WHITE, TextColor.ANSI.BLACK)[0];
                } else {
                    tc = TextCharacter.fromCharacter(' ', TextColor.ANSI.DEFAULT, TextColor.ANSI.BLACK)[0];
                }
                screen.setCharacter(offsetX + x, offsetY + y, tc);
            }
        }
        for (Monster m : monsters) {
            screen.setCharacter(
                    offsetX + m.getX(),
                    offsetY + m.getY(),
                    TextCharacter.fromCharacter('M', TextColor.ANSI.GREEN, TextColor.ANSI.BLACK)[0]
            );
        }
        screen.setCharacter(
                offsetX + playerX,
                offsetY + playerY,
                TextCharacter.fromCharacter('@', TextColor.ANSI.RED, TextColor.ANSI.BLACK)[0]
        );
        screen.newTextGraphics().putString(2, 1, "Time: " + (remainingMs / 1000) + "s");
        String coinText = "Coins: " + coins + " / " + totalCoins;
        screen.newTextGraphics()
                .setForegroundColor(new TextColor.RGB(255, 215, 0))
                .putString(2, 2, coinText);

        screen.refresh();
    }
    public void showMessage(String msg) throws IOException {
        screen.clear();

        int x = Math.max(0, screen.getTerminalSize().getColumns() / 2 - msg.length() / 2);
        int y = screen.getTerminalSize().getRows() / 2;

        screen.newTextGraphics().putString(x, y, msg);
        screen.refresh();
    }
}

