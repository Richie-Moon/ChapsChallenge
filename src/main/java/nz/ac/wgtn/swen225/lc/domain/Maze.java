package nz.ac.wgtn.swen225.lc.domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents the maze game board.
 *
 * @author Richie Moon 300663174
 */
public class Maze {
    /**
     * The enemies in the maze.
     */
    private static final List<Enemy> enemies = new ArrayList<>();
    /**
     * Whether the game is completed.
     */
    static boolean gameCompleted = false;
    /**
     * Whether the board has been set.
     */
    private static boolean boardSet = false;
    /**
     * The controllable player character.
     */
    private static Player player;
    /**
     * The number of treasures remaining in the level.
     */
    private static int treasuresRemaining;
    /**
     * The visitor for the maze. Triggers on maze events.
     */
    private static Visitor visitor = new Visitor() {
    };
    /**
     * The maze board.
     */
    private static Tile[][] board;
    /**
     * The width of the maze board.
     */
    private static int width;
    /**
     * The height of the maze board.
     */
    private static int height;

    /**
     * Private constructor to prevent instantiation.
     */
    private Maze() {
    }

    /**
     * Get the player on the board
     *
     * @return The player character.
     * @throws IllegalStateException If the board has not been set.
     */
    public static Player player() {
        if (!boardSet) {
            throw new IllegalStateException("Maze board not set.");
        }
        return player;
    }

    /**
     * Set the player character.
     *
     * @param newPlayer Sets the player character.
     * @throws IllegalStateException If the board has not been set.
     */
    public static void player(Player newPlayer) {
        if (!boardSet) {
            throw new IllegalStateException("Maze board not set.");
        }
        player = newPlayer;
    }

    /**
     * Sets the maze board and the number of treasures in the level.
     *
     * @param newBoard     The new board to set.
     * @param numTreasures The number of treasures in the level.
     * @param p            The player character.
     * @throws IllegalStateException    If the board has already been set.
     * @throws IllegalArgumentException If the player location is invalid.
     */
    public static void setupBoard(Tile[][] newBoard, int numTreasures, Player p) {
        treasuresRemaining(numTreasures);

        // Could change to auto clear.
        if (boardSet) {
            throw new IllegalStateException("Maze board already set. Clear the board first. ");
        } else if (!isBoardValid(newBoard)) {
            throw new IllegalArgumentException("Invalid board shape.");
        }

        boardSet = true;
        height = newBoard.length;
        width = newBoard[0].length;
        board = newBoard;
        gameCompleted = false;
        player = p;
        player.reset();
        if (board[player.location().y()][player.location().x()].isIce()) {
            player.onIce(true);
        }
        Lock.setLock(numTreasures != 0);
        visitor().onGameStart();
    }

    /**
     * Validates the board by checking if: <br>
     * 1. There is only 1 player, lock and exit. <br>
     * 2. The number of columns are the same across each row.
     *
     * @param board The board to validate.
     * @return True if the board is valid, false otherwise.
     * @throws IllegalArgumentException If the board is invalid.
     */
    private static boolean isBoardValid(Tile[][] board) {
        if (!checkNumPlayers(board)) {
            throw new IllegalArgumentException("Invalid board shape.");
        }
        if (!checkNumLocks(board)) {
            throw new IllegalArgumentException("Board must have exactly 1 Lock tile, or 0 remaining treasures.");
        }
        if (!checkNumExits(board)) {
            throw new IllegalArgumentException("Board must have exactly 1 Exit tile.");
        }
        return checkValidShape(board);
    }

    /**
     * Checks that there is exactly one player on the board.
     *
     * @param board The board to check.
     * @return True if there is exactly one player, false otherwise.
     */
    private static boolean checkNumPlayers(Tile[][] board) {
        return Arrays.stream(board)
                .map(Arrays::asList)
                .flatMap(List::stream)
                .filter(tile -> tile.interactable() instanceof Player)
                .count() == 1;
    }

    /**
     * Checks that there is exactly one lock on the board.
     *
     * @param board The board to check.
     * @return True if there is exactly one lock, false otherwise.
     */
    private static boolean checkNumLocks(Tile[][] board) {
        boolean hasLock = Arrays.stream(board)
                .map(Arrays::asList)
                .flatMap(List::stream)
                .filter(tile -> tile.interactable() instanceof Lock)
                .count() == 1;
        return hasLock || treasuresRemaining() == 0;
    }

