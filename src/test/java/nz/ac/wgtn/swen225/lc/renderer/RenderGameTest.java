package nz.ac.wgtn.swen225.lc.renderer;

import nz.ac.wgtn.swen225.lc.app.AppWindow;
import nz.ac.wgtn.swen225.lc.app.GamePanel;
import nz.ac.wgtn.swen225.lc.app.Screen;
import nz.ac.wgtn.swen225.lc.domain.*;

import javax.swing.*;
import java.awt.*;

public class RenderGameTest {
    public static void main(String[] args) {
        Player p = (Player)Interactable.of("p");
        Maze.setupBoard(getBaseMaze(), 1, p);
        AppWindow window = new AppWindow();
        JPanel gameScreen = Screen.GAME_PANEL.getPanel(window);
        RenderGame renderer = new RenderGame();
        renderer.setOpaque(false);
        gameScreen.add(renderer);
        int delay = 3000;
        Timer timer = new Timer(delay, e -> {
            Maze.move(Direction.RIGHT);
            renderer.updateGrid();
            ((Timer)e.getSource()).stop();
        });
        timer.setRepeats(false);
        timer.start();
    }

    public static Tile f() {
        Tile f = Tile.of("f");
        f.interactable(Interactable.of(""));
        return f;
    }

    public static Interactable t() {
        return Interactable.of("t");
    }

    public static Tile[][] getBaseMaze() {
        Tile w = Tile.of("w");
        Interactable empty = Interactable.of("");
        w.interactable(empty);

        Interactable p = Interactable.of("p");
        ((Player)p).location(new Maze.Point(4, 4));
        Tile fp = Tile.of("f");
        fp.interactable(p);

        Tile ft = Tile.of("f");
        ft.interactable(t());

        return new Tile[][]{
                {w, w, w, w, w, w, w, w, w, w},
                {w, f(), f(), f(), f(), f(), f(), f(), f(), w},
                {w, f(), f(), f(), f(), f(), f(), f(), f(), w},
                {w, f(), f(), f(), f(), ft, f(), f(), f(), w},
                {w, f(), f(), f(), fp, f(), f(), f(), f(), w},
                {w, f(), f(), f(), f(), f(), f(), f(), f(), w},
                {w, f(), f(), f(), f(), f(), f(), f(), f(), w},
                {w, f(), f(), w, f(), f(), f(), f(), f(), w},
                {w, w, w, w, w, w, w, w, w, w}
        };
    }
}
