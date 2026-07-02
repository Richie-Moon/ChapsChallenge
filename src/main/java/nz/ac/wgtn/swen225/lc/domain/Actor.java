package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents an Actor Tile on the game board. Actors include the player and enemies.
 *
 * @author Richie Moon 300663174
 */

abstract class Actor extends Interactable {
    /**
     * The location of the actor
     */
    public Maze.Point location;
    /**
     * The direction the actor is currently facing.
     */
    protected Direction direction = Direction.DOWN;

    /**
     * Returns the location of the actor.
     *
     * @return The location of the actor.
     */
    public Maze.Point location() {
        return location;
    }

    /**
     * Sets the direction the actor is facing.
     *
     * @param direction The new direction the actor is facing.
     */
    public void direction(Direction direction) {
        this.direction = direction;
    }

    /**
     * Gets the direction of the actor
     *
     * @return The direction the actor is facing.
     */
    public Direction direction() {
        return direction;
    }

    /**
     * Set the actor's location.
     *
     * @param location The new location of the actor.
     */
    public void location(Maze.Point location) {
        this.location = location;
    }

    /**
     * Move the actor in the given direction.
     *
     * @param newLocation The location to move to.
     * @throws IllegalStateException If the actor cannot move to the new location (e.g. if it is not empty).
     */
    public void move(Maze.Point newLocation) {
        if (!Maze.getTile(newLocation).isWalkable()) {
            throw new IllegalStateException("Actor cannot move to a non-empty tile.");
        }
        location(newLocation);
        Maze.setInteractable(location(), this);
    }
}
