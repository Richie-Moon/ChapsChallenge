package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a Key Tile on the game board. Can open correspondingly coloured doors.
 *
 * @author Richie Moon 300663174
 */

public class Key extends Interactable {
    private final Color color;

    /**
     * Constructor for KeyTile.
     *
     * @param color the color of the key
     */
    Key(Color color) {
        this.color = color;
        this.filenameKey = toString();
    }

    /**
     * Gets the colour of the key.
     *
     * @return the colour of the key
     */
    public Color color() {
        return color;
    }

    @Override
    public void interact(Maze.Point location) {
        Maze.player().collectKey(this.color);
        Maze.clearInteractable(location);
        Maze.visitor().onKeyCollected();
    }

    @Override
    public String toString() {
        return color.toChar() + "k";
    }
}
