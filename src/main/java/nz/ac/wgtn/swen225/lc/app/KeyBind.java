package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.util.List;

/**
 * <p>Enum representing key bindings for game actions.</p>
 * <p>Each enum constant corresponds to a specific action and its associated key stroke.</p>
 *
 * @author Damon Sue, 300666842
 */
public enum KeyBind {

    /**
     * Movement rebind for moving up.
     */
    MOVE_UP("UP"),

    /**
     * Movement rebind for moving left.
     */
    MOVE_LEFT("LEFT"),

    /**
     * Movement rebind for moving down.
     */
    MOVE_DOWN("DOWN"),

    /**
     * Movement rebind for moving right.
     */
    MOVE_RIGHT("RIGHT"),

    /**
     * Fixed key bind for loading a game.
     */
    LOAD_GAME("ctrl R"),

    /**
     * Fixed key bind for exiting without saving.
     */
    EXIT_NO_SAVE("ctrl X"),

    /**
     * Fixed key bind for saving and exiting.
     */
    SAVE_AND_EXIT("ctrl S"),

    /**
     * Fixed key bind for pausing the game.
     */
    PAUSE("SPACE"),

    /**
     * Fixed key bind for resuming the game.
     */
    RESUME("ESCAPE"),

    /**
     * Fixed key bind for starting level 1.
     */
    START_LEVEL_1("ctrl 1"),

    /**
     * Fixed key bind for starting level 2.
     */
    START_LEVEL_2("ctrl 2");

    private KeyStroke key;

    /**
     * Constructor to initialise the key binding with a specific key stroke.
     *
     * @param keyStroke the key stroke for the action
     */
    KeyBind(String keyStroke) {
        this.key = KeyStroke.getKeyStroke(keyStroke);
    }

    /**
     * Get a list of movement key bindings (these are rebindable).
     *
     * @return list of movement key bindings
     */
    public static List<KeyBind> movementBinds() {
        return List.of(MOVE_UP, MOVE_LEFT, MOVE_DOWN, MOVE_RIGHT);
    }

    /**
     * Get a list of fixed key bindings (these are not rebindable).
     *
     * @return list of fixed key bindings
     */
    public static List<KeyBind> fixedBinds() {
        return List.of(LOAD_GAME, EXIT_NO_SAVE, SAVE_AND_EXIT, PAUSE, RESUME, START_LEVEL_1, START_LEVEL_2);
    }

    /**
     * Get the key stroke associated with this key binding.
     *
     * @return the key stroke
     */
    public KeyStroke get() {
        return key;
    }

    /**
     * Set the key stroke for this key binding.
     *
     * @param key the new key stroke
     */
    public void set(KeyStroke key) {
        this.key = key;
    }

    @Override
    public String toString() {
        return this.name().replace("_", " ");
    }
}
