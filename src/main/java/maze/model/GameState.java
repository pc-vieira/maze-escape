package maze.model;

import java.util.List;

public class GameState {
    private final GameMap map;
    private final Player player;
    private final List<Monster> monsters;
    private int coinsCollected = 0;
    private final int totalCoins;
    private final long timeLimit;
    private long startTime;
    private long pausedTimeAccumulated = 0;
    private boolean paused = false;

    public GameState(GameMap map, Player player, List<Monster> monsters, long timeLimit) {
        this.map = map;
        this.player = player;
        this.monsters = monsters;
        this.totalCoins = map.countCoins();
        this.timeLimit = timeLimit;
        this.startTime = System.currentTimeMillis();
    }

    public GameMap getMap() { return map; }
    public Player getPlayer() { return player; }
    public List<Monster> getMonsters() { return monsters; }
    public int getCoinsCollected() { return coinsCollected; }
    public int getTotalCoins() { return totalCoins; }
    public long getTimeLimit() { return timeLimit; }

    public long getElapsedTime() {
        return System.currentTimeMillis() - startTime - pausedTimeAccumulated;
    }

    public long getRemainingTime() {
        long remaining = timeLimit - getElapsedTime();
        return Math.max(0, remaining);
    }

    public boolean isPaused() { return paused; }
    public void pause() { paused = true; }
    public void resume() { paused = false; }
    public void addPausedTime(long delta) { pausedTimeAccumulated += delta; }

    public void collectCoin() { coinsCollected++; }

    public boolean playerAtExit() {
        int px = player.getX();
        int py = player.getY();
        return map.isExit(px, py);
    }

    public boolean playerSteppedOnBomb() {
        int px = player.getX();
        int py = player.getY();
        return map.isBomb(px, py);
    }

    public boolean playerHitsMonster() {
        for (Monster m : monsters) {
            if (m.getX() == player.getX() && m.getY() == player.getY()) return true;
        }
        return false;
    }

    public boolean allCoinsCollected() {
        return coinsCollected == totalCoins;
    }
}
