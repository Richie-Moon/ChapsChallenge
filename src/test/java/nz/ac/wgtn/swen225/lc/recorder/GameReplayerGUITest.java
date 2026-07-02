package nz.ac.wgtn.swen225.lc.recorder;

import com.google.gson.Gson;
import nz.ac.wgtn.swen225.lc.app.AppWindow;
import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.persistency.GameLoader;
import nz.ac.wgtn.swen225.lc.persistency.SaveInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import javax.swing.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Test class for the GameReplayerGUI functionality.
 */
public class GameReplayerGUITest {

    private GameReplayerGUI replayerGUI;
    private AppWindow testAppWindow;
    private File testRecordingFile;
    private File recordingsDir;

    @BeforeEach
    void setUp() throws IOException {
        Maze.clearBoard();
        createTestRecordingFile();

        SwingUtilities.invokeLater(() -> {
            testAppWindow = new AppWindow();
            testAppWindow.setVisible(false);
            replayerGUI = new GameReplayerGUI(testAppWindow);
        });

        try {
            SwingUtilities.invokeAndWait(() -> {});
        } catch (Exception e) {
            fail("Failed to initialize GUI components: " + e.getMessage());
        }
    }

    @AfterEach
    void tearDown() {
        // Stop any active operations first
        if (replayerGUI != null) {
            SwingUtilities.invokeLater(() -> replayerGUI.stop());
        }

        SwingUtilities.invokeLater(() -> {
            if (testAppWindow != null) {
                testAppWindow.dispose();
            }
        });

        try {
            SwingUtilities.invokeAndWait(() -> {});
            Thread.sleep(200);
        } catch (Exception e) {
        }

        cleanupTestFiles();
    }

    /**
     * Helper method to ensure test files are properly cleaned up.
     */
    private void cleanupTestFiles() {
        if (testRecordingFile != null && testRecordingFile.exists()) {
            System.gc();

            boolean deleted = false;
            for (int i = 0; i < 5; i++) {
                if (testRecordingFile.delete()) {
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

            if (!deleted && testRecordingFile.exists()) {
                testRecordingFile.deleteOnExit();

                try {
                    Thread.sleep(500);
                    testRecordingFile.delete();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private void createTestRecordingFile() throws IOException {
        SaveInfo testSaveInfo = GameLoader.load("level1.json");
        Recorder testRecording = new Recorder(testSaveInfo, 1, 60);

        testRecording.actions().add(new Action("up", 1000));
        testRecording.actions().add(new Action("right", 2000));

        recordingsDir = new File("src/main/resources/recordings");
        if (!recordingsDir.exists()) {
            recordingsDir.mkdirs();
        }

        testRecordingFile = new File(recordingsDir, "test_recording.json");
        Gson gson = new Gson();
        try (FileWriter writer = new FileWriter(testRecordingFile)) {
            gson.toJson(testRecording, writer);
        }
    }

    @Test
    @DisplayName("Test GameReplayerGUI initialization")
    public void testInitialization() {
        assertNotNull(replayerGUI, "GameReplayerGUI should be initialized");
        assertNotNull(replayerGUI.gameDisplayArea(), "Game display area should be initialized");
        assertFalse(replayerGUI.isPlaying(), "Should not be playing initially");
    }

    @Test
    @DisplayName("Test loading valid recording")
    public void testLoadValidRecording() {
        SwingUtilities.invokeLater(() -> {
            Recorder loadedRecording = replayerGUI.loadRecording("test_recording.json");
            assertNotNull(loadedRecording, "Should load recording successfully");
            assertFalse(loadedRecording.actions().isEmpty(), "Actions should not be empty");
        });

        try {
            SwingUtilities.invokeAndWait(() -> {});
        } catch (Exception e) {
            fail("Loading operation failed: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test loading null filename")
    public void testLoadRecordingWithNullFilename() {
        SwingUtilities.invokeLater(() -> {
            assertThrows(IllegalArgumentException.class,
                () -> replayerGUI.loadRecording(null),
                "Should throw exception for null filename");
        });

        try {
            SwingUtilities.invokeAndWait(() -> {});
        } catch (Exception e) {
            fail("Test operation failed: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test play/pause toggle")
    public void testTogglePlayPause() {
        SwingUtilities.invokeLater(() -> {
            replayerGUI.loadRecording("test_recording.json");

            boolean initialPlaying = replayerGUI.isPlaying();
            replayerGUI.togglePlayPause();

            assertEquals(!initialPlaying, replayerGUI.isPlaying(), "Playing state should be toggled");
        });

        try {
            SwingUtilities.invokeAndWait(() -> {});
        } catch (Exception e) {
            fail("Toggle operation failed: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test basic functionality methods")
    public void testBasicFunctionality() {
        SwingUtilities.invokeLater(() -> {
            assertDoesNotThrow(() -> replayerGUI.setUp(2, 45), "Setup should not throw");
            assertDoesNotThrow(() -> replayerGUI.setCurrentTime(1500), "setCurrentTime should not throw");
            assertDoesNotThrow(() -> replayerGUI.freezeSound(), "freezeSound should not throw");

            assertEquals(60, replayerGUI.startTime(), "Default start time should be 60");
            assertNull(replayerGUI.currentRecording(), "Should be null initially");
        });

        try {
            SwingUtilities.invokeAndWait(() -> {});
        } catch (Exception e) {
            fail("Basic functionality test failed: " + e.getMessage());
        }
    }
}
