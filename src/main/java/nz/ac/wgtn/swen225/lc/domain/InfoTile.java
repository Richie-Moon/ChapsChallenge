package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents an Info Tile on the game board. Contains informational text for the player.
 *
 * @author Richie Moon 300663174
 */
public class InfoTile extends Tile {
    private String text = "";

    /**
     * Constructor for InfoTile.
     */
    InfoTile() {
    }

    /**
     * Set the text associated with this InfoTile.
     *
     * @param text The text to set.
     */
    public void text(String text) {
        this.text = text;
    }

    /**
     * Returns the text associated with this InfoTile.
     *
     * @return The text associated with this InfoTile.
     */
    public String text() {
        return text;
    }

    @Override
    protected boolean isTileWalkable() {
        return true;
    }

    @Override
    public void interactable(Interactable interactable) {
        if (!interactable.isVoid() && !(interactable instanceof Player)) {
            throw new IllegalArgumentException("InfoTile can only contain void or Player interactables.");
        }
        super.interactable(interactable);
    }

    @Override
    public void interact(Maze.Point location) {
        Maze.visitor().onPlayerGetsInfo();
    }

    @Override
    public String toString() {
        return "i";
    }
}
