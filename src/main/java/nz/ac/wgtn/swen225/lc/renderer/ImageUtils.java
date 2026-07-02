package nz.ac.wgtn.swen225.lc.renderer;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for loading and caching images.
 *
 * @author Damon Sue, 300666842
 */
public final class ImageUtils {

    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

    private ImageUtils() {}

    /**
     * Create a JLabel with a scaled icon.
     * @param name the name of the image file (without extension)
     * @param width the desired width
     * @param height the desired height
     * @return a JLabel containing the scaled icon
     */
    public static JLabel iconLabel(String name, int width, int height) {
        String key = name + "_" + width + "x" + height;
        return new JLabel(CACHE.computeIfAbsent(key, k -> loadIcon(name, width, height)));
    }

    /**
     * Get a scaled ImageIcon.
     * @param name the name of the image file (without extension)
     * @param width the desired width
     * @param height the desired height
     * @return the scaled ImageIcon
     */
    public static ImageIcon icon(String name, int width, int height) {
        String key = name + "_" + width + "x" + height;
        return CACHE.computeIfAbsent(key, k -> loadIcon(name, width, height));
    }

    /**
     * Load and scale an image icon from resources.
     * @param name the name of the image file (without extension)
     * @param width the desired width
     * @param height the desired height
     * @return the scaled ImageIcon
     */
    private static ImageIcon loadIcon(String name, int width, int height) {
        return new ImageIcon(new ImageIcon("src/main/resources/assets/images/" + name + ".png")
                        .getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH)
        );
    }
}
