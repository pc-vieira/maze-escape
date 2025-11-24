package maze.model;

public class Player {

    private int x = 1;   // posição inicial
    private int y = 1;

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void move(int newX, int newY, GameMap map) {
        // Só muda se não for parede
        if (!map.isWall(newX, newY)) {
            this.x = newX;
            this.y = newY;
        }
    }
}
