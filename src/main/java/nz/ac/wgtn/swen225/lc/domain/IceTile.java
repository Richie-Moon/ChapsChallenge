package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents an Ice Tile on the game board.
 *
 * @author Richie Moon 300663174
 */
public class IceTile extends Tile {

    /**
     * Constructor for IceTile.
     */
    IceTile() {
    }

    @Override
    public void interactable(Interactable interactable) {
        if (!interactable.isVoid() && !(interactable instanceof Player)) {
            throw new IllegalArgumentException("IceTiles can only have Void and Player interactables.");
        }
        super.interactable(interactable);
    }

    @Override
    protected boolean isTileWalkable() {
        return true;
    }

    @Override
    public boolean isIce() {
        return true;
    }

    @Override
    public void interact(Maze.Point location) {
        Maze.player().freeze();
    }

    @Override
    public String toString() {
        return "if";
    }
}
