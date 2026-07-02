package nz.ac.wgtn.swen225.lc.domain;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Represents a Tile on the game board.
 *
 * @author Richie Moon 300663174
 */
public abstract class Tile {
    /**
     * Map of tile characters ('w' for wall, 'f' for floor) to Tile constructors/instances.
     */
    private static final Map<String, Supplier<? extends Tile>> tileRegistry = new HashMap<>();

    /**
     * Constructor for Tile.
     */
    Tile() {
    }

    static {
        registerTile("w", WallTile::instance);
        registerTile("f", FloorTile::new);
        registerTile("i", InfoTile::new);
        registerTile("if", IceTile::new);
        registerTile("h", HoleTile::instance);
        registerTile("", VoidTile::instance);
    }

    /**
     * The filename key associated with the tile.
     */
    String filenameKey = toString();

    /**
     * The Interactable on the tile.
     */
    private Interactable interactable;

    /**
     * Factory method for creating Tile instances.
     *
     * @param key The tile character to create.
     * @return The Tile instance.
     * @throws IllegalArgumentException If the given key does not exist in the tileRegistry.
     */
    public static Tile of(String key) {
        return tileRegistry.computeIfAbsent(key, k -> {
            throw new IllegalArgumentException("Tile key " + k + "does not exist. Valid tile keys are: \n" + tileRegistry.keySet());
        }).get();
    }

    /**
     * Registers a tile with the given key and tileSupplier.
     *
     * @param key          The tile character to register.
     * @param tileSupplier The supplier of the tile instance.
     * @throws IllegalArgumentException If the key already exists, or if the key or tileSupplier is null.
     */
    private static void registerTile(String key, Supplier<? extends Tile> tileSupplier) {
        if (tileRegistry.containsKey(key)) {
            throw new IllegalArgumentException("Tile key already exists. Key: " + key);
        } else if (tileSupplier == null) {
            throw new IllegalArgumentException("Tile supplier cannot be null.");
        } else if (key == null) {
            throw new IllegalArgumentException("Tile key cannot be null.");
        }
        tileRegistry.put(key, tileSupplier);
    }

    /**
     * Get the interactable on the tile.
     *
     * @return The Interactable on the tile.
     * @throws IllegalStateException If the tile cannot have an item on it.
     */
    public Interactable interactable() {
        if (this.interactable == null) {
            throw new IllegalStateException("Tile does not have an interactable item on it.");
        }
        return this.interactable;
    }

    /**
     * Set the interactable on the tile.
     *
     * @param interactable The Interactable to place on the tile.
     * @throws IllegalStateException When the tile cannot have certain types of items on them.
     */
    public void interactable(Interactable interactable) {
        if (interactable == null) {
            throw new IllegalArgumentException("Interactable cannot be null.");
        }
        this.interactable = interactable;
    }

    /**
     * Returns whether the tile is empty
     *
     * @return True if the tile has a void interactable, false otherwise.
     */
    public boolean isEmpty() {
        return this.interactable().isVoid();
    }

    /**
     * Determines if the tile is walkable.
     * Uses the template method pattern (with isTileWalkable()).
     *
     * @return True if the Tile is walkable, false otherwise.
     */
    final boolean isWalkable() {
        return this.isTileWalkable() && this.interactable().isWalkable();
    }

    /**
     * Determines if the tile itself is walkable, based on Tile type.
     *
     * @return True if walkable, false otherwise.
     */
    protected abstract boolean isTileWalkable();

    /**
     * Determines if the tile allows enemies to walk on it.
     *
     * @return True if the tile allows enemies to walk on it, false otherwise.
     */
    public boolean allowsEnemy() {
        return false;
    }

    /**
     * Returns whether the tile is void.
     *
     * @return True if the tile is void, false otherwise.
     */
    public boolean isVoid() {
        return false;
    }

    /**
     * Returns whether the tile is ice.
     *
     * @return True if the tile is ice, false otherwise.
     */
    public boolean isIce() {
        return false;
    }

    /**
     * Interact with the tile's interactable item.
     *
     * @param location The location of the tile.
     */
    public void interact(Maze.Point location) {
        this.interactable().interact(location);
    }

    /**
     * Provides the filename key associated with the tile.
     *
     * @return The filename key associated with the tile.
     */
    public String filenameKey() {
        if (!this.isEmpty()) {
            return this.interactable().filenameKey();
        } else {
            return this.filenameKey;
        }
    }
}
