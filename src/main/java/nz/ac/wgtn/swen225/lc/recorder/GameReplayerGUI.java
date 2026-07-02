package nz.ac.wgtn.swen225.lc.recorder;

import com.google.gson.Gson;
import nz.ac.wgtn.swen225.lc.app.AppWindow;
import nz.ac.wgtn.swen225.lc.app.GameButton;
import nz.ac.wgtn.swen225.lc.app.Futura;
import nz.ac.wgtn.swen225.lc.app.Screen;
import nz.ac.wgtn.swen225.lc.app.ReplayGamePanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.FileReader;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;

/**
 * GameReplayer is responsible for loading and replaying game recordings.
 * It manages the current recording and uses the ReplayController
 * to control playback operations such as play, pause, and replay speed.
 *
 * @author Jacob Purdue 300664166
 */
public class GameReplayerGUI extends JPanel {
    /**
     * Enum representing the different playback modes.
     */
    public enum PlaybackMode {
        /** Playback mode not yet selected. */
        NOT_SELECTED("Not Selected"),
        /** Playback mode set to automatic. */
        AUTOMATIC("Automatic"),
        /** Playback mode set to manual. */
        STEP_BY_STEP("Step-by-Step");

        private final String displayName;

        PlaybackMode(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    // Playback and recording state variables
    private boolean isPlaying;
    private Recorder currentRecording;
    private final ReplayController controller;
    private final AppWindow appWindow;
    private String currentRecordingFilename;
    private PlaybackMode currentMode = PlaybackMode.NOT_SELECTED;

    // UI Components
    private JSlider timeSlider;
    private JButton playPauseButton;
    private JButton previousFrameButton;
    private JButton nextFrameButton;
    private JLabel timeLabel;
    private JLabel modeLabel;
    private JLabel speedLabel;
    private ReplayGamePanel gameDisplayArea;

    // Playback state
    private int currentTimeMs = 0;
    private int maxTimeMs = 180000; // 180 seconds in milliseconds
    private int startTime = 60;
    private final double[] speedOptions = {0.5, 1.0, 2.0, 4.0, 8.0};
    private int currentSpeedIndex = 1;
    private int displayLevel = 1;
    private final int defaultFreezeTime = 3000;

    // Step-by-step mode vars
    private int currentActionIndex = -1;
    private List<Action> sortedActions = new ArrayList<>();
    private boolean isSeekingFrame = false;

    /**
     * Creates a new GameReplayer instance.
     *
     * @param aw the AppWindow instance that created this GameReplayer instance.
     */
    public GameReplayerGUI(AppWindow aw) {
        this.appWindow = aw;
        this.controller = new ReplayController(this);
        initializeUI(aw);
    }

    /**
     * Initializes the user interface for the GameReplayer by setting up the layout,
     * background, game display area, control panels, and file chooser.
     * <p>
     * - Sets the layout of the main panel to BorderLayout and applies a custom background color. <br>
     * - Creates and configures the game display area, including its size, background color,
     * and border styling. It also includes a label positioned at the center. <br>
     * - Adds the game display area to the center of the main panel. <br>
     * - Creates and adds an enhanced control panel to the bottom of the main panel. <br>
     * - Initializes a file chooser component with a custom file filter to accept
     * directories and files with a `.json` extension to load game recordings. <br>[
     *
     * @param aw the AppWindow instance that created this GameReplayer instance.
     */
    private void initializeUI(AppWindow aw) {
        setLayout(new BorderLayout());
        setBackground(new Color(45, 45, 45));

        // Create game display area (1280x720)
        gameDisplayArea = new ReplayGamePanel(aw);
        add(gameDisplayArea, BorderLayout.CENTER);
        gameDisplayArea.setOpaque(false);

        // Create enhanced control panel
        JPanel controlPanel = createEnhancedControlPanel();
        add(controlPanel, BorderLayout.SOUTH);
    }

    /**
     * Creates an enhanced control panel for the GameReplayer interface, consisting
     * of load section, time control, and playback control sections. The control panel is
     * designed to provide playback management, time adjustment, and speed control
     * features for the game replay functionality.
     *
     * @return a JPanel containing the enhanced control panel with modern styling.
     */
    private JPanel createEnhancedControlPanel() {
        JPanel panel = new JPanel() {
            // To have a transparent background without artifacting paintComponent has to be overridden
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Create semi-transparent background
                g2d.setColor(new Color(47, 36, 53, 150));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2d.dispose();
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        // Time control section
        JPanel timePanel = createTimeControlPanel();
        panel.add(timePanel);
        panel.add(Box.createVerticalStrut(15));

        // Playback control section
        JPanel playbackPanel = createPlaybackControlPanel();
        panel.add(playbackPanel);

        return panel;
    }


    /**
     * Creates a JPanel that provides time control functionality for the game replay.
     * The panel includes a slider for adjusting the replay's current time and a label
     * to display the current time and total duration of the replay. The slider
     * synchronizes with the game replay's current time,
     * updating both the label and the replay playback as the slider is adjusted.
     *
     * @return a JPanel containing the time control elements such as a time slider
     * and a time label for managing and displaying the replay's progress.
     */
    private JPanel createTimeControlPanel() {
        JPanel timePanel = new JPanel(new BorderLayout());
        timePanel.setOpaque(false);

        // Time slider with custom styling
        timeSlider = new JSlider(0, maxTimeMs, 0);
        timeSlider.setOpaque(false);
        timeSlider.setUI(new CustomSliderUI(timeSlider));
        resetSliderListener();

        // Top panel for time, mode, and speed labels with fixed-width sides
        JPanel labelPanel = new JPanel(new BorderLayout());
        labelPanel.setOpaque(false);

        // Left panel with fixed width for time label
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(250, 20));

        timeLabel = new JLabel("Time: " + formatTime(currentTimeMs / 1000) + " / " + formatTime(maxTimeMs / 1000));
        timeLabel.setForeground(GameButton.COLOUR);
        timeLabel.setFont(Futura.SIZE_14.bold());
        leftPanel.add(timeLabel);

        // Right panel with fixed width for speed label
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(250, 20));

        speedLabel = new JLabel(String.format("Speed: %.1fx", speedOptions[currentSpeedIndex]));
        speedLabel.setForeground(GameButton.COLOUR);
        speedLabel.setFont(Futura.SIZE_14.bold());
        rightPanel.add(speedLabel);

        // Mode label in center
        modeLabel = new JLabel("Mode: " + currentMode.toString(), SwingConstants.CENTER);
        modeLabel.setForeground(GameButton.COLOUR);
        modeLabel.setFont(Futura.SIZE_14.bold());

        labelPanel.add(leftPanel, BorderLayout.WEST);
        labelPanel.add(modeLabel, BorderLayout.CENTER);
        labelPanel.add(rightPanel, BorderLayout.EAST);

        timePanel.add(labelPanel, BorderLayout.NORTH);
        timePanel.add(Box.createVerticalStrut(10), BorderLayout.CENTER);
        timePanel.add(timeSlider, BorderLayout.SOUTH);

        return timePanel;
    }

