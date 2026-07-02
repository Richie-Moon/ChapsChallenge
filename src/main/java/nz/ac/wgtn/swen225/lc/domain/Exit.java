package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents an Exit on the game board. The player wins the level by moving onto this tile.
 *
 * @author Richie Moon 300663174
 */

public class Exit extends Interactable {
    /**
     * Constructor for Exit.
     */
    private Exit() {
        this.filenameKey = toString();
    }

    /**
     * Instance of Exit. Uses the Singleton pattern
     */
    private static final Interactable INSTANCE = new Exit();

    /**
     * Returns the instance of Exit.
     *
     * @return An instance of Exit.
     */
    public static Interactable instance() {
        return INSTANCE;
    }

    @Override
    public void interact(Maze.Point location) {
        Maze.gameCompleted = true;
        Maze.visitor().onLevelComplete();
    }

    @Override
    public String toString() {
        return "ex";
    }
}
