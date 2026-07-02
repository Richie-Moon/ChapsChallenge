package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.renderer.ImageUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.IntStream;

import nz.ac.wgtn.swen225.lc.domain.Color;

/**
 * Panel displaying the player's inventory of keys in a 2x4 grid.
 *
 * @author Damon Sue, 300666842
 */
public class InventoryPanel extends JPanel {

    /**
     * Number of rows in the inventory grid.
     */
    public static final int ROWS = 2;

    /**
     * Number of columns in the inventory grid.
     */
    public static final int COLS = 4;

    // Create a ROWS x COLS array of empty inventory slots
    private final InventorySlot[] inventorySlots = IntStream.range(0, ROWS * COLS)
            .mapToObj(i -> InventorySlot.createEmptySlot())
            .toArray(InventorySlot[]::new);

    /**
     * A single slot in the inventory grid.
     *
     * @author Damon Sue, 300666842
     */
    private static class InventorySlot extends JLabel {

        private static final int SIZE = 60;

        /**
         * Create a new inventory slot with the given image.
         *
         * @param image the image to display in the slot
         */
        private InventorySlot(Image image) {
            super(new ImageIcon(image));
            setPreferredSize(new Dimension(SIZE, SIZE));
            setBackground(new java.awt.Color(200, 200, 200));
            setBorder(BorderFactory.createLineBorder(new java.awt.Color(48, 54, 84), 2));
            setOpaque(true);
        }

        /**
         * Create an empty inventory slot.
         *
         * @return an empty inventory slot
         */
        public static InventorySlot createEmptySlot() {
            return new InventorySlot(ImageUtils.icon("metal_floor", SIZE, SIZE).getImage());
        }

        /**
         * Set the slot to display a key of the given colour, or empty if colour is null.
         *
         * @param colour the colour of the key to display, or null for empty
         */
        public void setSlot(String colour) {
            super.setIcon(ImageUtils.icon(colour != null ? colour + "_key" : "metal_floor", SIZE, SIZE));
        }

    }

    /**
     * Create a new inventory panel.
     */
    public InventoryPanel() {
        setLayout(null);
        setOpaque(false);
        setPreferredSize(new Dimension(240, 140));

        // Add the inventory slots to the panel in a grid layout
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                InventorySlot slot = inventorySlots[COLS * row + col];
                slot.setBounds(
                        30 + col * InventorySlot.SIZE,
                        row * InventorySlot.SIZE,
                        InventorySlot.SIZE,
                        InventorySlot.SIZE
                );
                add(slot);
            }
        }
    }

    /**
     * Update the inventory view to display the given list of key colours.
     *
     * @param colours the list of key colours to display
     */
    public void updateInventoryView(List<Color> colours) {
        for (int i = 0; i < inventorySlots.length; i++) {
            String colour = i < colours.size() ? colours.get(i).toString().toLowerCase() : null;
            inventorySlots[i].setSlot(colour);
        }

    }
}


