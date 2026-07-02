package nz.ac.wgtn.swen225.lc.domain;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the player character on the game board.
 *
 * @author Richie Moon 300663174
 */
public class Player extends Actor {

    /**
     * Instance of Player. Uses the Singleton pattern
     */
    private static final Player INSTANCE = new Player();

    /**
     * Player inventory. Player can hold treasures and coloured keys.
     */
    private final List<Color> keys = new ArrayList<>();

    /**
     * Timer for freezing the player.
     */
    private Timer timer;

    /**
     * Player's alive status.
     */
    private boolean alive = true;

    /**
     * Whether the player is on ice.
     */
    private boolean onIce = false;

    /**
     * Whether the player is frozen.
     */
    private boolean isFrozen = false;

    /**
     * The time in milliseconds for the player to be frozen.
     */
    private int freezeTime = 3000;

    /**
     * Constructor for Player.
     */
    private Player() {
        this.filenameKey = filenameKey();
    }

    /**
     * Returns the player instance
     *
     * @return The instance of Player.
     */
    public static Player instance() {
        return INSTANCE;
    }

    /**
     * Returns whether the player is frozen
     *
     * @return Whether the player is frozen.
     */
    public boolean isFrozen() {
        return isFrozen;
    }

    /**
     * Sets the freeze time.
     *
     * @param newTime The new freeze time in milliseconds.
     */
    public void setFreezeTime(int newTime) {
        freezeTime = newTime;
    }

    /**
     * Freezes the player for a period of time.
     */
    public void freeze() {
        this.isFrozen = true;
        Maze.visitor().onPlayerFreeze();
        timer = new Timer(freezeTime, e -> unFreeze());
        timer.start();
    }

    /**
     * Unfreezes the player
     */
    public void unFreeze() {
        this.isFrozen = false;
        Maze.visitor().onPlayerUnfreeze();
        if (timer != null) {
            timer.stop();
        }
    }

    /**
     * Pauses the timer for freezing the player.
     */
    public void pauseTimer() {
        if (timer == null) {
            throw new IllegalStateException("Cannot pause timer, player is not frozen.");
        }

        timer.stop();
    }

    /**
     * Resumes the timer for freezing the player.
     */
    public void resumeTimer() {
        if (timer == null) {
            throw new IllegalStateException("Cannot resume timer, player is not frozen.");
        }

        timer.start();
    }

    @Override
    String filenameKey() {
        String key = "";
        if (isFrozen) {
            key += "f";
        } else if (onIce) {
            key += "i";
        }
        key += "a";
        key += direction.toChar();
        return key;
    }

    @Override
    public void interact(Maze.Point unused) {
        // Enemy walked into player, game over
        kill();
    }

    /**
     * Returns the keys in the players inventory
     *
     * @return the colours of the keys held by the player.
     */
    public List<Color> keys() {
        return Collections.unmodifiableList(keys);
    }

    /**
     * Adds a key to the player's inventory.
     *
     * @param color The colour of the key to add.
     */
    public void collectKey(Color color) {
        keys.add(color);
    }

    /**
     * Removes a key from the player's inventory.
     *
     * @param color The colour of the key to remove.
     * @throws IllegalArgumentException If the player does not have a key of the given colour.
     */
    public void useKey(Color color) {
        if (!hasKey(color)) {
            throw new IllegalArgumentException("Player does not have a " + color + " key.");
        }
        keys.remove(color);
    }

    /**
     * Checks if the player has a key of the given colour.
     *
     * @param color The colour of the key to check for.
     * @return True if the player has a key of the given colour, false otherwise.
     */
    public boolean hasKey(Color color) {
        return keys.contains(color);
    }

    /**
     * Clears all keys from the player's inventory.
     */
    protected void clearKeys() {
        keys.clear();
    }

    /**
     * Returns whether the player is alive.
     *
     * @return True if the player is alive, false if they have been killed by an enemy.
     */
    public boolean alive() {
        return alive;
    }

    /**
     * Sets the player as alive.
     */
    public void setAlive() {
        this.alive = true;
    }

    /**
     * Kills the player
     */
    public void kill() {
        this.alive = false;
        Maze.visitor().onPlayerDeath();
    }

    /**
     * Set whether the player is on ice.
     *
     * @param onIce Sets whether the player is on ice. Should be set when the player steps onto an ice tile.
     *              Is different from isFrozen.
     */
    void onIce(boolean onIce) {
        this.onIce = onIce;
    }

    /**
     * Whether the player is on ice.
     *
     * @return Whether the player is on ice.
     */
    public boolean onIce() {
        return onIce;
    }

    /**
     * Reset the player
     */
    public void reset() {
        clearKeys();
        isFrozen = false;
        onIce(false);
        if (timer != null) {
            timer.stop();
        }
        setAlive();
        direction(Direction.DOWN);
    }

    @Override
    public void move(Maze.Point newLocation) {
        if (!Maze.getTile(newLocation).isWalkable()) {
            throw new IllegalStateException("Actor cannot move to a non-empty tile.");
        }
        onIce(Maze.getTile(newLocation).isIce());
        location(newLocation);
        if (alive) {
            Maze.visitor().onPlayerStep();
            Maze.setInteractable(location(), this);
        }
    }

    @Override
    public boolean isPlayer() {
        return true;
    }

    @Override
    public String toString() {
        return "p";
    }
}
