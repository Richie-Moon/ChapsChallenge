package nz.ac.wgtn.swen225.lc.recorder;

import java.util.List;

/**
 * Represents a single action or state snapshot taken during gameplay that can be recorded and replayed.
 * Can represent player actions or enemy position snapshots.
 *
 * @param direction      The direction the player moved.
 * @param millisecond    The time in milliseconds when the action occurred.
 * @param type           The type of action ("player" or "enemy_snapshot").
 * @param enemyPositions The list of enemy positions at the time of the snapshot
 * @author Jacob Purdue 300664166
 */
public record Action(String direction, int millisecond, String type, List<EnemyPosition> enemyPositions) {

    /**
     * Constructor for player actions.
     *
     * @param direction   The direction the player moved.
     * @param millisecond The time in milliseconds when the action occurred.
     */
    public Action(String direction, int millisecond) {
        this(direction, millisecond, "player", null);
    }

    /**
     * Constructor for enemy position snapshots.
     *
     * @param millisecond The time in milliseconds when the action occurred.
     * @param positions   The list of enemy positions at that time.
     * @return An Action representing an enemy position snapshot.
     */
    public static Action enemySnapshot(int millisecond, List<EnemyPosition> positions) {
        return new Action("", millisecond, "enemy_snapshot", positions);
    }

    /**
     * Check if this action is for a player.
     *
     * @return True if this action is for a player, false otherwise.
     */
    public boolean isPlayerAction() {
        return "player".equals(type);
    }

    /**
     * Check if this action is an enemy position snapshot.
     *
     * @return True if this action is an enemy position snapshot, false otherwise.
     */
    public boolean isEnemySnapshot() {
        return "enemy_snapshot".equals(type);
    }

    /**
     * Record representing an enemy's position and direction at a specific time.
     *
     * @param x         The x-coordinate of the enemy.
     * @param y         The y-coordinate of the enemy.
     * @param direction the direction the enemy is facing.
     */
    public record EnemyPosition(int x, int y, String direction) {
    }
}
