package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import maze.model.GameMap;
import maze.model.Player;
import maze.model.Monster;
import maze.model.GameState;
import maze.view.GameView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameController {
    private final GameView view;
    private final GameState state;
    private boolean running;
    private final Screen screen;
    private final Random rng = new Random();
    private long lastMonsterMove = 0;

    private boolean returnToMenu = false;
    public boolean shouldReturnToMenu() { return returnToMenu; }

    public GameController(GameView view) throws IOException {
        this(view, new GameMap(1), 2);
    }

    public GameController(GameView view, GameMap map, int level) throws IOException {
        this.view = view;
        Player player = new Player();
        List<Monster> monsters = spawnMonsters(map, player, level);
        this.state = new GameState(map, player, monsters, 60_000);
        this.screen = view.getScreen();
        this.screen.setCursorPosition(null);
        this.running = true;
    }

    public void start() {
        while (running) {
            if (state.isPaused()) {
                try { Thread.sleep(50); continue; } catch (InterruptedException ignored) {}
            }

            try {
                view.render(state);

                if (state.getRemainingTime() <= 0) {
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
                    for (Monster m : state.getMonsters()) m.moveRandom(state.getMap());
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
        if (!state.isPaused()) {
            state.pause();
            long pauseStart = System.currentTimeMillis();
            int choice;
            try {
                choice = view.showPauseMenu(state.getCoins(), state.getTotalCoins(), state.getRemainingTime());
            } catch (IOException e) {
                endGame("ERROR");
                return;
            }

            if (choice == 1) endGame("GAME OVER");
            else state.addPausedTime(System.currentTimeMillis() - pauseStart);
            state.resume();
        } else state.resume();
    }

    private void movePlayer(int dx, int dy) {
        int nx = state.getPlayer().getX() + dx;
        int ny = state.getPlayer().getY() + dy;

        char[][] grid = state.getMap().getMap();
        if (ny < 0 || ny >= grid.length || nx < 0 || nx >= grid[0].length) return;
        if (state.getMap().isWall(nx, ny)) return;

        state.getPlayer().move(dx, dy);

        int px = state.getPlayer().getX();
        int py = state.getPlayer().getY();

        if (state.getMap().isCoin(px, py)) {
            state.getMap().removeCoin(px, py);
            state.collectCoin();
            if (state.getCoins() == state.getTotalCoins()) {
                try {
                    view.showMessage("YOU COLLECTED EVERYTHING! GO ESCAPE!");
                    Thread.sleep(2000);
                } catch (Exception ignored) {}
            }
        }

        if (state.getMap().isBomb(px, py)) endGame("YOU STEPPED ON A BOMB!");
        if (state.getMap().isExit(px, py)) {
            if (state.getRemainingTime() <= 0) endGame("TIME'S UP! YOU LOST!");
            else if (state.getCoins() == state.getTotalCoins()) endGame("YOU WON! YOU ESCAPED!");
            else endGame("YOU ESCAPED WITHOUT ALL COINS!");
        }
    }

    private void endGame(String msg) {
        running = false;
        try {
            int choice = view.showEndMenu(msg, state.getElapsedTime(), state.getCoins(), state.getTotalCoins());
            if (choice == 0) returnToMenu = true;
        } catch (Exception ignored) {}
    }

    private boolean playerHitsMonster() {
        for (Monster m : state.getMonsters()) {
            if (m.getX() == state.getPlayer().getX() && m.getY() == state.getPlayer().getY()) return true;
        }
        return false;
    }

    private List<Monster> spawnMonsters(GameMap map, Player player, int level) {
        List<Monster> monsters = new ArrayList<>();
        List<int[]> empties = new ArrayList<>();
        char[][] grid = map.getMap();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (map.isEmptyFloor(x, y) && !(x == player.getX() && y == player.getY())) empties.add(new int[]{x, y});
            }
        }
        if (empties.isEmpty()) return monsters;

        int count = Math.max(1, Math.min(4, level));
        for (int i = 0; i < count && !empties.isEmpty(); i++) {
            int idx = rng.nextInt(empties.size());
            int[] pos = empties.remove(idx);
            monsters.add(new Monster(pos[0], pos[1]));
        }
        return monsters;
    }
}
