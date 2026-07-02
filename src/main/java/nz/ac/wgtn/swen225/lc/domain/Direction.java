package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents directions which actors can face and move.
 *
 * @author Richie Moon 300663174
 */

public enum Direction {
    /**
     * Up
     */
    UP(0, -1),

    /**
     * Down
     */
    DOWN(0, 1),

    /**
     * Left
     */
    LEFT(-1, 0),

    /**
     * Right
     */
    RIGHT(1, 0);

    /**
     * The change in x for the direction.
     */
    private final int deltaX;

    /**
     * The change in y for the direction.
     */
    private final int deltaY;


    /**
     * Constructor for the Direction enum.
     *
     * @param deltaX the change in x for the direction
     * @param deltaY the change in y for the direction
     */
    Direction(int deltaX, int deltaY) {
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    /**
     * Converts an integer representation of a direction into the corresponding Direction enum value.
     *
     * @param i integer representation of the direction. Should be between 0-3
     * @return the corresponding Direction enum value
     * @throws IllegalArgumentException if the input integer does not match any valid direction
     */
    public static Direction fromInt(int i) {
        return switch (i) {
            case 0 -> UP;
            case 1 -> DOWN;
            case 2 -> LEFT;
            case 3 -> RIGHT;
            default -> throw new IllegalArgumentException("Invalid direction: " + i);
        };
    }

    /**
     * Converts a string representation of a direction into the corresponding Direction enum value.
     *
     * @param dirString the string representation of the direction (e.g., "up", "down", "left", "right")
     * @return the corresponding Direction enum value
     * @throws IllegalArgumentException if the input string does not match any valid direction
     */
    public static Direction fromString(String dirString) {
        return switch (dirString) {
            case "up" -> UP;
            case "down" -> DOWN;
            case "left" -> LEFT;
            case "right" -> RIGHT;
            default -> throw new IllegalArgumentException("Invalid direction: " + dirString);
        };
    }

    /**
     * Returns the change in x for the direction.
     *
     * @return the change in x for the direction
     */
    public int deltaX() {
        return deltaX;
    }

    /**
     * Returns the change in y for the direction
     *
     * @return the change in y for the direction
     */
    public int deltaY() {
        return deltaY;
    }


    /**
     * Returns the character representation of the direction (e.g., "u", "d", "l", "r")
     *
     * @return the character representation of the direction
     */
    public String toChar() {
        return switch (this) {
            case UP -> "u";
            case DOWN -> "d";
            case LEFT -> "l";
            case RIGHT -> "r";
        };
    }

    @Override
    public String toString() {
        return switch (this) {
            case UP -> "up";
            case DOWN -> "down";
            case LEFT -> "left";
            case RIGHT -> "right";
        };
    }
}
