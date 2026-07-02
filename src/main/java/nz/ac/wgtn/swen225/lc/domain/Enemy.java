package nz.ac.wgtn.swen225.lc.domain;

import java.util.Random;

/**
 * Represents an enemy on the game board.
 *
 * @author Richie Moon 300663174
 */
public class Enemy extends Actor {

    /**
     * The seed for the random number generator.
     */
    private long seed;

    /**
     * The random number generator.
     */
    private Random random;

    /**
     * Constructor for Enemy class.
     */
    Enemy() {
        this.filenameKey = filenameKey();
        seed = System.nanoTime();
        random = new Random(seed);
    }

    /**
     * Gets the next random direction of the enemy.
     *
     * @return A random direction.
     */
    public Direction nextDir() {
        return Direction.fromInt(random.nextInt(4));
    }

    /**
     * Get the seed for the random number generator.
     *
     * @return The seed used for random enemy movements.
     */
    public long seed() {
        return seed;
    }

    /**
     * Set the seed for the random number generator.
     * @param seed The new seed.
     */
    public void setSeed(long seed) {
        this.seed = seed;
        random = new Random(seed);
    }

    @Override
    public void interact(Maze.Point location) {
        // Player walked into an enemy, game over
        Maze.player().kill();
    }

    @Override
    String filenameKey() {
        return switch (this.direction) {
            case UP -> "eu";
            case DOWN -> "ed";
            case LEFT -> "el";
            case RIGHT -> "er";
        };
    }

    @Override
    public String toString() {
        return "e";
    }
}
