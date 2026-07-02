package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a Wall Tile on the game board.
 *
 * @author Richie Moon 300663174
 */
public class WallTile extends Tile {

    /**
     * Instance of WallTile. Uses the Singleton pattern
     */
    private static final Tile INSTANCE = new WallTile();

    /**
     * Constructor for WallTile.
     */
    private WallTile() {
        super.interactable(VoidInteractable.instance());
    }

    /**
     * Returns the instance of WallTile.
     *
     * @return An instance of WallTile.
     */
    protected static Tile instance() {
        return INSTANCE;
    }

    @Override
    public void interactable(Interactable interactable) {
        if (!interactable.isVoid()) {
            throw new IllegalStateException("Wall Tiles can only have Void interactables.");
        }
    }

    @Override
    protected boolean isTileWalkable() {
        return false;
    }

    @Override
    public String toString() {
        return "w";
    }
}
