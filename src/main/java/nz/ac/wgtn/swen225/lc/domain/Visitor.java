package nz.ac.wgtn.swen225.lc.domain;

/**
 * Visitor interface for the Visitor Pattern.
 * The App module provides concrete implementations of this interface.
 *
 * @author Richie Moon 300663174
 */
public interface Visitor {

    /**
     * Triggers on start of game
     */
    default void onGameStart() {
    }

    /**
     * Triggers when player dies to hole/enemy
     */
    default void onPlayerDeath() {
    }

    /**
     * Triggers when the player completes the level.
     */
    default void onLevelComplete() {
    }

    /**
     * Triggers when the player takes a step.
     */
    default void onPlayerStep() {
    }

    /**
     * Triggers when the player freezes
     */
    default void onPlayerFreeze() {
    }

    /**
     * Triggers when the player unfreezes
     */
    default void onPlayerUnfreeze() {
    }

    /**
     * Triggers when the player collects a key.
     */
    default void onKeyCollected() {
    }

    /**
     * Triggers when the player opens a door
     */
    default void onDoorOpen() {
    }

    /**
     * Triggers when the player steps on an Info tile
     */
    default void onPlayerGetsInfo() {
    }

    /**
     * Triggers when the player collects a treasure
     */
    default void onTreasureCollected() {
    }

    /**
     * Triggers when the player steps into range of the enemy
     */
    default void playerInRangeOfEnemy() {
    }

    /**
     * Triggers when the player steps out of range of the enemy
     */
    default void playerOutOfRangeOfEnemy() {
    }

    /**
     * Triggers on a timer.
     */
    default void onTimer() {
    }
}
