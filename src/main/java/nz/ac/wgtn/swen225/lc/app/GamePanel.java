package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.domain.Player;
import nz.ac.wgtn.swen225.lc.persistency.GameLoader;
import nz.ac.wgtn.swen225.lc.persistency.SaveInfo;
import nz.ac.wgtn.swen225.lc.recorder.Recorder;
import nz.ac.wgtn.swen225.lc.renderer.RenderGame;
import nz.ac.wgtn.swen225.lc.renderer.SoundManager;

/**
 * Game menu where the game is played, including the side panel for inventory and status.
 *
 * @author Damon Sue, 300666842
 */
public class GamePanel extends JPanel {

    private final AppWindow window;
    private Timer countdownTimer;
    private Timer enemyTimer;
    private int timeRemaining;
    private long lastTickTime;
    private long lastEnemyMoveTime;
    private long pauseStartTime;
    private final SidePanel sidePanel;

    /**
     * Create the panel for the game to be played in.
     *
     * @param window the application window
     */
    public GamePanel(AppWindow window) {
        this.window = window;

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.X_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 50, 0));
        mainPanel.setOpaque(false);

        RenderGame gamePanel = new RenderGame();
        gamePanel.setPreferredSize(new Dimension(64 * 9, 64 * 9));
        gamePanel.setOpaque(false);

        sidePanel = new SidePanel();
        sidePanel.setPreferredSize(new Dimension(300, 525));

        mainPanel.add(gamePanel);
        mainPanel.add(Box.createHorizontalStrut(150));
        mainPanel.add(sidePanel);
        add(mainPanel);
    }

    /**
     * Start the countdown timer for the level.
     *
     * @param seconds The number of seconds for the countdown.
     */
    public void startCountdown(int seconds) {

        // Ensure any existing timers are stopped before starting a new level
        stopLevel();

        timeRemaining = seconds;
        lastTickTime = System.currentTimeMillis();

        if (countdownTimer != null) {
            countdownTimer.stop();
        }

        countdownTimer = new Timer(100, e -> {
            long currentTime = System.currentTimeMillis();
            long timeElapsed = currentTime - lastTickTime;

            if (timeElapsed >= 1000) {
                timeRemaining--;
                sidePanel.updateTime(timeRemaining);
                lastTickTime = currentTime;

                if (timeRemaining <= 0) {
                    Maze.player().kill();
                }
            }
        });
        countdownTimer.start();

        startEnemyTimer();
    }

    /**
     * Start the enemy movement timer.
     */
    private void startEnemyTimer() {
        if (enemyTimer != null) {
            enemyTimer.stop();
        }

        lastEnemyMoveTime = System.currentTimeMillis();

        enemyTimer = new Timer(100, e -> {
            long currentTime = System.currentTimeMillis();
            long timeElapsed = currentTime - lastEnemyMoveTime;

            if (timeElapsed >= 500) {
                lastEnemyMoveTime = currentTime;

                Maze.visitor().onTimer();
                repaint();
            }
        });

        enemyTimer.start();
    }

    /**
     * Pause the game by stopping the countdown timer and clearing key bindings.
     */
    public void pauseGame() {
        if (countdownTimer != null && countdownTimer.isRunning()) {
            Recorder.pauseTimer();
            if (Player.instance().isFrozen()) Player.instance().pauseTimer();

            pauseStartTime = System.currentTimeMillis();
            countdownTimer.stop();
        }

        if (enemyTimer != null && enemyTimer.isRunning()) {
            enemyTimer.stop();
        }

        getInputMap().clear();
        getActionMap().clear();
    }

    /**
     * Resume the game by restarting the countdown timer and refreshing key bindings.
     */
    public void resumeGame() {
        if (countdownTimer.isRunning()) return;
        if (countdownTimer != null && timeRemaining > 0) {
            Recorder.resumeTimer();
            if (Player.instance().isFrozen()) Player.instance().resumeTimer();

            long pauseDuration = System.currentTimeMillis() - pauseStartTime;
            lastTickTime += pauseDuration;
            lastEnemyMoveTime += pauseDuration;
            countdownTimer.start();
        }

        if (enemyTimer != null) {
            enemyTimer.start();
        }

        refreshKeyBinds();
    }

    /**
     * Get the countdown timer.
     *
     * @return The countdown timer.
     */
    public Timer timer() {
        return countdownTimer;
    }

    /**
     * Stop the level and the countdown timer.
     */
    public void stopLevel() {
        if (countdownTimer != null) {
            countdownTimer.stop();
        }

        if (enemyTimer != null) {
            enemyTimer.stop();
        }
    }

    /**
     * Get the side panel for updating inventory and status.
     *
     * @return The side panel.
     */
    public SidePanel sidePanel() {
        return sidePanel;
    }

    /**
     * Load a level from the specified path.
     *
     * @param levelPath The path to the level file.
     * @return The loaded SaveInfo object.
     */
    public SaveInfo loadLevel(String levelPath) {
        try {
            return GameLoader.load(levelPath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load level: " + e.getMessage(), e);
        }
    }

    /**
     * Set up the game panel for a new level.
     *
     * @param level The level number.
     * @param time  The time limit for the level in seconds.
     */
    public void setUp(int level, int time) {
        startCountdown(time);
        sidePanel.setInitialValues(level, time, Maze.treasuresRemaining());
        sidePanel.update();
        refreshKeyBinds();
        repaint();
    }

    /**
     * Get the remaining time in seconds.
     *
     * @return The remaining time.
     */
    public int timeRemaining() {
        return timeRemaining;
    }

    /**
     * <P>Refresh the key binds for player movement based on the current settings.</P>
     * <P>This method is called whenever the game menu is switched to.</P>
     */
    public void refreshKeyBinds() {
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();

        inputMap.clear();
        actionMap.clear();

        for (KeyBind kb : KeyBind.movementBinds()) {
            // Bind the key to the action
            inputMap.put(kb.get(), kb.name());
            actionMap.put(kb.name(), new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Extract the direction from the enum name (e.g., MOVE_UP -> "up")
                    String movementDirection = kb.name().split("_")[1].toLowerCase();

                    if (!Player.instance().isFrozen()) Recorder.addAction(movementDirection);
                    SoundManager.queuedSound = null;
                    SoundManager.queuedPriority = 0;
                    Maze.move(Direction.fromString(movementDirection));

                    SoundManager.playQueuedSound();
                    repaint();
                }
            });
        }
    }
}

