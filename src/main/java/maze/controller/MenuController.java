package maze.controller;

import maze.view.MenuViewPort;
import java.io.IOException;

public class MenuController {

    private final MenuViewPort view;
    private MenuState state;
    private boolean running;
    private int selectedLevel;

    public MenuController(MenuViewPort view) {
        this.view = view;
    }

    public int chooseLevel() throws IOException, InterruptedException {
        selectedLevel = 0;
        running = true;
        state = new StartMenuState();

        while (running && state != null) state.update(this);

        return selectedLevel;
    }

    MenuViewPort getView() { return view; }

    void changeState(MenuState next) { this.state = next; }

    void finishWithLevel(int level) {
        this.selectedLevel = level;
        this.running = false;
    }

    void cancel() {
        this.selectedLevel = 0;
        this.running = false;
    }
}
