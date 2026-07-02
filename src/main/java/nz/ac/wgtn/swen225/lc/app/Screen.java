package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;

import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.persistency.GameLoader;
import nz.ac.wgtn.swen225.lc.persistency.SaveInfo;
import nz.ac.wgtn.swen225.lc.recorder.GameReplayerGUI;
import nz.ac.wgtn.swen225.lc.recorder.Recorder;

/**
 * Factory interface for creating panels.
 *
 * @author Damon Sue, 300666842
 */
@FunctionalInterface
interface PanelFactory {
    /**
     * Create a new panel for the given application window.
     *
     * @param window the application window
     * @return the created panel
     */
    JPanel create(AppWindow window);
}

/**
 * Functional interface for setting up actions before showing a screen.
 *
 * @author Damon Sue, 300666842
 */
@FunctionalInterface
interface BeforeShow {
    /**
     * Set up actions before showing the screen.
     *
     * @param window the application window
     */
    void setUp(AppWindow window);
}

/**
 * Enum representing different screens in the application.
 *
 * @author Damon Sue, 300666842
 */
public enum Screen implements BeforeShow {
    /**
     * The screen for the main menu
     */
    MAIN_MENU(MainMenuPanel::new) {
        /**
         * Set up the main menu by refreshing the level selector.
         * @param window the application window
         */
        @Override
        public void setUp(AppWindow window) {
            MainMenuPanel mainMenu = (MainMenuPanel) getPanel(window);
            mainMenu.refreshLevelSelector();
            mainMenu.refreshResumeButton();
        }
    },

    /**
     * The screen for the key rebinding menu
     */
    REBIND_MENU(RebindPanel::new),

    /**
     * The screen for the load game menu
     */
    LOAD_MENU(LoadSelectionMenu::new) {
        /**
         * Set up the load menu by refreshing the slot data.
         * @param window the application window
         */
        @Override
        public void setUp(AppWindow window) {
            JPanel panel = getPanel(window);
            if (panel instanceof LoadSelectionMenu loadMenu) {
                loadMenu.refreshSlots();
            }
        }
    },

    /**
     * The screen for playing the game
     */
    GAME_PANEL(GamePanel::new) {
        /**
         * Set up the game panel by refreshing key bindings.
         * @param window the application window
         */
        @Override
        public void setUp(AppWindow window) {
            JPanel panel = getPanel(window);
            if (panel instanceof GamePanel gp) {
                Maze.clearBoard();
                SaveInfo saveInfo = gp.loadLevel(window.getLevelFilename());
                gp.setUp(window.getLevel(), window.getStartTime());
                Recorder.of(saveInfo, window.getLevel(), window.getStartTime());
            }
        }
    },

    /**
     * The screen for the replay selection menu
     */
    REPLAY_MENU(ReplaySelectionMenu::new) {
        /**
         * Set up the replay menu by refreshing the slot data.
         * @param window the application window
         */
        @Override
        public void setUp(AppWindow window) {
            JPanel panel = getPanel(window);
            if (panel instanceof ReplaySelectionMenu replayMenu) {
                replayMenu.refreshSlots();
            }
        }
    },

    /**
     * The screen for replaying a game
     */
    GAME_REPLAYER(GameReplayerGUI::new) {
        @Override
        public void setUp(AppWindow window) {
            JPanel panel = getPanel(window);
            if (panel instanceof GameReplayerGUI replayer) {
                Recorder recorder = replayer.loadRecording(window.getRecordingFilename());
                Maze.clearBoard();
                GameLoader.createObjects(recorder.baseState());
                replayer.setUp(window.getLevel(), 60);
            }
        }
    };

    private final PanelFactory factory;
    private JPanel cachedPanel;

    /**
     * Constructor for Screen enum.
     *
     * @param factory the factory to create the panel
     */
    Screen(PanelFactory factory) {
        this.factory = factory;
    }

    /**
     * Get the cached panel associated with this screen.
     *
     * @param window the application window
     * @return the panel for this screen
     */
    public JPanel getPanel(AppWindow window) {
        if (cachedPanel == null) {
            cachedPanel = factory.create(window);
            cachedPanel.setOpaque(false);
        }
        return cachedPanel;
    }

    /**
     * Set up actions before showing this screen.
     * Default implementation does nothing.
     *
     * @param window the application window
     */
    @Override
    public void setUp(AppWindow window) {
    }
}
