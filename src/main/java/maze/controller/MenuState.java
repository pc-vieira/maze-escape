package maze.controller;

import java.io.IOException;

public interface MenuState {
    void update(MenuController context) throws IOException, InterruptedException;
}
