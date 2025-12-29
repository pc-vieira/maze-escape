package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import java.io.IOException;

public class StartMenuState implements MenuState {

    private final long startTime;

    public StartMenuState() {
        this.startTime = System.currentTimeMillis();
    }

    @Override
    public void update(MenuController context) throws IOException, InterruptedException {
        long elapsed = System.currentTimeMillis() - startTime;
        boolean highlight = (elapsed / 350) % 2 == 0;

        context.getView().renderStartMenu(highlight);

        KeyStroke key = context.getView().pollInput();
        if (key != null) {
            KeyType type = key.getKeyType();
            if (type == KeyType.Enter) context.changeState(new LevelSelectState());
            else if (type == KeyType.Escape || type == KeyType.EOF) context.cancel();
        }

        Thread.sleep(60);
    }
}
