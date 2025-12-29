package maze.model;

import java.util.List;

public class GameState {
    private final GameMap map;
    private final Player player;
    private final List<Monster> monsters;
    private int coinsCollected = 0;
    private final int totalCoins;

    public GameState(GameMap map, Player player, List<Monster> monsters) {
        this.map = map;
        this.player = player;
        this.monsters = monsters;
        this.totalCoins = map.countCoins();
    }

    public GameMap getMap() { return map; }
    public Player getPlayer() { return player; }
    public List<Monster> getMonsters() { return monsters; }
    public int getCoinsCollected() { return coinsCollected; }
    public int getTotalCoins() { return totalCoins; }

    public void collectCoin() { coinsCollected++; }
}
