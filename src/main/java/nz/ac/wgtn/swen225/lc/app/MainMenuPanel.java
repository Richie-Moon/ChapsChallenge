package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.renderer.SoundManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.List;

/**
 * Main menu panel for the application.
 * This panel includes buttons for playing the game, loading a game, viewing recordings, rebinding keys, and exiting the application.
 *
 * @author Damon Sue, 300666842
 */
public class MainMenuPanel extends JPanel {

    private JComboBox<String> levelSelector;
    private boolean programUpdate = false;
    private AppWindow window;

    /**
     * Enum representing the buttons in the main menu.
     * Each button has a text label and an associated action to be performed when clicked.
     *
     * @author Damon Sue, 300666842
     */
    private enum MenuButton {

        /**
         * The Play menu button which starts a new game.
         */
        PLAY("New Game", w -> w.startLevel(w.getLevel())),

        /**
         * The Resume menu button which resumes the last saved game.
         */
        RESUME("Resume Game", w -> {
            FileBasedSlotSelectionMenu loadMenu = (FileBasedSlotSelectionMenu) Screen.LOAD_MENU.getPanel(w);
            SlotSelectionMenu.SlotData lastSave = loadMenu.getSortedSlots().getFirst();
            w.loadGame(lastSave.mainDesc(), lastSave.subDesc());
        }),

        /**
         * The Load menu button which opens the load game menu.
         */
        LOAD("Load Game", w -> w.setScreen(Screen.LOAD_MENU)),

        /**
         * The Replay menu button which opens the recordings menu.
         */
        REPLAY("Recordings", w -> w.setScreen(Screen.REPLAY_MENU)),

        /**
         * The Rebind menu button which opens the key rebinding menu.
         */
        REBIND("Rebind Keys", w -> w.setScreen(Screen.REBIND_MENU)),

        /**
         * The Exit menu button which exits the application.
         */
        EXIT("Exit", w -> System.exit(0));

        private final String text;
        private final Consumer<AppWindow> action;
        private GameButton button;

        /**
         * Constructor for MenuButton enum.
         *
         * @param text   the text label of the button
         * @param action the action to be performed when the button is clicked
         */
        MenuButton(String text, Consumer<AppWindow> action) {
            this.text = text;
            this.action = action;
        }

        /**
         * Creates a GameButton instance for this menu button.
         *
         * @param window the application window
         * @return a GameButton configured with the button's text and action
         */
        public GameButton button(AppWindow window) {
            return button == null ? button = createButton(window) : button;
        }

        /**
         * Helper method to create a GameButton.
         *
         * @param window the application window
         * @return a new GameButton instance
         */
        private GameButton createButton(AppWindow window) {
            return new GameButton(text, action, window, 350, 40, Component.LEFT_ALIGNMENT, SwingConstants.LEFT);
        }
    }

    /**
     * Constructor for MainMenuPanel. Sets up the layout and adds buttons to the panel.
     *
     * @param window the application window
     */
    public MainMenuPanel(AppWindow window) {
        this.window = window;

        setLayout(new BorderLayout());

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(new EmptyBorder(80, 80, 80, 80));

        menuPanel.add(Box.createVerticalStrut(200));

        menuPanel.add(createSelectorPanel(window));
        menuPanel.add(Box.createVerticalStrut(20));

        // Add each button from the MenuButton enum to the panel
        Arrays.stream(MenuButton.values()).map(b -> b.button(window)).forEach(b -> {
            menuPanel.add(b);
            menuPanel.add(Box.createVerticalStrut(5));
        });
        add(menuPanel, BorderLayout.WEST);
    }

    /**
     * Refresh the state of the resume button based on whether there is a saved game available.
     * The resume button is enabled if there is a last saved game, otherwise it is disabled.
     */
    public void refreshResumeButton() {
        List<SlotSelectionMenu.SlotData> saves = ((FileBasedSlotSelectionMenu) Screen.LOAD_MENU.getPanel(window)).getCurrentSlotData();
        MenuButton.RESUME.button(window).setEnabled(!(saves == null || saves.isEmpty()));
    }


    /**
     * Creates a panel containing a level selector dropdown.
     *
     * @param window the application window
     * @return a JPanel containing the level selector
     */
    private JPanel createSelectorPanel(AppWindow window) {
        JPanel selectorPanel = new JPanel();
        selectorPanel.setLayout(new BoxLayout(selectorPanel, BoxLayout.X_AXIS));
        selectorPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectorPanel.setMaximumSize(new Dimension(350, 30));
        selectorPanel.setOpaque(false);

        // Create an array of levels from 1 to MAX_LEVEL
        String[] levels = IntStream.rangeClosed(1, AppWindow.MAX_LEVEL).mapToObj(i -> "Level " + i).toArray(String[]::new);
        levelSelector = new JComboBox<>(levels);
        levelSelector.setFont(Futura.SIZE_12.bold());

        levelSelector.addActionListener(e -> {
            int level = getSelectedLevel();
            window.setLevel(level);
            window.setLevelFilename("level" + level + ".json");

            if (!programUpdate) {
                SoundManager.play("button");
            }
        });

        selectorPanel.add(levelSelector);
        selectorPanel.add(Box.createHorizontalGlue());

        return selectorPanel;
    }

    /**
     * Get the currently selected level from the level selector dropdown.
     *
     * @return the selected level as an integer
     */
    public int getSelectedLevel() {
        String level = (String) levelSelector.getSelectedItem();
        if (level != null) {
            return Integer.parseInt(level.split(" ")[1]);
        }
        // Default to level 1 if none selected
        return 1;
    }

    /**
     * Refresh the level in AppWindow to match the selected level in the dropdown.
     */
    public void refreshLevelSelector() {
        programUpdate = true;
        levelSelector.setSelectedItem("Level " + window.getLevel());
        programUpdate = false;
    }
}
