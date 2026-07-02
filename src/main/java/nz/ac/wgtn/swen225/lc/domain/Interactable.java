package nz.ac.wgtn.swen225.lc.domain;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Represents an interactable item on a tile on the game board.
 *
 * @author Richie Moon 300663174
 */
public abstract class Interactable {
    /**
     * Map of interactable keys to Interactable constructors/instances.
     */
    private static final Map<String, Supplier<? extends Interactable>> interactableRegistry = new HashMap<>();

    // Register the interactables to the registry.
    static {
        registerInteractable("p", Player::instance);
        registerInteractable("rd", () -> new Door(Color.RED));
        registerInteractable("gd", () -> new Door(Color.GREEN));
        registerInteractable("bd", () -> new Door(Color.BLUE));
        registerInteractable("ex", Exit::instance);
        registerInteractable("rk", () -> new Key(Color.RED));
        registerInteractable("gk", () -> new Key(Color.GREEN));
        registerInteractable("bk", () -> new Key(Color.BLUE));
        registerInteractable("l", Lock::instance);
        registerInteractable("t", Treasure::new);
        registerInteractable("e", Enemy::new);
        registerInteractable("", VoidInteractable::instance);
    }

    /**
     * The filename key for the interactable.
     */
    protected String filenameKey;

    /**
     * Constructor for Interactable class.
     */
    Interactable() {
    }

    /**
     * Factory method for getting Interactable items.
     *
     * @param key The key associated with the Interactable.
     * @return The Interactable item.
     * @throws IllegalArgumentException If the given key is not mapped to an interactable item.
     */
    public static Interactable of(String key) {
        return interactableRegistry.computeIfAbsent(key, k -> {
            throw new IllegalArgumentException("No Interactable registered for key: " + k);
        }).get();
    }


    /**
     * Registers an Interactable with the given key and supplier.
     *
     * @param key      The key to register the Interactable with.
     * @param supplier The supplier of the Interactable.
     * @throws IllegalArgumentException If the key already exists, or if the key or supplier is null.
     */
    private static void registerInteractable(String key, Supplier<? extends Interactable> supplier) {
        if (interactableRegistry.containsKey(key)) {
            throw new IllegalArgumentException("Interactable key already exists. Key: " + key);
        } else if (supplier == null) {
            throw new IllegalArgumentException("Interactable supplier cannot be null.");
        } else if (key == null) {
            throw new IllegalArgumentException("Interactable key cannot be null.");
        }
        interactableRegistry.put(key, supplier);
    }

    /**
     * Returns the filename key for the interactable.
     *
     * @return The filename key for the interactable.
     */
    String filenameKey() {
        return filenameKey;
    }

    /**
     * Interact with the interactable.
     *
     * @param location The location of the interactable.
     * @throws IllegalStateException If the interactable is void.
     */
    abstract void interact(Maze.Point location);

    /**
     * Returns whether the interactable can we walked on.
     *
     * @return true if the interactable can be walked on.
     */
    public boolean isWalkable() {
        return true;
    }

    /**
     * Whether this interactable is a player
     *
     * @return True if the interactable is a player, false otherwise.
     */
    public boolean isPlayer() {
        return false;
    }

    /**
     * Returns whether the interactable is void
     *
     * @return True if the interactable is void (empty), false otherwise.
     */
    public boolean isVoid() {
        return false;
    }
}
