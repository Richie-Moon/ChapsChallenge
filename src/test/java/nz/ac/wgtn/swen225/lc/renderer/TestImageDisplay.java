package nz.ac.wgtn.swen225.lc.renderer;

import javax.swing.*;
import java.awt.*;
import java.util.*;

/**
 * Test class for the image display on a GUI.
 * Draws a grid of images.
 * An image is allocated to an integer, and using the 2D array can display the image at that position.
 */
public class TestImageDisplay extends JPanel {
    // 2D array representing the grid of images to be displayed.
    int[][] tileGrid = {
            {1, 1, 1, 1, 1},
            {1, 0, 0, 0, 1},
            {1, 0, 2, 0, 1},
            {1, 0, 0, 0, 1},
            {1, 1, 1, 1, 1}
    };
    private final int tileSize = 64;

    // Position of the top left corner of the grid.
    private final int xPosition = 300;
    private final int yPosition = 200;

    // All loaded images.
    private Map<Integer, Image> images;

    public TestImageDisplay() {
        // Initialise images
        images = loadImages();
    }

    /**
     * Loads all images into a map.
     */
    public Map<Integer, Image> loadImages(){
        Map<Integer, Image> images = new HashMap<>();
        images.put(0, new ImageIcon("src/main/resources/assets/images/metal_floor.png").getImage());
        images.put(1, new ImageIcon("src/main/resources/assets/images/metal_wall.png").getImage());
        images.put(2, new ImageIcon("src/main/resources/assets/images/astronaut_down.png").getImage());
        return images;
    }

    /**
     * Iterates through the 2D array and draws the images at a given position.
     * Overrides the paintComponent method in JPanel.
     * @param g Graphics context used for drawing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for(int i = 0; i < tileGrid.length; i++) {
            for(int j = 0; j < tileGrid[i].length; j++) {
                int tile = tileGrid[i][j];
                Image img = images.get(tile);
                g.drawImage(img, j * tileSize + xPosition, i * tileSize + yPosition, tileSize, tileSize, null);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Custom Renderer");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 800);

            TestImageDisplay gui = new TestImageDisplay();
            frame.add(gui);
            frame.setVisible(true);
        });
    }
}