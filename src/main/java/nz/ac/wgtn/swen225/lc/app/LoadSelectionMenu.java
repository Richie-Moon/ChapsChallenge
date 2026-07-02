package nz.ac.wgtn.swen225.lc.app;

import java.io.File;

/**
 * A menu for selecting a saved game to load from file.
 *
 * @author Damon Sue, 300666842
 */
class LoadSelectionMenu extends FileBasedSlotSelectionMenu {

    /**
     * Directory where save files are stored.
     */
    public static final File DIR = new File("src/main/resources/levels/saves");

    /**
     * Construct a new load selection menu.
     *
     * @param window the application window
     */
    public LoadSelectionMenu(AppWindow window) {
        super(window, "Load Game", "Select a slot to load",
                slotData -> window.loadGame(slotData.mainDesc(), slotData.subDesc()), DIR);
    }

}
