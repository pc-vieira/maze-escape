package maze.controller;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import java.io.IOException;

public class LevelSelectState implements MenuState {

    private final String[] options = {
            "Map 1 - easy",
            "Map 2 - medium",
            "Map 3 - hard",
            "Map 4 - extreme"
    };

    private int selected = 0;
    private long tick = 0;

    @Override
    public void update(MenuController context) throws IOException, InterruptedException {
        context.getView().renderLevelMenu(options, selected, tick);
        tick++;

        KeyStroke key = context.getView().pollInput();
        if (key != null) {
            KeyType type = key.getKeyType();

            if (type == KeyType.Character) {
                char c = Character.toUpperCase(key.getCharacter());
                if (c == 'W') selected = (selected + options.length - 1) % options.length;
                if (c == 'S') selected = (selected + 1) % options.length;
            } else {
                switch (type) {
                    case ArrowUp -> selected = (selected + options.length - 1) % options.length;
                    case ArrowDown -> selected = (selected + 1) % options.length;
                    case Enter -> context.finishWithLevel(selected + 1);
                    case Escape, EOF -> context.cancel();
                }
            }
        }

        Thread.sleep(70);
    }
}
