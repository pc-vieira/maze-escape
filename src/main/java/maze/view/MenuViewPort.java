package maze.view;

import com.googlecode.lanterna.input.KeyStroke;
import java.io.IOException;

public interface MenuViewPort {
    void renderStartMenu(boolean highlightStart) throws IOException;
    void renderLevelMenu(String[] options, int selectedIndex, long tick) throws IOException;
    KeyStroke pollInput() throws IOException;
}
