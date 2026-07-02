package nz.ac.wgtn.swen225.lc.recorder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import nz.ac.wgtn.swen225.lc.app.ReplayGamePanel;
import nz.ac.wgtn.swen225.lc.persistency.SaveInfo;

import javax.swing.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a game recording that contains a series of game states
 * captured during gameplay. Each recording is associated with a specific
 * game, a timestamp denoting the recording date, and a sequence of game
 * states.
 *
 * @author Jacob Purdue 300664166
 */
public class Recorder {
    private static int millisecond = 0;
    private static Timer timer;
    private static Recorder currentRecorder;
    private static int lastEnemySnapshotTime = 0;
    private static final int ENEMY_SNAPSHOT_INTERVAL = 100;
    private SaveInfo baseState;
    private List<Action> actions = new ArrayList<>();
    private int level;
    private int timeLeft;
    private boolean seeking = false;

    /**
     * Constructor to create a new Recorder instance.
     *
     * @param baseState The initial state of the game when recording started.
     * @param level     The level of the game being recorded.
     * @param timeLeft  The time left in the game when recording started.
     */
    public Recorder(SaveInfo baseState, int level, int timeLeft) {
        this.baseState = baseState;
        this.level = level;
        this.timeLeft = timeLeft;
    }

    /**
     * Get the initial state of the game when recording started.
     *
     * @return The initial state of the game when recording started.
     */
    public SaveInfo baseState() {
        return baseState;
    }

    /**
     * Get the list of actions recorded during the game.
     *
     * @return The list of actions recorded during the game.
     */
    public List<Action> actions() {
        return actions;
    }

    /**
     * Get the current tick of the game.
     *
     * @return The current tick of the game.
     */
    public int level() {
        return level;
    }

    /**
     * Get the current time left in the game.
     *
     * @return The current time left in the game.
     */
    public int timeLeft() {
        return timeLeft;
    }

    /**
     * Add an action to the recording.
     *
     * @param direction The direction the actor moved.
     */
    public static void addAction(String direction) {
        if (currentRecorder != null) {
            currentRecorder.actions().add(new Action(direction, millisecond));
            checkAndCaptureEnemySnapshot();
        }
    }

    /**
     * Check if an enemy position snapshot should be captured and do so if needed.
     */
    private static void checkAndCaptureEnemySnapshot() {
        if (currentRecorder != null && millisecond - lastEnemySnapshotTime >= ENEMY_SNAPSHOT_INTERVAL) {
            captureEnemySnapshot();
            lastEnemySnapshotTime = millisecond;
        }
    }

    /**
     * Capture current enemy positions and add them as a snapshot action.
     */
    private static void captureEnemySnapshot() {
        if (currentRecorder == null) return;

        currentRecorder.actions().add(Action.enemySnapshot(millisecond, ReplayGamePanel.getEnemyPositions()));
    }

    /**
     * Execute all recorded actions at the specified millisecond.
     *
     * @param currentMs The millisecond to execute actions at.
     * @param rgp       The ReplayGamePanel to move actors on.
     */
    public void executeActionsAtMillisecond(int currentMs, ReplayGamePanel rgp) {
        actions.stream()
                .filter(action -> action.millisecond() == currentMs)
                .forEach(action -> {
                    if (action.isPlayerAction() && !action.direction().isEmpty()) {
                        rgp.manualMoveWithSound(action.direction());
                        seeking = true;
                        rgp.unFreeze();
                        seeking = false;
                    } else if (action.isEnemySnapshot()) {
                        rgp.restoreEnemyPositions(action.enemyPositions());
                    }
                });
    }

    /**
     * Seek to a specific millisecond in the recording.
     *
     * @param targetMs The millisecond to seek to.
     * @param rgp      The ReplayGamePanel to move actors on.
     */
    public void seekToTime(int targetMs, ReplayGamePanel rgp) {
        rgp.resetToState(baseState);
        seeking = true;

        // Process all events up to target time in chronological order
        for (int ms = 0; ms <= targetMs; ms += 16) { // Process in ~60 FPS increments
            // Execute all actions at this millisecond
            int finalMs = ms;
            actions.stream()
                    .filter(action -> action.millisecond() == finalMs)
                    .forEach(action -> {
                        if (action.isPlayerAction() && !action.direction().isEmpty()) {
                            rgp.manualMove(action.direction());
                            rgp.unFreeze();
                        } else if (action.isEnemySnapshot()) {
                            rgp.restoreEnemyPositions(action.enemyPositions());
                        }
                    });
        }
        rgp.repaint();
        seeking = false;
    }

    /**
     * Check if the recorder is currently seeking.
     *
     * @return Whether the recorder is currently seeking.
     */
    public boolean isSeeking() {
        return seeking;
    }

    /**
     * Set the seeking state of the recorder.
     *
     * @param seeking The new seeking state.
     */
    public void setSeeking(boolean seeking) {
        this.seeking = seeking;
    }


    /**
     * Start the internal timer to track milliseconds.
     */
    private static void startTimer() {
        millisecond = 0;
        lastEnemySnapshotTime = 0;
        timer = new Timer(1000 / 60, e -> {
            millisecond += 1000 / 60;
            checkAndCaptureEnemySnapshot();
        });
        timer.start();
    }

    /**
     * Pause the internal timer.
     */
    public static void pauseTimer() {
        if (timer != null) {
            timer.stop();
        }
    }

    /**
     * Resume the internal timer.
     */
    public static void resumeTimer() {
        if (timer != null) {
            timer.start();
        }
    }

    /**
     * Start recording a new game.
     *
     * @param saveInfo The initial state of the game.
     * @param level    The level of the game.
     * @param timeLeft The time left in the game.
     * @return The Recorder instance for the current recording session.
     */
    public static Recorder of(SaveInfo saveInfo, int level, int timeLeft) {
        startTimer();
        currentRecorder = new Recorder(saveInfo, level, timeLeft);
        return currentRecorder;
    }

    /**
     * Stop recording and save to JSON.
     */
    public static void stopRecording() {
        if (timer == null) {
            return;
        }
        addAction("");
        timer.stop();

        if (currentRecorder != null) {
            // Create a new recordings directory if it doesn't exist
            File recordingsDir = new File("src/main/resources/recordings");
            if (!recordingsDir.exists()) {
                recordingsDir.mkdirs();
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String filename = "Recording" + " - " + (millisecond / 1000) + "s_" + timestamp + ".json";
            File file = new File(recordingsDir, filename);

            // Convert to JSON and save
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            try (FileWriter writer = new FileWriter(file)) {
                gson.toJson(currentRecorder, writer);
            } catch (IOException e) {
                System.err.println("Failed to save recording: " + e.getMessage());
            }

            currentRecorder = null;
        }
    }
}