package maze.manager;

import maze.model.GameMap;
import maze.model.Monster;
import maze.model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MonsterManager {
    private final List<Monster> monsters = new ArrayList<>();
    private final Random rng = new Random();

    public MonsterManager(GameMap map, Player player, int level) {
        spawnMonsters(map, player, level);
    }

    private void spawnMonsters(GameMap map, Player player, int level) {
        List<int[]> empties = new ArrayList<>();
        char[][] grid = map.getMap();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (map.isEmptyFloor(x, y) && !(x == player.getX() && y == player.getY())) {
                    empties.add(new int[]{x, y});
                }
            }
        }
        int count = Math.max(1, Math.min(4, level));
        for (int i = 0; i < count && !empties.isEmpty(); i++) {
            int idx = rng.nextInt(empties.size());
            int[] pos = empties.remove(idx);
            monsters.add(new Monster(pos[0], pos[1]));
        }
    }

    public void moveMonstersRandomly(GameMap map) {
        for (Monster m : monsters) m.moveRandom(map);
    }


    public boolean playerHitsMonster(Player player) {
        for (Monster m : monsters) {
            if (m.getX() == player.getX() && m.getY() == player.getY()) return true;
        }
        return false;
    }

    public List<Monster> getMonsters() {
        return monsters;
    }

    private long lastMoveTime = 0;

    public long getLastMoveTime() {
        return lastMoveTime;
    }

    public void setLastMoveTime(long time) {
        lastMoveTime = time;
    }

}
