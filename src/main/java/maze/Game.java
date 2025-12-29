package maze;

import maze.controller.GameController;
import maze.controller.MenuController;
import maze.model.GameMap;
import maze.view.GameView;
import maze.view.MenuView;
import maze.view.MenuViewPort;

public class Game {
    public static void main(String[] args) {
        GameView view = null;
        try {
            view = new GameView();

            while (true) {
                MenuViewPort menuView = new MenuView(view.getScreen());
                MenuController menu = new MenuController(menuView);

                int level = menu.chooseLevel();
                if (level == 0) break;

                GameMap map = new GameMap(level);
                GameController controller = new GameController(view, map, level);
                controller.start();

                if (!controller.shouldReturnToMenu()) break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (view != null) {
                try {
                    view.getScreen().stopScreen();
                    view.getTerminal().close();
                } catch (Exception ignored) {}
            }
        }
    }
}
