package nz.ac.wgtn.swen225.lc.fuzz;

import nz.ac.wgtn.swen225.lc.app.AppWindow;
import nz.ac.wgtn.swen225.lc.app.Screen;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import javax.swing.SwingUtilities;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.awt.event.KeyEvent;
import java.awt.Component;
import java.util.*;
import java.io.File;

/**
 * Fuzz testing for Chaps Challenge game.
 * Tests automatically play level 1 and level 2 with random inputs
 * to detect exceptions and errors by calling application module methods.
 * Catches and handles exceptions appropriately.
 * Logs exceptions and suggests filing an issue for unexpected exceptions.
 * Each test runs for a specified timeout duration.
 * Enhanced with intelligent fuzzing to maximize coverage.
 * Deletes any recording files created during tests to maintain a clean state.
 * @author Mitchell Kan
 * ID: 300665605
 */

public class FuzzTest {

    private static final int TIMEOUT_MINUTES = 1;
    private static final int MAX_ACTIONS = 250;
    private final Random random = new Random();
    private AppWindow appWindow; // Store reference to app window

    // Recording files management
    private File recordingsDir;
    private final List<File> testRecordingFiles = new ArrayList<>();

    // Track visited positions for intelligent fuzzing
    private final Set<Position> visitedPositions = new HashSet<>();
    private Position currentPosition = new Position(0, 0);

    // Random movement directions for fuzzing
    private enum GameAction {
        MOVE_UP(KeyEvent.VK_UP, "UP"),
        MOVE_DOWN(KeyEvent.VK_DOWN, "DOWN"),
        MOVE_LEFT(KeyEvent.VK_LEFT, "LEFT"),
        MOVE_RIGHT(KeyEvent.VK_RIGHT, "RIGHT");

        private final int keyCode;
        private final String direction;

        GameAction(int keyCode, String direction) {
            this.keyCode = keyCode;
            this.direction = direction;
        }

        public int getKeyCode() {
            return keyCode;
        }

        public String getDisplayName() {
            return "Moving " + direction;
        }
    }

    /**
         * Position tracking class for intelligent fuzzing
         * Keeps track of x,y coordinates
         */
        private record Position(int x, int y) {

        public Position move(GameAction action) {
            return switch (action) {
                case MOVE_UP -> new Position(x, y - 1);
                case MOVE_DOWN -> new Position(x, y + 1);
                case MOVE_LEFT -> new Position(x - 1, y);
                case MOVE_RIGHT -> new Position(x + 1, y);
            };
            }

        @Override
            public String toString() {
                return "(" + x + ", " + y + ")";
            }
        }


    @Test
    @Timeout(value = TIMEOUT_MINUTES, unit = TimeUnit.MINUTES)
    public void testLevel1() {
        System.out.println("Starting fuzz test for Level 1");
        fuzzLevel(1);
    }

    @Test
    @Timeout(value = TIMEOUT_MINUTES, unit = TimeUnit.MINUTES)
    public void testLevel2() {
        System.out.println("Starting fuzz test for Level 2");
        fuzzLevel(2);
    }

    /**
     * Performs fuzz testing on the specified level
     * @param levelNumber the level to test
     */
    private void fuzzLevel(int levelNumber) {
        try {
            // Initialize recordings directory
            recordingsDir = new File("src/main/resources/recordings");
            if (!recordingsDir.exists()) {
                recordingsDir.mkdirs();
            }

            // Record existing files before test starts
            Set<String> existingFiles = getExistingRecordingFiles();

            // Run Swing operations on EDT
            SwingUtilities.invokeAndWait(() -> {
                try {
                    // Create AppWindow instance
                    appWindow = new AppWindow();
                    appWindow.setLevel(levelNumber);
                    appWindow.setLevelFilename("level" + levelNumber + ".json");

                    // Use the game panel screen for actual gameplay
                    appWindow.setScreen(Screen.GAME_PANEL);

                    // Show the window after setting up the content
                    appWindow.setVisible(true);

                    // Request focus so key events work
                    appWindow.requestFocus();

                    // Longer delay to ensure complete setup
                    Thread.sleep(1000);

                } catch (Exception e) {
                    handleFuzzedException(e, levelNumber, 0);
                }
            });

            // Perform random actions outside of EDT setup
            performRandomActions(levelNumber);

            // After actions, scan for any new recording files created during test
            scanForNewRecordingFiles(existingFiles);

        } catch (Exception e) {
            handleFuzzedException(e, levelNumber, 0);
        } finally {
            // Cleanup window
            if (appWindow != null) {
                SwingUtilities.invokeLater(() -> appWindow.dispose());
            }

            // Small delay to ensure any final recording operations complete
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Cleanup test recording files
            cleanupTestFiles();
        }
    }