    /**
     * Checks that there is exactly one exit on the board.
     *
     * @param board The board to check.
     * @return True if there is exactly one exit, false otherwise.
     */
    private static boolean checkNumExits(Tile[][] board) {
        return Arrays.stream(board).map(Arrays::asList).flatMap(List::stream).filter(tile -> tile.interactable() instanceof Exit).count() == 1;
    }

    /**
     * Checks that the board is a valid shape (i.e. all rows have the same number of columns).
     *
     * @param board The board to check.
     * @return True if the board is a valid shape, false otherwise.
     */
    private static boolean checkValidShape(Tile[][] board) {
        return Arrays.stream(board).allMatch(row -> row.length == board[0].length);
    }

    /**
     * Clears the maze board.
     */
    public static void clearBoard() {
        boardSet = false;
        enemies.clear();
        // Maybe unnecessary
        if (player != null) {
            player.clearKeys();
        }
        board = null;
        treasuresRemaining = 0;
        height = 0;
        width = 0;
    }

    /**
     * Gets the game board.
     *
     * @return the game board.
     * @throws IllegalStateException If the board has not been set.
     */
    public static Tile[][] board() {
        if (!boardSet) {
            throw new IllegalStateException("Maze board not set.");
        }
        return board;
    }

    /**
     * Gets the tile at the given point.
     *
     * @param point The location to get the tile from.
     * @return The tile at the given point.
     * @throws IllegalStateException    If the board has not been set.
     * @throws IllegalArgumentException If the point is on a void tile.
     */
    public static Tile getTile(Point point) {
        if (!boardSet) {
            throw new IllegalStateException("Maze board not set.");
        }
        Tile at = board[point.y][point.x];
        if (at.isVoid()) {
            throw new IllegalArgumentException("Point is on void tile.");
        }
        return at;
    }

    /**
     * Sets the interactable at the given point.
     *
     * @param point        The location to set the interactable.
     * @param interactable The interactable to set.
     * @throws IllegalStateException    If the board has not been set.
     * @throws IllegalArgumentException If the point is invalid.
     */
    public static void setInteractable(Point point, Interactable interactable) {
        if (!boardSet) {
            throw new IllegalStateException("Maze board not set.");
        }
        if (!point.isValid()) {
            throw new IllegalArgumentException("Invalid point.");
        }
        Tile at = getTile(point);
        // Could check if tile is empty
        at.interactable(interactable);

        assert at.interactable() == interactable;
    }

    /**
     * Clears the interactable at the given point (replaces with void).
     *
     * @param point The location to set the interactable.
     */
    public static void clearInteractable(Point point) {
        setInteractable(point, Interactable.of(""));
        assert getTile(point).interactable().isVoid();
    }

    /**
     * Gets the width of the maze board.
     *
     * @return the width of the maze board.
     */
    public static int width() {
        return width;
    }

    /**
     * Gets the height of the maze board.
     *
     * @return the height of the maze board.
     */
    public static int height() {
        return height;
    }

    /**
     * Adds an enemy to the board
     *
     * @param enemy The enemy to add (its location should already be set).
     */
    public static void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    /**
     * Gets the number of treasures remaining.
     *
     * @return the number of treasures remaining.
     */
    public static int treasuresRemaining() {
        return treasuresRemaining;
    }

    /**
     * Set the number of treasures remaining.
     *
     * @param numRemaining Set the number of treasures remaining.
     */
    private static void treasuresRemaining(int numRemaining) {
        treasuresRemaining = numRemaining;
    }

    /**
     * Decrements the number of treasures remaining.
     *
     * @throws IllegalStateException If the board has not been set.
     * @throws IllegalStateException If there are no treasures remaining.
     */
    public static void collectTreasure() {
        if (!boardSet) {
            throw new IllegalStateException("Maze board not set.");
        }
        if (treasuresRemaining == 0) {
            throw new IllegalStateException("No treasures remaining.");
        }
        treasuresRemaining--;
        if (treasuresRemaining == 0) {
            Lock.setLock(false);
        }
    }

    /**
     * Gets the enemies in the maze.
     *
     * @return The enemies in the maze.
     */
    public static List<Enemy> enemies() {
        return enemies;
    }

