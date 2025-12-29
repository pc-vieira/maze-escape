package maze.manager;

import maze.model.GameMap;
import maze.model.Player;
import maze.model.GameState;

public class PlayerManager {
    private final Player player;
    private final GameMap map;
    private final GameState state;
    private final MonsterManager monsterManager;

    public PlayerManager(GameState state, MonsterManager monsterManager) {
        this.state = state;
        this.player = state.getPlayer();
        this.map = state.getMap();
        this.monsterManager = monsterManager;
    }

    public void movePlayer(int dx, int dy) {
        int nx = player.getX() + dx;
        int ny = player.getY() + dy;

        char[][] grid = map.getMap();
        if (ny < 0 || ny >= grid.length || nx < 0 || nx >= grid[0].length) return;
        if (map.isWall(nx, ny)) return;

        player.move(dx, dy);

        int px = player.getX();
        int py = player.getY();

        if (map.isCoin(px, py)) {
            map.removeCoin(px, py);
            state.collectCoin();
        }

        if (map.isBomb(px, py)) {
            throw new RuntimeException("BOMB");
        }

        if (map.isExit(px, py)) {
            if (state.getCoinsCollected() < state.getTotalCoins()) {
                throw new RuntimeException("ESCAPE_WITHOUT_ALL_COINS");
            } else {
                throw new RuntimeException("ESCAPED");
            }
        }

        if (monsterManager.playerHitsMonster(player)) {
            throw new RuntimeException("HIT_MONSTER");
        }
    }

    public boolean playerHitsMonster() {
        return monsterManager.playerHitsMonster(player);
    }
}
