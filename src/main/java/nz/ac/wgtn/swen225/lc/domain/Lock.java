package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a Lock Tile on the game board. Is unlocked when all treasures in a level are collected.
 *
 * @author Richie Moon 300663174
 */

public class Lock extends Interactable {

    /**
     * Instance of Lock. Uses the Singleton pattern
     */
    private static final Lock INSTANCE = new Lock();

    /**
     * Whether the lock is currently locked or not.
     */
    private boolean locked;

    /**
     * Constructor for LockTile.
     */
    private Lock() {
        this.locked = true;
        this.filenameKey = filenameKey();
    }

    /**
     * Gets the instance of the lock
     *
     * @return An instance of Lock.
     */
    public static Lock instance() {
        return INSTANCE;
    }

    /**
     * Set the lock to locked or unlocked.
     *
     * @param locked Whether the lock should be locked or unlocked.
     */
    public static void setLock(boolean locked) {
        INSTANCE.locked = locked;
    }

    @Override
    public void interact(Maze.Point location) {
        if (isWalkable()) {
            Maze.clearInteractable(location);
        }
    }

    @Override
    public boolean isWalkable() {
        return !locked;
    }

    @Override
    public String filenameKey() {
        return locked ? "l" : "ul";
    }

    @Override
    public String toString() {
        return "l";
    }
}
