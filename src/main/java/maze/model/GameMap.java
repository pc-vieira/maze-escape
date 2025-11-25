package maze.model;

public class GameMap {

    private char[][] map = {
            {'#','#','#','#','#','#','#','#','#','#'},
            {'#','.','.','.','o','.','.','+','.','#'},
            {'#','.','#','#','.','#','#','#','.','#'},
            {'#','.','.','#','.','o','.','#','.','#'},
            {'#','#','.','#','#','#','.','#','.','#'},
            {'#','.','.','.','.','.','.','.','o','#'},
            {'#','.','#','#','#','#','#','#','.','#'},
            {'#','.','.','.','+','.','.','#','.','#'},
            {'#','.','#','#','#','#','.','#','E','#'},
            {'#','#','#','#','#','#','#','#','#','#'}
    };

    public char[][] getMap() {
        return map;
    }

    public boolean isWall(int x, int y) {
        return map[y][x] == '#';
    }

    public boolean isExit(int x, int y) {
        return map[y][x] == 'E';
    }

    public boolean isCoin(int x, int y) {
        return map[y][x] == 'o';
    }

    public void removeCoin(int x, int y) {
        if (map[y][x] == 'o') map[y][x] = '.';
    }

    public boolean isBomb(int x, int y) {
        return map[y][x] == '+';
    }
}
