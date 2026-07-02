package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a HoleTile on the game board.
 *
 * @author Richie Moon 300663174
 */
public class HoleTile extends Tile {

    /**
     * Instance of HoleTile. Uses the Singleton pattern
     */
    private static final Tile INSTANCE = new HoleTile();

    /**
     * Private constructor for HoleTile
     */
    private HoleTile() {
        super.interactable(VoidInteractable.instance());
    }

    /**
     * Returns the instance of void tile
     *
     * @return The instance of VoidTile.
     */
    protected static Tile instance() {
        return INSTANCE;
    }

    @Override
    public void interactable(Interactable interactable) {
        if (!interactable.isVoid()) {
            throw new IllegalStateException("Hole tiles can only have Void interactables.");
        }
    }

    @Override
    protected boolean isTileWalkable() {
        return true;
    }

    @Override
    public void interact(Maze.Point location) {
        Maze.player().kill();
    }

    @Override
    public String toString() {
        return "h";
    }
}
