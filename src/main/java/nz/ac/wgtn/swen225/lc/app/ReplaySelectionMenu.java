package nz.ac.wgtn.swen225.lc.app;

import java.io.File;

/**
 * A menu for selecting a replay to watch from file.
 *
 * @author Damon Sue, 300666842
 */
public class ReplaySelectionMenu extends FileBasedSlotSelectionMenu {

    /**
     * The directory containing the replay files.
     */
    public static final File DIR = new File("src/main/resources/recordings");

    /**
     * Construct a new replay selection menu.
     *
     * @param window the application window
     */
    public ReplaySelectionMenu(AppWindow window) {
        super(window, "Replay Game", "Select a slot to replay",
                slotData -> window.replayGame(slotData.mainDesc(), slotData.subDesc()), DIR);
    }
}
