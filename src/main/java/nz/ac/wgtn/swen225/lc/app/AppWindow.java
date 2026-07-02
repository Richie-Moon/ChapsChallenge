package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.persistency.GameSaver;
import nz.ac.wgtn.swen225.lc.recorder.GameReplayerGUI;
import nz.ac.wgtn.swen225.lc.recorder.Recorder;
import nz.ac.wgtn.swen225.lc.renderer.SoundManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.Arrays;

/**
 * Main application window.
 * Contains a menu bar and a content panel that switches between different screens using a {@link CardLayout}.
 *
 * @author Damon Sue, 300666842
 */
public class AppWindow extends JFrame {

    /**
     * Maximum level number in the game
     */
    public static int MAX_LEVEL = 2;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private int currentLevel = 1;
    private int startTime = 60;
    private String currentLevelFilename = "level1.json";
    private String currentRecordingFilename;
    private Screen currentScreen = Screen.MAIN_MENU;
    private final OverlayManager overlayManager;

    /**
     * Construct a new application window of size 1280x720 with a menu bar and a content panel.
     */
    public AppWindow() {
        super("Chap's Challenge");
        assert SwingUtilities.isEventDispatchThread();

        // Ensure the replay and save directories exist
        File replayDir = ReplaySelectionMenu.DIR;
        if (!replayDir.exists() || !replayDir.isDirectory()) {
            boolean created = replayDir.mkdirs();
            if (!created) {
                System.err.println("Failed to create replay directory: " + replayDir.getAbsolutePath());
            }
        }

        File saveDir = LoadSelectionMenu.DIR;
        if (!saveDir.exists() || !saveDir.isDirectory()) {
            boolean created = saveDir.mkdirs();
            if (!created) {
                System.err.println("Failed to create save directory: " + saveDir.getAbsolutePath());
            }
        }

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (currentScreen == Screen.GAME_PANEL) Recorder.stopRecording();
                System.exit(0);
            }
        });

        SoundManager.loop("lobby_music");
        Maze.setVisitor(new GameVisitor(this));

        setSize(1280, 720);
        setResizable(false);
        setLayout(new BorderLayout());
        setJMenuBar(createMenuBar());

        BackgroundPanel background = new BackgroundPanel();
        setContentPane(background);

        overlayManager = new OverlayManager(this, background);

        // Add all screens to the content panel with their respective names
        Arrays.stream(Screen.values()).forEach(screen -> contentPanel.add(screen.getPanel(this), screen.name()));
        contentPanel.setOpaque(false);

        background.add(contentPanel, BorderLayout.CENTER);
        setScreen(Screen.MAIN_MENU);
        setVisible(true);
    }

    /**
     * Get the current level of the game.
     *
     * @return The current level.
     */
    public int getLevel() {
        return currentLevel;
    }

    /**
     * Set the current level of the game.
     *
     * @param level The level to set as the current level.
     * @throws IllegalArgumentException if the level is out of bounds.
     */
    public void setLevel(int level) {
        if (level < 1 || level > MAX_LEVEL) {
            throw new IllegalArgumentException("Level must be between 1 and " + MAX_LEVEL);
        }
        currentLevel = level;
    }

    /**
     * Get the time left for the current save.
     *
     * @return The time left in seconds.
     */
    public int getStartTime() {
        return startTime;
    }

    /**
     * Set the time left for the current level.
     *
     * @param timeLeft The time left in seconds.
     */
    public void setStartTime(int timeLeft) {
        startTime = timeLeft;
    }


    /**
     * Get the current screen being displayed.
     *
     * @return The current screen.
     */
    public Screen currentScreen() {
        return currentScreen;
    }

    /**
     * Set the current screen to the specified screen.
     *
     * @param screen The screen to set as the current screen.
     */
    public void setScreen(Screen screen) {
        if (overlayManager.isVisible()) overlayManager.hide();

        if (currentScreen == Screen.GAME_PANEL) {
            GamePanel gamePanel = (GamePanel) Screen.GAME_PANEL.getPanel(this);
            gamePanel.stopLevel();
            Recorder.stopRecording();
        }

        SoundManager.stop("enemy_sound");

        if (screen == Screen.GAME_PANEL) {
            SoundManager.stop("lobby_music");
            SoundManager.loop("game_music");
        }
        // Can't be in the above if with the same condition as we want to continue playing game music
        // if we are going from one game panel to another (e.g. restarting a level)
        else if (currentScreen == Screen.GAME_PANEL) {
            SoundManager.stop("game_music");
            SoundManager.loop("lobby_music");
        }

        if (currentScreen == Screen.GAME_REPLAYER) {
            ((GameReplayerGUI) Screen.GAME_REPLAYER.getPanel(this)).stop();
        }

        currentScreen = screen;
        screen.setUp(this);
        cardLayout.show(contentPanel, screen.name());
    }

    /**
     * Get the filename of the level to be loaded.
     *
     * @return The filename of the level.
     */
    public String getLevelFilename() {
        return currentLevelFilename;
    }

    /**
     * Set the filename of the level to be loaded.
     *
     * @param filename The filename of the level.
     */
    public void setLevelFilename(String filename) {
        currentLevelFilename = filename;
    }

    /**
     * Get the filename of the recording to be loaded.
     *
     * @return The filename of the recording.
     */
    public String getRecordingFilename() {
        return currentRecordingFilename;
    }

    /**
     * Set the filename of the recording to be loaded.
     *
     * @param filename The filename of the recording.
     */
    public void setRecordingFilename(String filename) {
        currentRecordingFilename = filename;
    }

    /**
     * Load a game from the specified level description.
     *
     * @param mainDescription The main description of the level.
     * @param subDescription  The sub description of the level.
     */
    public void loadGame(String mainDescription, String subDescription) {
        String[] parts = mainDescription.split(" ");
        int level = Integer.parseInt(parts[1]);
        setLevel(level);
        int timeLeft = Integer.parseInt((parts[parts.length - 2].split("s"))[0]);
        setStartTime(timeLeft);
        setLevelFilename(FileBasedSlotSelectionMenu.filename(mainDescription, subDescription));
        setScreen(Screen.GAME_PANEL);
    }

    /**
     * Replay a recorded game from the specified recording description.
     *
     * @param mainDescription The main description of the recording.
     * @param subDescription  The sub description of the recording.
     */
    public void replayGame(String mainDescription, String subDescription) {
        setRecordingFilename(FileBasedSlotSelectionMenu.filename(mainDescription, subDescription));
        setScreen(Screen.GAME_REPLAYER);
    }

    /**
     * Save the current game and exit to the main menu.
     * Does nothing if not currently in a game.
     */
    public void saveAndExit() {
        if (currentScreen != Screen.GAME_PANEL || Maze.isGameOver()) return;
        SoundManager.play("button");

        int timeLeft = ((GamePanel) Screen.GAME_PANEL.getPanel(this)).timeRemaining();
        String saveTitle = String.format("Level %d - %d Treasure(s) Remaining - %ds Left",
                getLevel(), Maze.treasuresRemaining(), timeLeft);

        GameSaver.save(saveTitle);
        setScreen(Screen.MAIN_MENU);
    }

    /**
     * Pause the current game.
     */
    public void pauseGame() {
        SoundManager.stop("enemy_sound");
        if (currentScreen != Screen.GAME_PANEL || overlayManager.isLevelEndOverlay()) return;

        GamePanel gamePanel = (GamePanel) Screen.GAME_PANEL.getPanel(this);
        gamePanel.pauseGame();
        overlayManager.show(OverlayManager.Overlay.PAUSE);
    }

    /**
     * Resume the current game.
     */
    public void resumeGame() {
        if (currentScreen != Screen.GAME_PANEL || overlayManager.isLevelEndOverlay()) return;

        overlayManager.hide();
        GamePanel gamePanel = (GamePanel) Screen.GAME_PANEL.getPanel(this);
        gamePanel.resumeGame();
    }

    /**
     * Show the help overlay on top of the current game panel.
     */
    public void showHelpOverlay() {
        if (overlayManager.isLevelEndOverlay()) return;
        pauseGame();
        overlayManager.show(OverlayManager.Overlay.HELP);
    }

    /**
     * Hide the help overlay.
     */
    public void hideHelpOverlay() {
        overlayManager.hide();
        resumeGame();
    }

    /**
     * Show the level won overlay.
     */
    public void showLevelWonOverlay() {
        overlayManager.show(OverlayManager.Overlay.LEVEL_WON);
    }

    /**
     * Show the level lost overlay.
     */
    public void showLevelLostOverlay() {
        pauseGame();
        overlayManager.show(OverlayManager.Overlay.LEVEL_LOST);
    }

    /**
     * Start the specified level of the game.
     *
     * @param level The level to start (1 or 2).
     */
    public void startLevel(int level) {
        setLevel(level);
        setStartTime(60);
        setLevelFilename("level" + level + ".json");
        setScreen(Screen.GAME_PANEL);
    }

    /**
     * Create the menu bar for the application window.
     *
     * @return The created menu bar.
     */
    private JMenuBar createMenuBar() {
        return Menu.create()
                .withMenu("File", b -> b
                        .addItem("Load Game", Utility.actionWithSound(e -> setScreen(Screen.LOAD_MENU), "button"), KeyBind.LOAD_GAME)
                        .addItem("Exit", Utility.actionWithSound(e -> setScreen(Screen.MAIN_MENU), "button"), KeyBind.EXIT_NO_SAVE)
                        .addItem("Save and Exit", e -> saveAndExit(), KeyBind.SAVE_AND_EXIT)
                )
                .withMenu("Game", b -> b
                        .addItem("Pause", e -> pauseGame(), KeyBind.PAUSE)
                        .addItem("Resume", e -> resumeGame(), KeyBind.RESUME)
                )
                .withMenu("Level", b -> b
                        .addItem("Start Level 1", Utility.actionWithSound(e -> startLevel(1), "button"), KeyBind.START_LEVEL_1)
                        .addItem("Start Level 2", Utility.actionWithSound(e -> startLevel(2), "button"), KeyBind.START_LEVEL_2)
                )
                .withMenu("Help", b -> b
                        .addItem("Game Rules", Utility.actionWithSound(e -> showHelpOverlay(), "button"))
                )
                .build();
    }
}
