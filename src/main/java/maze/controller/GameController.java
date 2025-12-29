package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import maze.model.GameMap;
import maze.model.Player;
import maze.model.GameState;
import maze.manager.MonsterManager;
import maze.view.GameView;

import java.io.IOException;

public class GameController {
    private final GameView view;
    private final GameState state;
    private final MonsterManager monsterManager;
    private final Screen screen;
    private boolean running = true;
    private long lastMonsterMove = 0;

    private boolean returnToMenu = false;
    public boolean shouldReturnToMenu() { return returnToMenu; }

    public GameController(GameView view) throws IOException {
        this(view, new GameMap(1), 2);
    }

    public GameController(GameView view, GameMap map, int level) throws IOException {
        this.view = view;
        Player player = new Player();
        this.monsterManager = new MonsterManager(map, player, level);
        this.state = new GameState(map, player, monsterManager.getMonsters(), 60_000);
        this.screen = view.getScreen();
        this.screen.setCursorPosition(null);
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

                if (state.playerHitsMonster()) {
                    endGame("YOU DIED");
                    continue;
                }

                long now = System.currentTimeMillis();
                if (now - lastMonsterMove >= 250) {
                    lastMonsterMove = now;
                    monsterManager.moveMonstersRandomly(state.getMap());
                    if (state.playerHitsMonster()) {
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
                choice = view.showPauseMenu(state.getCoinsCollected(), state.getTotalCoins(), state.getRemainingTime());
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
            if (state.allCoinsCollected()) {
                try {
                    view.showMessage("YOU COLLECTED EVERYTHING! GO ESCAPE!");
                    Thread.sleep(2000);
                } catch (Exception ignored) {}
            }
        }

        if (state.playerSteppedOnBomb()) endGame("YOU STEPPED ON A BOMB!");
        if (state.playerAtExit()) {
            if (state.getRemainingTime() <= 0) endGame("TIME'S UP! YOU LOST!");
            else if (state.allCoinsCollected()) endGame("YOU WON! YOU ESCAPED!");
            else endGame("YOU ESCAPED WITHOUT ALL COINS!");
        }
    }

    private void endGame(String msg) {
        running = false;
        try {
            int choice = view.showEndMenu(msg, state.getElapsedTime(), state.getCoinsCollected(), state.getTotalCoins());
            if (choice == 0) returnToMenu = true;
        } catch (Exception ignored) {}
    }
}
