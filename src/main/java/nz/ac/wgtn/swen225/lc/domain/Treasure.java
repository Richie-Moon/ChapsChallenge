package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a Treasure Tile on the game board.
 *
 * @author Richie Moon 300663174
 */
public class Treasure extends Interactable {

    /**
     * Constructor for TreasureTile.
     */
    Treasure() {
        this.filenameKey = toString();
    }

    @Override
    public void interact(Maze.Point location) {
        Maze.collectTreasure();
        Maze.clearInteractable(location);
        Maze.visitor().onTreasureCollected();
    }

    @Override
    public String toString() {
        return "t";
    }
}
