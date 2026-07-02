package nz.ac.wgtn.swen225.lc.persistency;

import java.util.List;

/**
 * Contains all game information that will be used for saving/loading.
 *
 * @author Joey Manuguid 300663583
 */
public class SaveInfo {
    private String[][] map;
    private String[][] interactables;
    private List<String> keys;
    private int remainingTreasure = 0;
    private String infoText;
    private long enemySeed;
    private String timeStamp;

    /**
     * Constructor for SaveInfo.
     *
     * @param map The 2D string array representing the map tiles.
     * @param interactables The 2D string array representing the interactables.
     * @param keys The list of keys the player has.
     * @param infoText The text to be displayed on the info tile.
     * @param enemySeed The enemy's movement seed.
     * @param timeStamp The time when the game was saved.
     */
    public SaveInfo(String[][] map, String[][] interactables, List<String> keys,
                    String infoText, long enemySeed, String timeStamp) {
        this.map = map;
        this.interactables = interactables;
        this.keys = keys;
        this.infoText = infoText;
        this.enemySeed = enemySeed;
        this.timeStamp = timeStamp;
    }

    /**
     * Goes through each tile on the board, counting how much treasure is left.
     */
    public void countTreasure() {
        for (String[] row : interactables) {
            for (String interactable : row) {
                if (interactable.equals("t")) remainingTreasure++;
            }
        }
    }

    /**
     * The the 2D array of map tiles.
     *
     * @return 2d array of map tiles.
     */
    public String[][] map() {
        return map;
    }

    /**
     * The 2D array of interactables
     *
     * @return 2d array of interactables.
     */
    public String[][] interactables() {
        return interactables;
    }

    /**
     * Returns the list of keys the player has.
     *
     * @return List of keys the player has.
     */
    public List<String> keys() {
        return keys;
    }

    /**
     * Gets the number of treasures left in the level.
     *
     * @return How much treasure is left in the level.
     */
    public int remainingTreasure() {
        return remainingTreasure;
    }

    /**
     * Gets the text to be displayed on the info tile.
     *
     * @return The text to be displayed on the info tile.
     */
    public String infoText() {
        return infoText;
    }

    /**
     * Gets the enemy's movement seed.
     *
     * @return The enemy's movement seed.
     */
    public long enemySeed() {
        return enemySeed;
    }

    /**
     * Gets the time when the game was saved.
     *
     * @return The time when the game was saved.
     */
    public String timeStamp() {
        return timeStamp;
    }
}
