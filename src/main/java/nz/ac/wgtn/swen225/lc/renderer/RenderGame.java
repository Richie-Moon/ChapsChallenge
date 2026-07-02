package nz.ac.wgtn.swen225.lc.renderer;

import nz.ac.wgtn.swen225.lc.domain.InfoTile;
import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.domain.Tile;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;

/**
 * GamePanel is responsible for rendering the game board.
 * The game board has a 9x9 grid of tiles surrounding the player character.
 *
 * @author Samuel Collinson 300664167
 */
public class RenderGame extends JPanel{
    // Holds all the tile images used in the game.
    private static final HashMap<String, Image> images = new HashMap<>();

    //Static block to initialise the map of images.
    static {
        images.put("f", image("metal_floor"));
        images.put("w", image("metal_wall"));
        images.put("bk", image("blue_key"));
        images.put("gk", image("green_key"));
        images.put("rk", image("red_key"));
        images.put("bd", image("blue_door"));
        images.put("gd", image("green_door"));
        images.put("rd", image("red_door"));
        images.put("ex", image("exit_door"));
        images.put("t", image("treasure"));
        images.put("l", image("lock"));
        images.put("i", image("info"));
        images.put("ad", image("astronaut_down"));
        images.put("au", image("astronaut_up"));
        images.put("al", image("astronaut_left1"));
        images.put("ar", image("astronaut_right1"));
        images.put("ed", image("enemy_down"));
        images.put("eu", image("enemy_up"));
        images.put("er", image("enemy_right"));
        images.put("el", image("enemy_left"));
        images.put("if", image("ice_floor"));
        images.put("h", image("floor_hole"));
        images.put("iad", image("ice_astronaut_down"));
        images.put("iau", image("ice_astronaut_up"));
        images.put("iar", image("ice_astronaut_right"));
        images.put("ial", image("ice_astronaut_left"));
        images.put("fad", image("frozen_astronaut_down"));
        images.put("fau", image("frozen_astronaut_up"));
        images.put("far", image("frozen_astronaut_right"));
        images.put("fal", image("frozen_astronaut_left"));
        images.put("ul", image("unlocked_lock"));
    }

    /**
     * Default constructor for RenderGame.
     */
    public RenderGame() {}


    /**
     * Returns an image of the tile.
     * Uses the ImageUtils class to load the image.
     * @param name filename
     * @return Tile image
     */
    public static Image image(String name){
        int tileSize = 64;
        return ImageUtils.icon(name, tileSize, tileSize).getImage();
    }

    /**
     * Draws the game board around a 9x9 area centered around the player.
     * Overrides the paintComponent method in JPanel.
     * @param g Graphics context used for drawing
     */
    @Override
    protected void paintComponent(Graphics g) {
        // Call the superclass method to ensure proper painting of background and other components
        super.paintComponent(g);
        // Get the player's current position on the board
        Maze.Point playerPos = Maze.player().location();
        int gameSize = 9;
        // Calculate the top left tile coordinates of the 9x9 grid
        int topLeftTileX = playerPos.x() - gameSize / 2;
        int topLeftTileY = playerPos.y() - gameSize / 2;
        // Get the entire game board
        Tile[][] tileGrid = Maze.board();
        // Loop through the 9x9 grid
        for (int row = 0; row < gameSize; row++) {
            for (int col = 0; col < gameSize; col++) {
                // Get the tile at the current position in the grid
                int boardX = topLeftTileX + col;
                int boardY = topLeftTileY + row;
                // If tile is outside game board screen, skip it.
                if(!new Maze.Point(boardX, boardY).isValid()){continue;}
                // Get the tile and its corresponding image
                Tile tile = tileGrid[boardY][boardX];
                String tileString = tile.filenameKey();
                Image tileImage = images.get(tileString);
                int tileSize = 64;
                // Draw the tile image at the current position
                g.drawImage(tileImage, col * tileSize, row * tileSize, tileSize, tileSize, null);
                // Draw the info text if the tile is an InfoTile
                displayInfoText(g);
            }
        }
    }

    /**
     * Redraws the 9x9 tile grid.
     */
    public void updateGrid(){
        repaint();
    }

    /**
     * Displays the info text onto the screen.
     * @param g Graphics context used for drawing
     */
    public void displayInfoText(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        // Get the player's current position on the board
        Maze.Point playerPos = Maze.player().location();
        // Get the tile at the player's current position
        Tile tile = Maze.getTile(playerPos);
        // Check if the tile is an InfoTile
        if (tile instanceof InfoTile it) {
            // Get the info text
            String text = it.text();
            if(text == null) return;
            // Set up font and metrics
            Font font = new Font("Arial", Font.BOLD, 20);
            g2.setFont(font);
            FontMetrics metrics = g2.getFontMetrics(font);
            int maxLineWidth = 300;

            // Split text into lines
            java.util.List<String> lines = new java.util.ArrayList<>();
            for (String rawLine : text.split("\n")) {
                StringBuilder line = new StringBuilder();
                for (String word : rawLine.split(" ")) {
                    if (metrics.stringWidth(line + word + " ") > maxLineWidth) {
                        lines.add(line.toString());
                        line = new StringBuilder();
                    }
                    line.append(word).append(" ");
                }
                lines.add(line.toString());
            }

            // Box dimensions
            int lineHeight = metrics.getHeight();
            int boxWidth = maxLineWidth + 20;
            int boxHeight = lineHeight * lines.size() + 20;

            // Tile grid info
            int tileSize = 64;
            int gameSize = 9;

            // Center of 9x9 grid
            int gridCenterX = tileSize * gameSize / 2;
            // Position of info box
            int boxX = gridCenterX - boxWidth / 2;
            int boxY = getHeight() / 2 + 32;

            // Draw box
            g2.setColor(new Color(50, 50, 50, 200));
            g2.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 15, 15);

            // Draw border
            g2.setColor(Color.YELLOW);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 15, 15);

            // Draw each line of text
            g2.setColor(Color.WHITE);
            int textY = boxY + 10 + metrics.getAscent();
            for (String l : lines) {
                int textWidth = metrics.stringWidth(l.trim());
                int textX = boxX + (boxWidth - textWidth) / 2;
                g2.drawString(l, textX, textY);
                textY += lineHeight;
            }
        }
    }
}
