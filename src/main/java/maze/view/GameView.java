package maze.view;

import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.googlecode.lanterna.TerminalSize;
import maze.model.Monster;
import maze.model.GameState;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;

import java.io.IOException;
import java.util.List;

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

    public Terminal getTerminal() { return terminal; }
    public Screen getScreen() { return screen; }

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
                    tc = TextCharacter.fromCharacter('X', new TextColor.RGB(100, 100, 100), TextColor.ANSI.BLACK)[0];
                } else if (c == 'E') {
                    tc = TextCharacter.fromCharacter('E', new TextColor.RGB(150, 72, 35), TextColor.ANSI.BLACK)[0];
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
                    TextCharacter.fromCharacter('M', TextColor.ANSI.RED, TextColor.ANSI.BLACK)[0]
            );
        }
        screen.setCharacter(
                offsetX + playerX,
                offsetY + playerY,
                TextCharacter.fromCharacter('@', TextColor.ANSI.BLUE, TextColor.ANSI.BLACK)[0]
        );
        screen.newTextGraphics().putString(2, 1, "Time: " + (remainingMs / 1000) + "s");
        String coinText = "Coins: " + coins + " / " + totalCoins;
        screen.newTextGraphics()
                .setForegroundColor(new TextColor.RGB(255, 215, 0))
                .putString(2, 2, coinText);
        screen.refresh();
    }

    public void render(GameState state) throws IOException {
        render(
                state.getMap().getMap(),
                state.getPlayer().getX(),
                state.getPlayer().getY(),
                state.getMonsters(),
                state.getCoins(),
                state.getTotalCoins(),
                state.getRemainingTime()
        );
    }

    public void showMessage(String msg) throws IOException {
        screen.clear();
        int x = Math.max(0, screen.getTerminalSize().getColumns() / 2 - msg.length() / 2);
        int y = screen.getTerminalSize().getRows() / 2;
        screen.newTextGraphics().putString(x, y, msg);
        screen.refresh();
    }

    public int showPauseMenu(int coins, int totalCoins, long remainingMs) throws IOException {
        screen.clear();
        String title = "=== GAME PAUSED ===";
        String coinsText = "Coins: " + coins + " / " + totalCoins;
        String timeText = "Time left: " + (remainingMs / 1000) + "s";
        String opt1 = "[R] Resume";
        String opt2 = "[Q] Quit";
        int cx = screen.getTerminalSize().getColumns() / 2;
        screen.newTextGraphics().putString(cx - title.length()/2, 10, title);
        screen.newTextGraphics().putString(cx - coinsText.length()/2, 12, coinsText);
        screen.newTextGraphics().putString(cx - timeText.length()/2, 14, timeText);
        screen.newTextGraphics().putString(cx - opt1.length()/2, 18, opt1);
        screen.newTextGraphics().putString(cx - opt2.length()/2, 20, opt2);
        screen.refresh();
        while (true) {
            KeyStroke k = screen.readInput();
            if (k == null) continue;
            if (k.getKeyType() == KeyType.Character) {
                char c = Character.toUpperCase(k.getCharacter());
                if (c == 'R') return 0;
                if (c == 'Q') return 1;
            }
        }
    }

    public int showEndMenu(String message, long totalTimeMs, int coins, int totalCoins) throws IOException {
        screen.clear();
        String title = "=== GAME OVER ===";
        String msg = message;
        String timeText = "Total time: " + (totalTimeMs / 1000) + "s";
        String coinText = "Coins: " + coins + " / " + totalCoins;
        String opt1 = "[R] Return to Main Menu";
        String opt2 = "[Q] Quit Game";
        int cx = screen.getTerminalSize().getColumns() / 2;
        screen.newTextGraphics().putString(cx - title.length()/2, 10, title);
        screen.newTextGraphics().putString(cx - msg.length()/2, 12, msg);
        screen.newTextGraphics().putString(cx - timeText.length()/2, 14, timeText);
        screen.newTextGraphics().putString(cx - coinText.length()/2, 16, coinText);
        screen.newTextGraphics().putString(cx - opt1.length()/2, 20, opt1);
        screen.newTextGraphics().putString(cx - opt2.length()/2, 22, opt2);
        screen.refresh();
        while (true) {
            KeyStroke k = screen.readInput();
            if (k == null) continue;
            if (k.getKeyType() == KeyType.Character) {
                char c = Character.toUpperCase(k.getCharacter());
                if (c == 'R') return 0;
                if (c == 'Q') return 1;
            }
        }
    }
}
