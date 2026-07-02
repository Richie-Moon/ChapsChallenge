package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.domain.Visitor;
import nz.ac.wgtn.swen225.lc.recorder.GameReplayerGUI;
import nz.ac.wgtn.swen225.lc.recorder.Recorder;
import nz.ac.wgtn.swen225.lc.renderer.SoundManager;

/**
 * Visitor implementation for handling game events and updating the UI accordingly.
 *
 * @param window The application window containing the game panel and other UI elements.
 * @author Damon Sue, 300666842
 */
public record GameVisitor(AppWindow window) implements Visitor {

    /**
     * Get the game panel from the window.
     *
     * @return The game panel.
     */
    private GamePanel gamePanel() {
        return (GamePanel) Screen.GAME_PANEL.getPanel(window);
    }

    /**
     * Get the game replayer panel from the window.
     *
     * @return The game replayer panel.
     */
    private GameReplayerGUI replayer() {
        return (GameReplayerGUI) Screen.GAME_REPLAYER.getPanel(window);
    }

    @Override
    public void onPlayerDeath() {
        SoundManager.stop("enemy_sound");
        Recorder.stopRecording();

        gamePanel().stopLevel();
        gamePanel().getInputMap().clear();
        gamePanel().getActionMap().clear();

        if (window.currentScreen() == Screen.GAME_REPLAYER) return;
        SoundManager.play("game_over");
        window.showLevelLostOverlay();
    }

    @Override
    public void onLevelComplete() {
        SoundManager.stop("enemy_sound");
        Recorder.stopRecording();

        gamePanel().stopLevel();
        gamePanel().getInputMap().clear();
        gamePanel().getActionMap().clear();

        if (window.currentScreen() == Screen.GAME_REPLAYER) return;
        SoundManager.play("level_complete");
        window.showLevelWonOverlay();
    }

    @Override
    public void onPlayerStep() {
        if (Maze.player().isFrozen()) {
            SoundManager.queueSound("ice_cracking");
        } else {
            SoundManager.queueSound("player_step");
        }
    }

    @Override
    public void onPlayerFreeze() {
        SoundManager.queueSound("freezing");
    }

    @Override
    public void onPlayerUnfreeze() {
        if (replayer().isSeeking()) return;
        SoundManager.play("ice_cracking");
    }

    @Override
    public void onKeyCollected() {
        SoundManager.queueSound("key_pickup");
        gamePanel().sidePanel().update();
    }

    @Override
    public void onDoorOpen() {
        SoundManager.queueSound("unlock_door");
        gamePanel().sidePanel().update();
    }

    @Override
    public void onPlayerGetsInfo() {
        SoundManager.queueSound("info_sound");
    }

    @Override
    public void onTreasureCollected() {
        SoundManager.queueSound("treasure_pickup");
        if (Maze.treasuresRemaining() == 0) {
            SoundManager.queueSound("unlock_lock");
        }
        gamePanel().sidePanel().update();
    }

    @Override
    public void playerInRangeOfEnemy() {
        if (Maze.isGameOver() || window.currentScreen() == Screen.GAME_REPLAYER) return;
        SoundManager.loop("enemy_sound");
    }

    @Override
    public void playerOutOfRangeOfEnemy() {
        SoundManager.stop("enemy_sound");
    }

    @Override
    public void onTimer() {
        Maze.moveEnemies();
    }
}
