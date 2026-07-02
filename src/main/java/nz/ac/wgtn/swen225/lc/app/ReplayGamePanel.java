package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.domain.Enemy;
import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.domain.Player;
import nz.ac.wgtn.swen225.lc.persistency.GameLoader;
import nz.ac.wgtn.swen225.lc.persistency.SaveInfo;
import nz.ac.wgtn.swen225.lc.recorder.Action;
import nz.ac.wgtn.swen225.lc.renderer.SoundManager;

import java.util.List;

/**
 * Game menu where the replay is viewed, including the side panel for inventory and status.
 *
 * @author Damon Sue, 300666842
 */
public class ReplayGamePanel extends GamePanel {
    /**
     * Create the panel for the game to be played in.
     *
     * @param window the application window
     */
    public ReplayGamePanel(AppWindow window) {
        super(window);
    }

    /**
     * Get the current positions of all enemies in the maze.
     *
     * @return A list of enemy positions.
     */
    public static List<Action.EnemyPosition> getEnemyPositions() {
        return Maze.enemies().stream()
                .map((Enemy e) -> new Action.EnemyPosition(e.location().x(), e.location().y(), e.direction().toString().toLowerCase()))
                .toList();
    }


    /**
     * Restore enemy positions from a list of saved enemy positions.
     *
     * @param enemyPositions The list of saved enemy positions.
     */
    public void restoreEnemyPositions(List<Action.EnemyPosition> enemyPositions) {
        if (enemyPositions == null) return;

        List<Enemy> enemies = Maze.enemies();

        for (int i = 0; i < Math.min(enemies.size(), enemyPositions.size()); i++) {
            Enemy enemy = enemies.get(i);
            Action.EnemyPosition pos = enemyPositions.get(i);

            Maze.clearInteractable(enemy.location());

            Maze.Point newLocation = new Maze.Point(pos.x(), pos.y());
            enemy.move(newLocation);
            enemy.direction(Direction.fromString(pos.direction()));

            Maze.setInteractable(newLocation, enemy);
        }
        repaint();
    }

    /**
     * Reset the game to a specific saved state.
     *
     * @param state The saved state to reset to.
     */
    public void resetToState(SaveInfo state) {
        Maze.clearBoard();
        GameLoader.createObjects(state);
    }

    /**
     * Stop the enemy sound effect.
     */
    public void stopEnemySound() {
        SoundManager.stop("enemy_sound");
    }

    /**
     * Move all enemies in the maze and repaint the panel.
     */
    public void moveEnemies() {
        Maze.moveEnemies();
        repaint();
    }

    /**
     * Set the player's freeze time to the specified value.
     *
     * @param time The freeze time to set.
     */
    public void setFreezeTime(int time) {
        Player.instance().setFreezeTime(time);
    }

    /**
     * Pause the player's freeze timer.
     */
    public void pauseFreezeTimer() {
        if (!Player.instance().isFrozen()) return;
        Player.instance().pauseTimer();
    }

    /**
     * Resume the player's freeze timer.
     */
    public void resumeFreezeTimer() {
        if (!Player.instance().isFrozen()) return;
        Player.instance().resumeTimer();
    }

    /**
     * Unfreeze the player.
     */
    public void unFreeze() {
        Player.instance().unFreeze();
    }

    /**
     * Manually move the player in the specified direction.
     *
     * @param movementDirection The direction to move the player ("up", "down", "left", "right").
     */
    public void manualMove(String movementDirection) {
        Maze.move(Direction.fromString(movementDirection.toLowerCase()));
        super.sidePanel().update();
        repaint();
    }

    /**
     * Manually move the player in the specified direction and play the queued sound.
     *
     * @param movementDirection The direction to move the player ("up", "down", "left", "right").
     */
    public void manualMoveWithSound(String movementDirection) {
        SoundManager.queuedSound = null;
        SoundManager.queuedPriority = 0;
        manualMove(movementDirection);
        SoundManager.playQueuedSound();
    }

    @Override
    public void startCountdown(int seconds) {
        // Do nothing, no countdown in replay
    }

    @Override
    public void refreshKeyBinds() {
        // Do nothing, no key binds in replay
    }
}
