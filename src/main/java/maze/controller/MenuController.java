package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.graphics.TextGraphics;
import maze.view.GameView;

import java.io.IOException;

public class MenuController {
    private final Screen screen;

    public MenuController(GameView view) {
        this.screen = view.getScreen();
    }


    public int chooseLevel() throws IOException, InterruptedException {
        if (!startMenu()) return 0;
        return levelMenu();
    }

    private boolean startMenu() throws IOException, InterruptedException {
        long t0 = System.currentTimeMillis();

        while (true) {
            screen.clear();
            TextGraphics g = screen.newTextGraphics();

            String title = "Maze Escape";
            putCentered(g, 6, title);

            boolean blink = ((System.currentTimeMillis() - t0) / 350) % 2 == 0;
            String start = blink ? "[  START  ]" : "           ";
            putCentered(g, 12, start);

            putCentered(g, 16, "Press ENTER to start");
            putCentered(g, 18, "Press ESC to quit");

            screen.refresh();

            KeyStroke key = screen.pollInput();
            if (key != null) {
                if (key.getKeyType() == KeyType.Enter) return true;
                if (key.getKeyType() == KeyType.Escape || key.getKeyType() == KeyType.EOF) return false;
            }

            Thread.sleep(60);
        }
    }

    private int levelMenu() throws IOException, InterruptedException {
        String[] options = {
                "Map 1 - easy",
                "Map 2 - medium",
                "Map 3 - hard",
                "Map 4 - extreme"
        };

        int selected = 0;
        long tick = 0;

        while (true) {
            screen.clear();
            TextGraphics g = screen.newTextGraphics();

            putCentered(g, 4, "Choose your map");
            putCentered(g, 6, "(W/S or \u2191/\u2193)  ENTER to select  ESC to back");

            int baseY = 12;
            tick++;

            for (int i = 0; i < options.length; i++) {
                int jitter = ((tick / 6 + i) % 2 == 0) ? 0 : 1;
                String prefix = (i == selected) ? "> " : "  ";
                String text = prefix + options[i];

                putCenteredWithOffset(g, baseY + i * 2, text, jitter);
            }

            screen.refresh();

            KeyStroke key = screen.pollInput();
            if (key != null) {
                KeyType type = key.getKeyType();

                if (type == KeyType.Character) {
                    char c = Character.toUpperCase(key.getCharacter());
                    if (c == 'W') selected = (selected + options.length - 1) % options.length;
                    if (c == 'S') selected = (selected + 1) % options.length;
                } else {
                    switch (type) {
                        case ArrowUp -> selected = (selected + options.length - 1) % options.length;
                        case ArrowDown -> selected = (selected + 1) % options.length;
                        case Enter -> { return selected + 1; }
                        case Escape, EOF -> { return 0; }
                    }
                }
            }

            Thread.sleep(70);
        }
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
