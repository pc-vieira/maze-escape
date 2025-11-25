package maze.model;

public class Player {
    private int x = 1;
    private int y = 1;

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosition(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }
}
