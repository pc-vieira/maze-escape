package maze;

import maze.controller.GameController;
import maze.controller.MenuController;
import maze.model.GameMap;
import maze.view.GameView;
import maze.view.MenuView;
import maze.view.MenuViewPort;


public class Game {
    public static void main(String[] args) {
        try {
            GameView view = new GameView();

            MenuViewPort menuView = new MenuView(view.getScreen());
            MenuController menu = new MenuController(menuView);

            int level = menu.chooseLevel();


            if (level == 0) {
                view.getScreen().stopScreen();
                view.getTerminal().close();
                return;
            }

            GameMap map = new GameMap(level);
            GameController controller = new GameController(view, map, level);
            controller.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