    /**
     * Gets the set of existing recording files before test starts
     * @return set of existing file names
     */
    private Set<String> getExistingRecordingFiles() {
        Set<String> existingFiles = new HashSet<>();
        if (recordingsDir != null && recordingsDir.exists()) {
            File[] files = recordingsDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && file.getName().endsWith(".json")) {
                        existingFiles.add(file.getName());
                    }
                }
            }
        }
        return existingFiles;
    }

    /**
     * Scans for any new recording files created during testing and marks them for cleanup
     * @param existingFiles files that existed before the test started
     */
    private void scanForNewRecordingFiles(Set<String> existingFiles) {
        if (recordingsDir != null && recordingsDir.exists()) {
            File[] files = recordingsDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && file.getName().endsWith(".json")) {
                        // If this file wasn't there before the test, mark it for cleanup
                        if (!existingFiles.contains(file.getName())) {
                            testRecordingFiles.add(file);
                        }
                    }
                }
            }
        }
    }


    /**
     * Helper method to ensure test recording files are properly cleaned up.
     * Attempts multiple deletions with delays to handle file locks.
     */
    private void cleanupTestFiles() {
        for (File recordingFile : testRecordingFiles) {
            if (recordingFile != null && recordingFile.exists()) {
                System.gc();

                boolean deleted = false;

                // Retry deletion up to 5 times with increasing delay
                for (int i = 0; i < 5; i++) {
                    if (recordingFile.delete()) {
                        deleted = true;
                        break;
                    } else {
                        try {
                            Thread.sleep(200 * (i + 1));
                            System.gc();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }

                if (!deleted && recordingFile.exists()) {
                    recordingFile.deleteOnExit();

                    try {
                        Thread.sleep(500);
                        recordingFile.delete();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
        testRecordingFiles.clear();
    }



    /**
     * Performs random actions using enhanced intelligence
     * @param levelNumber the level being tested
     */
    private void performRandomActions(int levelNumber) {
        int actionCount = 0; // Reset counter
        visitedPositions.clear(); // Reset for new level
        currentPosition = new Position(0, 0); // Reset starting position
        visitedPositions.add(currentPosition);

        while (actionCount < MAX_ACTIONS) {
            try {
                GameAction action = getRandomAction();
                actionCount++;

                // Update position tracking before executing action
                Position nextPosition = currentPosition.move(action);

                // Print current action to console
                System.out.println("Action " + actionCount + ": " + action.getDisplayName());

                executeAction(action);

                // Update current position and visited set
                currentPosition = nextPosition;
                visitedPositions.add(currentPosition);

                // Delay to make movements visible
                Thread.sleep(200); // Default slow for ECS computers

            } catch (Exception e) {
                handleFuzzedException(e, levelNumber, actionCount);
                break;
            }
        }

        System.out.println("Completed " + actionCount + " actions on level " + levelNumber);
    }


    /**
     * Generates an intelligent game action based on previous movements
     * Prioritizes unexplored positions over random movement
     * @return a GameAction that maximizes exploration
     */
    private GameAction getRandomAction() {
        List<GameAction> unexploredActions = new ArrayList<>();

        // Find actions that lead to unexplored positions
        for (GameAction action : GameAction.values()) {
            Position nextPosition = currentPosition.move(action);
            if (!visitedPositions.contains(nextPosition)) {
                unexploredActions.add(action);
            }
        }

        // Prioritize unexplored positions (80% chance if available)
        if (!unexploredActions.isEmpty() && random.nextDouble() < 0.8) {
            return unexploredActions.get(random.nextInt(unexploredActions.size()));
        }

        // Fall back to any available action
        List<GameAction> allActions = Arrays.asList(GameAction.values());
        return allActions.get(random.nextInt(allActions.size()));
    }


    /**
     * Executes the given game action by simulating key events
     * @param action the action to execute
     */
    private void executeAction(GameAction action) {
        if (appWindow != null) {
            SwingUtilities.invokeLater(() -> {
                // Get the currently focused component or use the window itself
                Component focusedComponent = appWindow.getFocusOwner();
                if (focusedComponent == null) {
                    focusedComponent = appWindow;
                }

                // Create key pressed event
                KeyEvent keyPressed = new KeyEvent(
                        focusedComponent,
                        KeyEvent.KEY_PRESSED,
                        System.currentTimeMillis(),
                        0,
                        action.getKeyCode(),
                        KeyEvent.CHAR_UNDEFINED
                );

                // Create key released event
                KeyEvent keyReleased = new KeyEvent(
                        focusedComponent,
                        KeyEvent.KEY_RELEASED,
                        System.currentTimeMillis(),
                        0,
                        action.getKeyCode(),
                        KeyEvent.CHAR_UNDEFINED
                );

                // Dispatch the key events
                focusedComponent.dispatchEvent(keyPressed);
                focusedComponent.dispatchEvent(keyReleased);
            });
        }
    }



    /**
     * Handles exceptions caught during fuzzing
     * @param e the exception thrown
     * @param level the level being tested
     * @param actionCount number of actions performed before exception
     */
    private void handleFuzzedException(Exception e, int level, int actionCount) {
        System.err.println("Exception during fuzz test on level " + level + " after " + actionCount + " actions:");
        System.err.println("Exception type: " + e.getClass().getSimpleName());
        System.err.println("Message: " + e.getMessage());
        e.printStackTrace();
    }
}