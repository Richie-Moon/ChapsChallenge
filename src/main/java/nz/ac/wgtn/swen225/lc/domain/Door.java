package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a Door on the game board. Doors can be opened with a key of the same color.
 *
 * @author Richie Moon 300663174
 */

public class Door extends Interactable {
    private final Color color;

    /**
     * Constructor for Door.
     *
     * @param color the color of the door
     */
    Door(Color color) {
        this.color = color;
        this.filenameKey = toString();
    }

    /**
     * Gets the colour of the door.
     *
     * @return the colour of the door
     */
    public Color color() {
        return color;
    }

    @Override
    public void interact(Maze.Point location) {
        if (isWalkable()) {
            Maze.clearInteractable(location);
            Maze.player().useKey(color);
            Maze.visitor().onDoorOpen();
        }
    }

    @Override
    public boolean isWalkable() {
        return Maze.player().hasKey(color);
    }

    @Override
    public String toString() {
        return color.toChar() + "d";
    }
}
