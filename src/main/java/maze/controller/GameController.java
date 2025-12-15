package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import maze.model.GameMap;
import maze.model.Player;
import maze.view.GameView;

import java.io.IOException;

public class GameController {
    private final GameView view;
    private final GameMap map;
    private final Player player;
    private boolean running;
    private final Screen screen;
    private int coins = 0;
    private int totalCoins;
    private final long timeLimit = 60_000;
    private long startTime;



    public GameController(GameView view) throws IOException {
        this(view, new GameMap(1));
    }

    public GameController(GameView view, GameMap map) throws IOException {
        this.view = view;
        this.map = map;
        this.player = new Player();
        this.running = true;
        this.screen = view.getScreen();
        this.screen.setCursorPosition(null);
        this.totalCoins = map.countCoins();
    }

    GameController(GameView view, GameMap map, Player player, Screen screen) {
        this.view = view;
        this.map = map;
        this.player = player;
        this.screen = screen;
        this.running = true;
        this.startTime = System.currentTimeMillis();
        this.coins = 0;
        this.totalCoins = map.countCoins();
    }

    public void start() {
        startTime = System.currentTimeMillis();

        while (running) {
            try {
                view.render(map.getMap(), player.getX(), player.getY());

                long elapsed = System.currentTimeMillis() - startTime;
                long remaining = timeLimit - elapsed;

                view.renderTime(remaining);

                if (remaining <= 0) {
                    endGame("TIME'S UP! YOU LOST!");
                    continue;
                }

                KeyStroke key = screen.pollInput();
                if (key != null) handleInput(key);
                Thread.sleep(50);
            } catch (IOException | InterruptedException e) {
                running = false;
            }
        }

        try {
            screen.stopScreen();
            view.getTerminal().close();
        } catch (IOException ignored) {}
    }


    private void handleInput(KeyStroke key) {
        KeyType type = key.getKeyType();
        if (type == KeyType.Character) {
            switch (Character.toUpperCase(key.getCharacter())) {
                case 'W' -> movePlayer(0, -1);
                case 'S' -> movePlayer(0, 1);
                case 'A' -> movePlayer(-1, 0);
                case 'D' -> movePlayer(1, 0);
            }
        } else {
            switch (type) {
                case ArrowUp -> movePlayer(0, -1);
                case ArrowDown -> movePlayer(0, 1);
                case ArrowLeft -> movePlayer(-1, 0);
                case ArrowRight -> movePlayer(1, 0);
                case Escape -> running = false;
                case EOF -> running = false;
            }
        }
    }

    void movePlayer(int dx, int dy) {
        int nx = player.getX() + dx;
        int ny = player.getY() + dy;

        char[][] grid = map.getMap();
        if (ny < 0 || ny >= grid.length) return;
        if (nx < 0 || nx >= grid[0].length) return;

        if (map.isWall(nx, ny)) return;

        player.move(dx, dy);

        int px = player.getX();
        int py = player.getY();

        if (map.isCoin(px, py)) {
            map.removeCoin(px, py);
            coins++;

            if (coins == totalCoins) {
                try {
                    view.showMessage("YOU COLLECTED EVERYTHING! GO ESCAPE!");
                    Thread.sleep(2000);
                } catch (Exception ignored) {}
            }
        }

        if (map.isBomb(px, py)) {
            endGame("YOU STEPPED ON A BOMB!");
        }

        if (map.isExit(px, py)) {

            long elapsed = System.currentTimeMillis() - startTime;

            if (elapsed >= timeLimit) {
                endGame("TIME'S UP! YOU LOST!");
                return;
            }

            if (coins == totalCoins) {
                endGame("YOU WON! YOU ESCAPED!");
            } else {
                endGame("YOU ESCAPED WITHOUT ALL COINS!");
            }
        }
    }

    public boolean isRunning() {
        return running;
    }

    private void endGame(String msg) {
        running = false;
        try {
            view.showMessage(msg);
            Thread.sleep(2000);
        } catch (Exception ignored) {}
    }

}

