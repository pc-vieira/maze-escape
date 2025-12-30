package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import maze.manager.PlayerManager;
import maze.manager.MonsterManager;
import maze.manager.TimeManager;
import maze.model.GameMap;
import maze.model.Player;
import maze.model.Monster;
import maze.model.GameState;
import maze.view.GameView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameController {
    private final GameView view;
    private final GameState state;
    private final PlayerManager playerManager;
    private final MonsterManager monsterManager;
    private final TimeManager timeManager;
    private final Screen screen;
    private boolean running;

    private boolean returnToMenu = false;
    public boolean shouldReturnToMenu() { return returnToMenu; }

    public GameController(GameView view, GameMap map, int level) throws IOException {
        this.view = view;

        Player player = new Player();

        List<Monster> monsters = new ArrayList<>();

        this.state = new GameState(map, player, monsters);

        this.screen = view.getScreen();
        this.screen.setCursorPosition(null);
        this.running = true;

        this.monsterManager = new MonsterManager(map, player, level);
        this.playerManager = new PlayerManager(state, monsterManager);
        this.timeManager = new TimeManager(60_000);

        state.getMonsters().addAll(monsterManager.getMonsters());
    }

    public void start() {
        while (running) {
            if (timeManager.isPaused()) {
                try { Thread.sleep(50); continue; } catch (InterruptedException ignored) {}
            }

            try {
                view.render(state, timeManager.getRemainingTime());

                if (timeManager.timeUp()) {
                    endGame("TIME'S UP! YOU LOST!");
                    continue;
                }

                KeyStroke key = screen.pollInput();
                if (key != null) handleInput(key);

                if (playerManager.playerHitsMonster()) {
                    endGame("YOU DIED");
                    continue;
                }

                long now = System.currentTimeMillis();
                if (now - monsterManager.getLastMoveTime() >= 250) {
                    monsterManager.setLastMoveTime(now);
                    monsterManager.moveMonstersRandomly(state.getMap());

                    if (playerManager.playerHitsMonster()) {
                        endGame("YOU DIED");
                        continue;
                    }
                }

                Thread.sleep(50);
            } catch (IOException | InterruptedException e) {
                running = false;
            } catch (RuntimeException e) {
                handlePlayerEvent(e.getMessage());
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
        if (!timeManager.isPaused()) {
            timeManager.pause();

            int choice;
            try {
                choice = view.showPauseMenu(
                        state.getCoinsCollected(),
                        state.getTotalCoins(),
                        timeManager.getRemainingTime()
                );
            } catch (IOException e) {
                endGame("ERROR");
                return;
            }

            if (choice == 1) {
                endGame("GAME OVER");
                return;
            }

            timeManager.resume();
        } else {
            timeManager.resume();
        }
    }


    private void movePlayer(int dx, int dy) {
        try {
            playerManager.movePlayer(dx, dy);
        } catch (RuntimeException e) {
            handlePlayerEvent(e.getMessage());
        }
    }

    private void handlePlayerEvent(String event) {
        switch (event) {
            case "BOMB" -> endGame("YOU STEPPED ON A BOMB!");
            case "ESCAPED" -> endGame("YOU WON! YOU ESCAPED!");
            case "ESCAPE_WITHOUT_ALL_COINS" -> endGame("YOU ESCAPED WITHOUT ALL COINS!");
        }
    }

    private void endGame(String msg) {
        running = false;
        try {
            int choice = view.showEndMenu(msg, timeManager.getElapsedTime(), state.getCoinsCollected(), state.getTotalCoins());
            if (choice == 0) returnToMenu = true;
        } catch (Exception ignored) {}
    }
}
