package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents the colors for keycards and doors available in the game.
 *
 * @author Richie Moon 300663174
 */

public enum Color {
    /**
     * Green
     */
    GREEN,

    /**
     * Blue
     */
    BLUE,

    /**
     * Red
     */
    RED;

    /**
     * Returns the character representation of the color (the first letter).
     *
     * @return The character representation of the color.
     */
    public String toChar() {
        return switch (this) {
            case GREEN -> "g";
            case BLUE -> "b";
            case RED -> "r";
        };
    }

    @Override
    public String toString() {
        return switch (this) {
            case GREEN -> "green";
            case BLUE -> "blue";
            case RED -> "red";
        };
    }
}
