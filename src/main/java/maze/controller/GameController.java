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

    public GameController(GameView view) {
        this.view = view;
    }

    public void start() throws Exception {

        while (running) {

            // Desenha o jogo
            view.render(map.getMap(), player.getX(), player.getY());

            // Lê input do teclado
            KeyStroke key = view.getTerminal().pollInput();

            if (key != null) {

                if (key.getKeyType() == KeyType.Escape) {
                    running = false; // sair do jogo
                }

                if (key.getKeyType() == KeyType.Character) {
                    char c = key.getCharacter();

                    int newX = player.getX();
                    int newY = player.getY();

                    if (c == 'w') newY--;
                    if (c == 's') newY++;
                    if (c == 'a') newX--;
                    if (c == 'd') newX++;

                    player.move(newX, newY, map);

                    // verifica se chegou à saída
                    if (map.isExit(player.getX(), player.getY())) {
                        running = false;
                    }
                }
            }

            Thread.sleep(50); // pequeno delay para o jogo não ir demasiado rápido
        }

        view.getTerminal().close();
    }
}
