package maze.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Monster {
    private int x, y;
    private static final Random RNG = new Random();

    private int dirX = 0, dirY = 0;

    private int prevX, prevY;
    private int prev2X, prev2Y;
    private boolean hasPrev = false;
    private boolean hasPrev2 = false;

    public Monster(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    public void moveRandom(GameMap map) {
        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        List<int[]> moves = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            int nx = x + dx[i];
            int ny = y + dy[i];
            if (map.isWalkable(nx, ny)) moves.add(new int[]{dx[i], dy[i]});
        }

        if (moves.isEmpty()) return;

        if (dirX == 0 && dirY == 0) {
            int[] m = moves.get(RNG.nextInt(moves.size()));
            dirX = m[0];
            dirY = m[1];
        }

        int revX = -dirX;
        int revY = -dirY;

        boolean forwardOk = map.isWalkable(x + dirX, y + dirY);

        int nonReverseCount = 0;
        for (int[] m : moves) {
            if (!(m[0] == revX && m[1] == revY)) nonReverseCount++;
        }

        int chosenDX = dirX;
        int chosenDY = dirY;

        if (forwardOk) {
            boolean atJunction = nonReverseCount >= 2;
            if (atJunction && RNG.nextDouble() < 0.35) {
                int[] m = pickMove(moves, revX, revY);
                chosenDX = m[0];
                chosenDY = m[1];
            }
        } else {
            int[] m = pickMove(moves, revX, revY);
            chosenDX = m[0];
            chosenDY = m[1];
        }

        int nx = x + chosenDX;
        int ny = y + chosenDY;

        boolean twoCellBounce = hasPrev2 && nx == prev2X && ny == prev2Y && moves.size() == 1;
        if (twoCellBounce && RNG.nextDouble() < 0.55) return;

        if (hasPrev) {
            prev2X = prevX;
            prev2Y = prevY;
            hasPrev2 = true;
        }
        prevX = x;
        prevY = y;
        hasPrev = true;

        x = nx;
        y = ny;
        dirX = chosenDX;
        dirY = chosenDY;
    }

    private int[] pickMove(List<int[]> moves, int revX, int revY) {
        List<int[]> candidates = new ArrayList<>();

        for (int[] m : moves) {
            if (!(m[0] == revX && m[1] == revY)) {
                candidates.add(m);
            }
        }
        if (candidates.isEmpty()) candidates = moves;

        if (hasPrev && candidates.size() > 1) {
            candidates.removeIf(m -> (x + m[0] == prevX && y + m[1] == prevY));
            if (candidates.isEmpty()) candidates = moves;
        }

        if (hasPrev2 && candidates.size() > 1) {
            candidates.removeIf(m -> (x + m[0] == prev2X && y + m[1] == prev2Y));
            if (candidates.isEmpty()) candidates = moves;
        }

        return candidates.get(RNG.nextInt(candidates.size()));
    }
}