    /**
     * Interacts with the interactable on the tile in the given direction and moves the player if the tile is walkable.
     *
     * @param direction The direction to move in.
     * @throws IllegalStateException If the board has not been set.
     */
    public static void move(Direction direction) {
        if (!boardSet) {
            throw new IllegalStateException("Maze board not set.");
        }
        if (player.isFrozen()) {
            return;
        }
        player.direction(direction);
        Point current = player.location;
        Point movingTo = player.location.add(direction);
        Tile destTile = getTile(movingTo);
        if (destTile.isWalkable()) {
            destTile.interact(movingTo);
            clearInteractable(current);
            player.move(movingTo);
            assert player.location().equals(movingTo);

            if (enemyWithinRange()) {
                visitor().playerInRangeOfEnemy();
            } else {
                visitor().playerOutOfRangeOfEnemy();
            }
        } else {
            assert player.location().equals(current);
        }
    }

    /**
     * Moves all enemies in the maze.
     */
    public static void moveEnemies() {
        if (!boardSet) {
            throw new IllegalStateException("Maze board not set.");
        }
        for (Enemy e : enemies) {
            Point currentLocation = e.location();
            Point newLocation;
            Direction moving;
            Tile destTile;
            do {
                moving = e.nextDir();
                newLocation = e.location().add(moving);
                destTile = getTile(newLocation);
            } while (!destTile.allowsEnemy() || !(destTile.isEmpty() || destTile.interactable().isPlayer()));
            e.direction(moving);
            destTile.interact(newLocation);
            e.move(newLocation);
            clearInteractable(currentLocation);
            assert e.location().equals(newLocation);
        }

        if (enemyWithinRange()) {
            visitor().playerInRangeOfEnemy();
        } else {
            visitor().playerOutOfRangeOfEnemy();
        }
    }

    /**
     * Whether any enemies are within range of the player.
     *
     * @return True if enemies are within range, false otherwise.
     */
    public static boolean enemyWithinRange() {
        int range = 6;
        return enemies.stream().anyMatch(e -> Point.distance(e.location(), player.location()) <= range);
    }

    /**
     * Gets the tiles on the maze board as a 2D array
     *
     * @return A string representation of the tiles on the maze board.
     */
    public static String tilesAsString() {
        StringBuilder sb = new StringBuilder();
        Arrays.stream(board).map(Arrays::asList).forEach(l -> {
            l.forEach(t -> sb.append(t.toString()));
            sb.append("\n");
        });
        return sb.toString();
    }

    /**
     * Gets the interactables on the maze board as a 2D array
     *
     * @return A string representation of the interactables on the maze board.
     */
    public static String interactablesAsString() {
        StringBuilder sb = new StringBuilder();
        Arrays.stream(board).map(Arrays::asList).forEach(l -> {
            l.forEach(t -> sb.append(t.interactable().toString()));
            sb.append("\n");
        });
        return sb.toString();
    }

    /**
     * Checks if the game is over (player dead or level complete).
     *
     * @return True if the game is over, false otherwise.
     */
    public static boolean isGameOver() {
        if (!boardSet) {
            throw new IllegalStateException("Maze board not set.");
        }
        return !player.alive() || gameCompleted;
    }

    /**
     * Sets the visitor for the maze.
     *
     * @param visitor The visitor to set.
     */
    public static void setVisitor(Visitor visitor) {
        Maze.visitor = visitor;
    }

    /**
     * Gets the visitor for the maze.
     *
     * @return The visitor for the maze.
     */
    public static Visitor visitor() {
        return visitor;
    }

    /**
     * A record class for a point in the maze.
     *
     * @param x the x coordinate.
     * @param y the y coordinate.
     */
    public record Point(int x, int y) {

        /**
         * Calculates the distance between two points.
         *
         * @param p1 The first point.
         * @param p2 The second point.
         * @return The distance between the two points.
         */
        public static double distance(Point p1, Point p2) {
            return Math.sqrt(Math.pow(p1.x - p2.x, 2) + Math.pow(p1.y - p2.y, 2));
        }

        /**
         * Checks if a given point is valid
         *
         * @return True if the point is valid, false otherwise.
         * @throws IllegalStateException If the board has not been set.
         */
        public boolean isValid() {
            if (!Maze.boardSet) {
                throw new IllegalStateException("Cannot check validity of Point: maze board not set.");
            }
            return x >= 0 && x < Maze.width && y >= 0 && y < Maze.height;
        }

        /**
         * Adds the given direction to the point.
         *
         * @param direction The direction to add.
         * @return The point with the direction added.
         * @throws IllegalArgumentException If the point is invalid.
         */
        public Point add(Direction direction) {
            Point moved = new Point(x + direction.deltaX(), y + direction.deltaY());
            if (!moved.isValid()) {
                throw new IllegalArgumentException("Cannot move to invalid point.");
            }
            return moved;
        }
    }
}
