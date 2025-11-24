package maze;

import maze.controller.GameController;
import maze.view.GameView;

public class Game {
    public static void main(String[] args) {
        try {
            GameView view = new GameView();
            GameController controller = new GameController(view);
            controller.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
