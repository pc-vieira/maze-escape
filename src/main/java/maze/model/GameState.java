package maze.model;

import java.util.List;

public class GameState {
    private final GameMap map;
    private final Player player;
    private final List<Monster> monsters;
    private int coins = 0;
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
    public int getCoins() { return coins; }
    public int getTotalCoins() { return totalCoins; }
    public long getTimeLimit() { return timeLimit; }
    public long getElapsedTime() { return System.currentTimeMillis() - startTime - pausedTimeAccumulated; }
    public long getRemainingTime() { return timeLimit - getElapsedTime(); }
    public boolean isPaused() { return paused; }
    public void pause() { paused = true; }
    public void resume() { paused = false; }
    public void addPausedTime(long delta) { pausedTimeAccumulated += delta; }
    public void collectCoin() { coins++; }
    public boolean allCoinsCollected() { return coins == totalCoins; }
    public boolean playerOnExit() {
        int px = player.getX();
        int py = player.getY();
        return map.isExit(px, py);
    }
}