    /**
     * Creates a modern playback control panel with speed controls on the sides and play/pause in the center.
     * The layout is: Speed Down | Main menu | Previous Frame | Play/Pause/Stop | Next Frame | Switch mode | Speed Up
     *
     * @return a JPanel containing the playback control panel with icon-style buttons.
     */
    private JPanel createPlaybackControlPanel() {
        JPanel playbackPanel = new JPanel(new BorderLayout());
        playbackPanel.setBorder(BorderFactory.createEmptyBorder(0, 5, 10, 5));
        playbackPanel.setOpaque(false);

        // Left side panel with main menu and speed decrease
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftPanel.setOpaque(false);

        // Speed decrease button
        JButton speedDecreaseButton = createIconButton("⏪", e -> {
            decreaseSpeed();
            gameDisplayArea.setFreezeTime((int) (defaultFreezeTime / speedOptions[currentSpeedIndex]));
        }, "Slow Down", 50, 30);
        leftPanel.add(speedDecreaseButton);

        // Button to return to recordings menu.
        GameButton backButton = new GameButton("Back", w -> w.setScreen(Screen.REPLAY_MENU), appWindow, 140, 30, Component.CENTER_ALIGNMENT, SwingConstants.CENTER);
        leftPanel.add(backButton);

        // Center panel with frame controls and play/pause
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        centerPanel.setOpaque(false);

        // Previous frame button
        previousFrameButton = createIconButton("⏮", e -> previousFrame(), "Previous Frame", 50, 30);
        previousFrameButton.setEnabled(false);
        centerPanel.add(previousFrameButton);

        // Play/pause button
        playPauseButton = createIconButton("▶", e -> togglePlayPause(), "Play", 60, 30);
        playPauseButton.setEnabled(true);
        centerPanel.add(playPauseButton);

        // Next frame button
        nextFrameButton = createIconButton("⏭", e -> nextFrame(), "Next Frame", 50, 30);
        nextFrameButton.setEnabled(false);
        centerPanel.add(nextFrameButton);

        // Right side panel with speed increase
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightPanel.setOpaque(false);
        GameButton switchModeButton = new GameButton("Reset Mode", e -> reloadCurrentRecording(), appWindow, 140, 30, Component.CENTER_ALIGNMENT, SwingConstants.CENTER);
        rightPanel.add(switchModeButton);

        JButton speedIncreaseButton = createIconButton("⏩", e -> {
            increaseSpeed();
            gameDisplayArea.setFreezeTime((int) (defaultFreezeTime / speedOptions[currentSpeedIndex]));
        }, "Speed Up", 50, 30);
        rightPanel.add(speedIncreaseButton);

        playbackPanel.add(leftPanel, BorderLayout.WEST);
        playbackPanel.add(centerPanel, BorderLayout.CENTER);
        playbackPanel.add(rightPanel, BorderLayout.EAST);

        return playbackPanel;
    }

