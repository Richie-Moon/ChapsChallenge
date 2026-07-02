package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a Void Item on a tile. Void items are items that cannot be interacted with by the player (essentially no item).
 */

public class VoidInteractable extends Interactable {

    /**
     * Private constructor for VoidInteractable.
     */
    private VoidInteractable() {
        this.filenameKey = toString();
    }

    /**
     * Instance of VoidInteractable. Uses the Singleton pattern
     */
    private static final VoidInteractable INSTANCE = new VoidInteractable();

    /**
     * Returns the instance of VoidInteractable.
     *
     * @return An instance of VoidInteractable.
     */
    public static VoidInteractable instance() {
        return INSTANCE;
    }


    @Override
    public void interact(Maze.Point location) {
        // Do nothing
    }

    @Override
    public boolean isVoid() {
        return true;
    }

    @Override
    public String toString() {
        return "v";
    }
}
