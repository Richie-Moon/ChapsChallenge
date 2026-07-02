package nz.ac.wgtn.swen225.lc.app;

import java.awt.*;

/**
 * Enum representing different sizes of the Futura font for consistent use throughout the application.
 *
 * @author Damon Sue, 300666842
 */
public enum Futura {
    /**
     * Font size 12 of Futura.
     */
    SIZE_12(12),

    /**
     * Font size 14 of Futura.
     */
    SIZE_14(14),

    /**
     * Font size 16 of Futura.
     */
    SIZE_16(16),

    /**
     * Font size 18 of Futura.
     */
    SIZE_18(18),

    /**
     * Font size 20 of Futura.
     */
    SIZE_20(20),

    /**
     * Font size 24 of Futura.
     */
    SIZE_24(24),

    /**
     * Font size 28 of Futura.
     */
    SIZE_28(28),

    /**
     * Font size 32 of Futura.
     */
    SIZE_32(32);

    private static final String NAME = "Futura";
    private final int size;

    /**
     * Constructor for the Futura enum.
     *
     * @param size the size of the font
     */
    Futura(int size) {
        this.size = size;
    }

    /**
     * Get the Font object with the specified size.
     *
     * @return the futura font
     */
    public Font font() {
        return new Font(NAME, Font.PLAIN, size);
    }

    /**
     * Get the bold Font object with the specified size.
     *
     * @return the bold futura font
     */
    public Font bold() {
        return new Font(NAME, Font.BOLD, size);
    }
}