    /**
     * Creates a modern icon-style button with rounded corners and hover effects.
     *
     * @param icon    the icon text/symbol to display
     * @param tooltip the tooltip text for the button
     * @param width   the button width
     * @param height  the button height
     * @return a styled JButton with icon appearance
     */
    private GameButton createIconButton(String icon, ActionListener action, String tooltip, int width, int height) {
        GameButton button = new GameButton(icon, action, width, height, Component.CENTER_ALIGNMENT, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setStroke(new BasicStroke(2));
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        button.setFont(new Font("Arial Unicode MS", Font.PLAIN, 16));
        button.setToolTipText(tooltip);

        return button;
    }

    /**
     * Increases the playback speed.
     */
    private void increaseSpeed() {
        if (currentSpeedIndex < speedOptions.length - 1) {
            currentSpeedIndex++;
            updateSpeed();
        }
    }

    /**
     * Decreases the playback speed.
     */
    private void decreaseSpeed() {
        if (currentSpeedIndex > 0) {
            currentSpeedIndex--;
            updateSpeed();
        }
    }

    /**
     * Updates the playback speed label to display the current playback speed.
     */
    private void updateSpeed() {
        double newSpeed = speedOptions[currentSpeedIndex];
        speedLabel.setText(String.format("Speed: %.1fx", newSpeed));
        controller.setSpeed(newSpeed);
    }

    /**
     * Steps to the previous action in the recording.
     */
    private void previousFrame() {
        if (currentRecording == null || sortedActions.isEmpty()) return;

        setPlaybackMode(PlaybackMode.STEP_BY_STEP);

        // Find the previous player action with actual movement
        int newIndex = findPreviousPlayerAction(currentActionIndex);
        if (newIndex != currentActionIndex) {
            currentActionIndex = newIndex;
            seekToActionIndex(currentActionIndex);
        }

        gameDisplayArea.stopEnemySound();
        updateFrameButtonStates();

        // Enable step-by-step mode - disable play button
        playPauseButton.setEnabled(false);
        timeSlider.setEnabled(false);
    }

    /**
     * Steps to the next action in the recording.
     */
    private void nextFrame() {
        if (currentRecording == null || sortedActions.isEmpty()) return;

        setPlaybackMode(PlaybackMode.STEP_BY_STEP);

        // Find the next player action with actual movement
        int newIndex = findNextPlayerAction(currentActionIndex);
        if (newIndex != currentActionIndex) {
            currentActionIndex = newIndex;
            seekToActionIndex(currentActionIndex);
        }

        // Stop enemy sounds if we've reached the last frame
        if (currentActionIndex >= sortedActions.size() - 1) {
            gameDisplayArea.stopEnemySound();
        }
        gameDisplayArea.stopEnemySound();
        updateFrameButtonStates();

        // Enable step-by-step mode - disable play button
        playPauseButton.setEnabled(false);
        timeSlider.setEnabled(false);
    }

    /**
     * Seeks to a specific action index with millisecond precision.
     *
     * @param actionIndex The index of the action to seek to (-1 for beginning)
     */
    private void seekToActionIndex(int actionIndex) {
        if (currentRecording == null) return;

        isSeekingFrame = true;

        // Reset to base state
        gameDisplayArea.resetToState(currentRecording.baseState());
        gameDisplayArea.setFreezeTime(0);

        currentRecording.setSeeking(true);

        // Determine target time
        int targetMs = actionIndex >= 0 && actionIndex < sortedActions.size() ?
                sortedActions.get(actionIndex).millisecond() : 0;

        // Process all actions up to target time using recorded snapshots
        for (int ms = 0; ms <= targetMs; ms += 16) { // Process in ~60 FPS increments
            // Execute all actions at this specific millisecond, but only up to target index
            int finalMs = ms;
            sortedActions.stream()
                    .filter(action -> action.millisecond() == finalMs)
                    .limit(actionIndex >= 0 ? actionIndex + 1 : 0)
                    .forEach(action -> {
                        if (action.isPlayerAction() && !action.direction().isEmpty()) {
                            gameDisplayArea.manualMove(action.direction());
                            gameDisplayArea.unFreeze();
                        } else if (action.isEnemySnapshot()) {
                            gameDisplayArea.restoreEnemyPositions(action.enemyPositions());
                        }
                    });
        }
        currentRecording.setSeeking(false);

        // Update time display
        int currentSeconds = targetMs / 1000;
        setCurrentTimeDirectly(targetMs);

        // Update the side panel timer to match the current time
        gameDisplayArea.sidePanel().updateTime(startTime - currentSeconds);
        gameDisplayArea.sidePanel().setLevelLabel(displayLevel);

        isSeekingFrame = false;

        // Handle freeze state properly
        if (isPlaying) {
            gameDisplayArea.setFreezeTime((int) (defaultFreezeTime / speedOptions[currentSpeedIndex]));
        }
    }

    /**
     * Sets the current time directly in milliseconds.
     *
     * @param timeMs the new current time in milliseconds to set.
     */
    private void setCurrentTimeDirectly(int timeMs) {
        this.currentTimeMs = Math.max(0, Math.min(timeMs, maxTimeMs));
        // Update slider without triggering change listener
        timeSlider.removeChangeListener(timeSlider.getChangeListeners()[0]);
        timeSlider.setValue(currentTimeMs);
        // Re-add the change listener
        resetSliderListener();
        updateTimeLabel();
    }

    /**
     * Reloads the current recording to reset playback mode and state.
     */
    private void resetSliderListener() {
        timeSlider.addChangeListener(e -> {
            if (!isSeekingFrame) {
                setPlaybackMode(PlaybackMode.AUTOMATIC);

                // Enable/disable appropriate UI elements
                playPauseButton.setEnabled(true);
                previousFrameButton.setEnabled(false);
                nextFrameButton.setEnabled(false);
                timeSlider.setEnabled(true);

                currentTimeMs = timeSlider.getValue();
                updateTimeLabel();
                controller.seekTo(currentTimeMs);
                syncActionIndexWithTime(currentTimeMs);
            }
        });
    }

    /**
     * Updates the enabled state of frame navigation buttons based on playback state.
     */
    private void updateFrameButtonStates() {
        boolean hasRecording = currentRecording != null && !sortedActions.isEmpty();
        boolean enableFrameButtons = !isPlaying && hasRecording;

        // Check if there are previous/next player actions available
        boolean hasPreviousPlayerAction = enableFrameButtons && findPreviousPlayerAction(currentActionIndex) != currentActionIndex;
        boolean hasNextPlayerAction = enableFrameButtons && findNextPlayerAction(currentActionIndex) != currentActionIndex;

        previousFrameButton.setEnabled(hasPreviousPlayerAction);
        nextFrameButton.setEnabled(hasNextPlayerAction);

        // Disable play button when using step-by-step controls
        playPauseButton.setEnabled(hasRecording && (!enableFrameButtons || (currentActionIndex == -1 && !isPlaying)));
    }

    /**
     * Loads a game recording and sets up playback.
     *
     * @param filename the path to the JSON file containing the game recording
     * @return the loaded Recorder instance representing the game recording being replayed.
     */
    public Recorder loadRecording(String filename) {
        if (filename == null) throw new IllegalArgumentException("Filename cannot be null");

        this.currentRecordingFilename = filename;

        try {
            filename = "src/main/resources/recordings/" + filename;
            // Read the JSON file
            Gson gson = new Gson();
            currentRecording = gson.fromJson(new FileReader(filename), Recorder.class);

            // Set the maximum time based on the actions in the recording
            if (!currentRecording.actions().isEmpty()) {
                maxTimeMs = currentRecording.actions().getLast().millisecond();
                startTime = currentRecording.timeLeft();
                displayLevel = currentRecording.level();
                // Create a sorted copy of actions for step-by-step
                sortedActions = new ArrayList<>(currentRecording.actions());
                sortedActions.sort(Comparator.comparingInt(Action::millisecond));
            } else {
                maxTimeMs = 0; // Default if no actions
                sortedActions.clear();
            }

            // Reset the current action index to the beginning
            currentActionIndex = -1;

            // Reset playback mode to NOT_SELECTED
            setPlaybackMode(PlaybackMode.NOT_SELECTED);

            // Update UI components
            timeSlider.setMaximum(maxTimeMs);
            playPauseButton.setEnabled(true);
            updateTimeLabel();
            updateFrameButtonStates();

            // Force immediate UI update
            SwingUtilities.invokeLater(() -> {
                gameDisplayArea.sidePanel().updateTime(startTime);
                gameDisplayArea.sidePanel().setLevelLabel(displayLevel);
                gameDisplayArea.repaint();
            });

            // Reset to stopped state
            stop();

            return currentRecording;

        } catch (Exception e) {
            throw new RuntimeException("Failed to load recording: " + e.getMessage(), e);
        }
    }

    /**
     * Sets up the game display area for a new game recording.
     *
     * @param level The level of the game recording.
     * @param time  The time limit for the game recording in seconds.
     */
    public void setUp(int level, int time) {
        gameDisplayArea.setUp(level, time);
    }

    /**
     * Gets the start time of the game replay in seconds.
     *
     * @return the current time of the game replay
     */
    public int startTime() {
        return startTime;
    }


    /**
     * Checks if the game replay is currently playing.
     *
     * @return true if the game replay is currently playing, false otherwise.
     */
    public boolean isPlaying() {
        return isPlaying;
    }

    /**
     * Gets the current Recorder instance representing the game recording being replayed.
     *
     * @return the current Recorder instance representing the game recording being replayed.
     */
    public Recorder currentRecording() {
        return currentRecording;
    }

    /**
     * Gets the ReplayGamePanel instance representing the game display area.
     *
     * @return the ReplayGamePanel instance representing the game display area.
     */
    public ReplayGamePanel gameDisplayArea() {
        return gameDisplayArea;
    }

    /**
     * Freezes the game display area and stops any enemy sound effects.
     */
    public void freezeSound() {
        gameDisplayArea.stopEnemySound();
    }

    /**
     * Sets the current time of the game replay in milliseconds.
     *
     * @param timeMs the new current time of the game replay
     */
    public void setCurrentTime(int timeMs) {
        this.currentTimeMs = Math.max(0, Math.min(timeMs, maxTimeMs));
        timeSlider.setValue(currentTimeMs);
        updateTimeLabel();
    }

    /**
     * Checks if the game replay is currently seeking to a specific time or action.
     *
     * @return whether the game replay is currently seeking to a specific time or action.
     */
    public boolean isSeeking() {
        if (currentRecording == null) return false;
        return currentRecording.isSeeking();
    }

    /**
     * Updates the time label to display current time in seconds.
     */
    private void updateTimeLabel() {
        timeLabel.setText("Time: " + formatTime(currentTimeMs / 1000) + " / " + formatTime(maxTimeMs / 1000));
    }

    /**
     * Formats a time in seconds into a string representation of hours, minutes, and seconds.
     *
     * @param totalSeconds the total number of seconds to format
     * @return String representation of the time in the format HH:MM:SS
     */
    private String formatTime(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    /**
     * Toggles the playback state between play and pause.
     */
    public void togglePlayPause() {
        if (isPlaying) {
            pause();
        } else {
            play();
        }
    }

    /**
     * Starts the playback of the game replay.
     */
    private void play() {
        setPlaybackMode(PlaybackMode.AUTOMATIC);
        isPlaying = true;
        timeSlider.setEnabled(false);
        playPauseButton.setText("⏸");
        playPauseButton.setToolTipText("Pause");
        gameDisplayArea.resumeFreezeTimer();
        // Disable frame navigation buttons during playback
        previousFrameButton.setEnabled(false);
        nextFrameButton.setEnabled(false);

        controller.seekTo(currentTimeMs);
        controller.play();
    }

    /**
     * Pauses the playback of the game replay.
     */
    private void pause() {
        isPlaying = false;
        timeSlider.setEnabled(true);
        playPauseButton.setText("▶");
        playPauseButton.setToolTipText("Play");
        gameDisplayArea.stopEnemySound();
        gameDisplayArea.pauseFreezeTimer();
        controller.pause();
    }

    /**
     * Stops playback and resets to beginning.
     */
    public void stop() {
        isPlaying = false;
        currentTimeMs = 0;
        currentSpeedIndex = 1;
        timeSlider.setValue(0);
        timeSlider.setEnabled(true);
        playPauseButton.setText("▶");
        playPauseButton.setToolTipText("Play");
        gameDisplayArea.setFreezeTime(defaultFreezeTime);
        gameDisplayArea.stopEnemySound();
        currentActionIndex = -1;
        setPlaybackMode(PlaybackMode.NOT_SELECTED);
        updateTimeLabel();
        updateFrameButtonStates();
        controller.stop();
    }

    /**
     * Synchronizes the current action index with the given millisecond position.
     *
     * @param targetMs the millisecond position to sync the current action index to.
     */
    public void syncActionIndexWithTime(int targetMs) {
        if (sortedActions.isEmpty()) {
            currentActionIndex = -1;
            return;
        }

        // Find the last action that occurs at or before the target millisecond
        currentActionIndex = -1;
        for (int i = 0; i < sortedActions.size(); i++) {
            if (sortedActions.get(i).millisecond() <= targetMs) {
                currentActionIndex = i;
            } else {
                break;
            }
        }
    }

    /**
     * Reloads the current recording to reset the playback state and allow switching between modes.
     */
    private void reloadCurrentRecording() {
        if (currentRecordingFilename != null) {
            // Stop current playback
            stop();

            // Reload the recording
            loadRecording(currentRecordingFilename);

            // Reset to initial state
            gameDisplayArea.resetToState(currentRecording.baseState());
            gameDisplayArea.sidePanel().updateTime(startTime);
            gameDisplayArea.sidePanel().setLevelLabel(displayLevel);
            gameDisplayArea.stopEnemySound();
            gameDisplayArea.repaint();
        }
    }

    /**
     * Sets the current playback mode and updates the mode label.
     *
     * @param mode the new playback mode to set
     */
    private void setPlaybackMode(PlaybackMode mode) {
        this.currentMode = mode;
        if (modeLabel != null) {
            modeLabel.setText("Mode: " + mode.toString());
        }
    }

    /**
     * Finds the index of the previous player action with actual movement.
     *
     * @param fromIndex the current action index to search backwards from
     * @return the index of the previous player action, or the current index if none found
     */
    private int findPreviousPlayerAction(int fromIndex) {
        for (int i = fromIndex - 1; i >= 0; i--) {
            Action action = sortedActions.get(i);
            if (action.isPlayerAction() && !action.direction().isEmpty()) {
                return i;
            }
        }
        // If no previous player action found, return -1 to go to beginning
        return fromIndex > 0 ? -1 : fromIndex;
    }

    /**
     * Finds the index of the next player action with actual movement.
     *
     * @param fromIndex the current action index to search forwards from
     * @return the index of the next player action, or the current index if none found
     */
    private int findNextPlayerAction(int fromIndex) {
        for (int i = fromIndex + 1; i < sortedActions.size(); i++) {
            Action action = sortedActions.get(i);
            if (action.isPlayerAction() && !action.direction().isEmpty()) {
                return i;
            }
        }
        return fromIndex; // No next player action found
    }
}
