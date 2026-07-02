package nz.ac.wgtn.swen225.lc.recorder;

import javax.swing.Timer;

/**
 * Provides control functionality for replaying a game recording.
 * It works in conjunction with the GameReplayer to manage playback operations
 * such as playing, pausing, and adjusting the replay speed.
 *
 * @author Jacob Purdue 300664166
 */
public class ReplayController {
    private GameReplayerGUI replayer;
    private Timer playbackTimer;
    private double replaySpeed = 1.0;
    private int currentMs = 0;

    private static final int BASE_DELAY = 1000 / 60; // 60 FPS = ~16.67ms

    /**
     * Creates a new ReplayController instance.
     *
     * @param replayer The GameReplayer instance to control.
     */
    public ReplayController(GameReplayerGUI replayer) {
        this.replayer = replayer;
        initializeTimer();
    }

    /**
     * Initializes the playback timer with the appropriate delay and action listener.
     */
    private void initializeTimer() {
        playbackTimer = new Timer(BASE_DELAY, e -> {
            if (replayer.isPlaying()) {
                int increment = (int) (BASE_DELAY * replaySpeed);
                currentMs += increment;

                int maxTimeMs = replayer.currentRecording() != null ?
                        replayer.currentRecording().actions().isEmpty() ? 0 :
                                replayer.currentRecording().actions().getLast().millisecond() : 0;

                if (currentMs > maxTimeMs) {
                    replayer.setCurrentTime(maxTimeMs);
                    replayer.gameDisplayArea().sidePanel().updateTime(replayer.startTime() - (maxTimeMs / 1000));
                    replayer.togglePlayPause();
                    replayer.gameDisplayArea().stopEnemySound();
                    replayer.freezeSound();
                    return;
                }

                // Execute any actions at this millisecond (both player actions and enemy snapshots)
                if (replayer.currentRecording() != null) {
                    replayer.currentRecording().executeActionsAtMillisecond(currentMs, replayer.gameDisplayArea());
                }

                replayer.setCurrentTime(currentMs);
                replayer.gameDisplayArea().sidePanel().updateTime(replayer.startTime() - (currentMs / 1000));
                replayer.gameDisplayArea().repaint();
            }
        });
    }

    /**
     * Starts playback from the current millisecond position.
     */
    public void play() {
        if (!playbackTimer.isRunning()) {
            replayer.setCurrentTime(currentMs);
            playbackTimer.start();
        }
    }

    /**
     * Pauses the playback timer.
     */
    public void pause() {
        if (playbackTimer.isRunning()) {
            playbackTimer.stop();
        }
    }

    /**
     * Stops playback and resets to zero milliseconds.
     */
    public void stop() {
        pause();
        currentMs = 0;
        replayer.setCurrentTime(0);
    }

    /**
     * Seeks to the given millisecond position.
     *
     * @param timeMs The millisecond position to seek to.
     */
    public void seekTo(int timeMs) {
        currentMs = timeMs;
        replayer.setCurrentTime(timeMs);

        // Sync the action index with the new time position
        replayer.syncActionIndexWithTime(currentMs);

        // Rebuild game state up to this point
        if (replayer.currentRecording() != null) {
            replayer.currentRecording().seekToTime(timeMs, replayer.gameDisplayArea());
        }
    }

    /**
     * Sets the replay speed.
     *
     * @param speed The new replay speed.
     */
    public void setSpeed(double speed) {
        this.replaySpeed = speed;
    }
}
