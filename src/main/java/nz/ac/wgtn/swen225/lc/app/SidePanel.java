package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;

import nz.ac.wgtn.swen225.lc.domain.Maze;

/**
 * Side panel displaying the player's current level, time left, treasures left to collect, and inventory of keys.
 *
 * @author Damon Sue, 300666842
 */
public class SidePanel extends JPanel {

    private final JLabel levelLabel;
    private final JLabel timeLabel;
    private final JLabel treasuresLabel;
    private final InventoryPanel inventoryPanel = new InventoryPanel();
    private final Image backgroundImg = new ImageIcon("src/main/resources/assets/images/side_panel_background.png")
            .getImage();

    /**
     * Create a side panel displaying:
     * <Ul>
     * <LI>The current level</LI>
     * <LI>The time left in the level</LI>
     * <LI>The number of treasures left to collect</LI>
     * <LI>The player's inventory of keys</LI>
     * </UL>
     */
    public SidePanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(Box.createGlue());
        levelLabel = createLabel("");
        add(levelLabel);

        add(Box.createGlue());
        timeLabel = createLabel("");
        add(timeLabel);

        add(Box.createGlue());
        treasuresLabel = createLabel("");
        add(treasuresLabel);

        add(Box.createGlue());
        add(createLabel("INVENTORY"));
        add(inventoryPanel);
    }

    /**
     * Create a styled label for the side panel.
     *
     * @param text The text to display in the label.
     * @return The styled JLabel.
     */
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Futura.SIZE_24.bold());
        label.setForeground(new java.awt.Color(255, 215, 0));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    /**
     * Set the level display to a fixed level number.
     *
     * @param level The fixed level number to display (doesn't have to be the current level).
     */
    public void setLevelLabel(int level) {
        levelLabel.setText("LEVEL: " + level);
    }

    /**
     * Update the time left display.
     *
     * @param seconds The time left in seconds.
     */
    public void updateTime(int seconds) {
        timeLabel.setText("TIME LEFT: " + seconds + "s");
    }

    /**
     * Set the initial values for level, time left, and treasures left.
     *
     * @param level     The current level.
     * @param time      The time left in seconds.
     * @param treasures The number of treasures left to collect.
     */
    public void setInitialValues(int level, int time, int treasures) {
        levelLabel.setText("LEVEL: " + level);
        timeLabel.setText("TIME LEFT: " + time + "s");
        treasuresLabel.setText("TREASURES LEFT: " + treasures);
    }

    /**
     * Update the treasures left and inventory display on the side panel.
     */
    public void update() {
        treasuresLabel.setText("TREASURES LEFT: " + Maze.treasuresRemaining());
        inventoryPanel.updateInventoryView(Maze.player().keys());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), this);
    }
}
