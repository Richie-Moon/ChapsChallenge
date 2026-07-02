package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a Floor Tile on the game board.
 *
 * @author Richie Moon 300663174
 */

public class FloorTile extends Tile {

    /**
     * Constructor for FloorTile.
     */
    FloorTile() {
    }

    @Override
    public boolean allowsEnemy() {
        return true;
    }

    @Override
    protected boolean isTileWalkable() {
        return true;
    }

    @Override
    public String toString() {
        return "f";
    }
}
