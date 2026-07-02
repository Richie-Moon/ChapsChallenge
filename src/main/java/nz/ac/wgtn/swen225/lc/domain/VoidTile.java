package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a Void Tile on the game board. Void tiles are tiles that cannot be reached by the player.
 *
 * @author Richie Moon 300663174
 */
public class VoidTile extends Tile {

    /**
     * Private constructor for VoidTile.
     */
    private VoidTile() {
        super.interactable(VoidInteractable.instance());
    }

    /**
     * Instance of VoidTile. Uses the Singleton pattern
     */
    private static final Tile INSTANCE = new VoidTile();

    /**
     * Returns the instance of void tile
     *
     * @return The instance of VoidTile.
     */
    protected static Tile instance() {
        return INSTANCE;
    }

    @Override
    protected boolean isTileWalkable() {
        throw new IllegalStateException("VoidTile should not be reachable. ");
    }

    @Override
    public void interactable(Interactable item) {
        if (!item.isVoid()) {
            throw new IllegalStateException("Void Tiles can only have Void interactables.");
        }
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
