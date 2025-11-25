package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;

import maze.model.GameMap;
import maze.model.Player;
import maze.view.GameView;

public class GameController {

    private GameMap map = new GameMap();
    private Player player = new Player();
    private GameView view;

    private boolean running = true;

    private int coins = 0;
    private int totalCoins;

    public GameController(GameView view) {
        this.view = view;
        this.totalCoins = countCoins();
    }

    private int countCoins() {
        int count = 0;
        char[][] m = map.getMap();
        for (int y = 0; y < m.length; y++) {
            for (int x = 0; x < m[0].length; x++) {
                if (m[y][x] == 'o') count++;
            }
        }
        return count;
    }

    public void start() throws Exception {

        while (running) {

            view.render(map.getMap(), player.getX(), player.getY());

            KeyStroke key = view.getTerminal().pollInput();

            if (key != null) {

                if (key.getKeyType() == KeyType.Escape) running = false;

                if (key.getKeyType() == KeyType.Character) {

                    char c = key.getCharacter();

                    int newX = player.getX();
                    int newY = player.getY();

                    if (c == 'w') newY--;
                    if (c == 's') newY++;
                    if (c == 'a') newX--;
                    if (c == 'd') newX++;

                    player.move(newX, newY, map);


                    if (map.isBomb(player.getX(), player.getY())) {
                        view.showMessage("BOOM! PERDESTE!");
                        Thread.sleep(2000);
                        running = false;
                    }


                    if (map.isCoin(player.getX(), player.getY())) {
                        map.removeCoin(player.getX(), player.getY());
                        coins++;
                        if (coins == totalCoins) {
                            view.showMessage("VENCESTE!");
                            Thread.sleep(2000);
                            running = false;
                        }
                    }


                    if (map.isExit(player.getX(), player.getY())) {
                        view.showMessage("SAÍDA ALCANÇADA!");
                        Thread.sleep(2000);
                        running = false;
                    }
                }
            }

            Thread.sleep(50);
        }

        view.getTerminal().close();
    }
}
