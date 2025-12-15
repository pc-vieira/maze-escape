package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import maze.Game;
import maze.model.GameMap;
import maze.model.Player;
import maze.view.GameView;
import maze.model.Monster;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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
    private final List<Monster> monsters = new ArrayList<>();
    private final Random rng = new Random();
    private long lastMonsterMove = 0;
    private boolean paused = false;
    private long pauseStart = 0;
    private long pausedTimeAccumulated = 0;




    public GameController(GameView view) throws IOException {
        this(view, new GameMap(1));
    }

    public GameController(GameView view, GameMap map) throws IOException {
        this(view, map, 2);
    }

    public GameController(GameView view, GameMap map, int level) throws IOException {
        this.view = view;
        this.map = map;
        this.player = new Player();
        this.running = true;
        this.screen = view.getScreen();
        this.screen.setCursorPosition(null);
        this.totalCoins = map.countCoins();

        int monsterCount = Math.max(1, Math.min(4, level));
        spawnMonsters(monsterCount);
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

            if (paused) {
                try {
                    Thread.sleep(50);
                    continue;
                } catch (InterruptedException ignored) {}
            }



            try {
                long elapsed = System.currentTimeMillis() - startTime;
                long remaining = timeLimit - elapsed;

                view.render(
                        map.getMap(),
                        player.getX(),
                        player.getY(),
                        monsters,
                        coins,
                        totalCoins,
                        remaining
                );


                if (remaining <= 0) {
                    endGame("TIME'S UP! YOU LOST!");
                    continue;
                }

                KeyStroke key = screen.pollInput();
                if (key != null) handleInput(key);
                if (playerHitsMonster()) {
                    endGame("YOU DIED");
                    continue;
                }
                long now = System.currentTimeMillis();
                if (now - lastMonsterMove >= 250) {
                    lastMonsterMove = now;
                    for (Monster m : monsters) {
                        m.moveRandom(map);
                    }
                    if (playerHitsMonster()) {
                        endGame("YOU DIED");
                        continue;
                    }
                }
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
                case Escape -> togglePause();
                case EOF -> running = false;
            }
        }
    }
    private void togglePause() {
        if (!paused) {
            paused = true;
            pauseStart = System.currentTimeMillis();

            long remaining = timeLimit - (System.currentTimeMillis() - startTime - pausedTimeAccumulated);

            int choice = -1;
            try {
                choice = view.showPauseMenu(coins, totalCoins, remaining);
            } catch (IOException e) {
                e.printStackTrace();
                endGame("ERROR");
                return;
            }


            if (choice == 1) {
                endGame("GAME OVER");
            } else {
                paused = false;
                pausedTimeAccumulated += System.currentTimeMillis() - pauseStart;
            }

        } else {
            paused = false;
            pausedTimeAccumulated += System.currentTimeMillis() - pauseStart;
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
        running = false;

        try {
            long totalTime = System.currentTimeMillis() - startTime - pausedTimeAccumulated;

            int choice = view.showEndMenu(msg, totalTime, coins, totalCoins);

            if (choice == 0) {

                new Game().main(null); // reinicia o jogo
            }

            view.getTerminal().close();
            screen.stopScreen();

        } catch (Exception ignored) {}
    }
    private void spawnMonsters(int count) {
        monsters.clear();
        List<int[]> empties = new ArrayList<>();
        char[][] grid = map.getMap();

        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (map.isEmptyFloor(x, y) && !(x == player.getX() && y == player.getY())) {
                    empties.add(new int[]{x, y});
                }
            }
        }
        if (empties.isEmpty()) return;
        for (int i = 0; i < count && !empties.isEmpty(); i++) {
            int idx = rng.nextInt(empties.size());
            int[] pos = empties.remove(idx);
            monsters.add(new Monster(pos[0], pos[1]));
        }
    }
    private boolean playerHitsMonster() {
        for (Monster m : monsters) {
            if (m.getX() == player.getX() && m.getY() == player.getY()) return true;
        }
        return false;
    }
}

