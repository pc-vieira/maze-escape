package maze.model;

public class Player {

    private Position position = new Position(1, 1);

    public int getX() {
        return position.getX();
    }

    public int getY() {
        return position.getY();
    }

    public void setPosition(int newX, int newY) {
        this.position = new Position(newX, newY);
    }
    public void move(int dx, int dy) {
        this.position = this.position.move(dx, dy);
    }
}


