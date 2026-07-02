package nz.ac.wgtn.swen225.lc.recorder;

import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.persistency.GameLoader;
import nz.ac.wgtn.swen225.lc.persistency.SaveInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

/**
 * Test class for the Recorder functionality.
 */
public class RecorderTest {

    private SaveInfo testSaveInfo;
    private File recordingsDir;

    @BeforeEach
    void setUp() {
        Maze.clearBoard();
        testSaveInfo = GameLoader.load("level1.json");
        Recorder.stopRecording();
        recordingsDir = new File("src/main/resources/recordings");
    }

    @AfterEach
    void tearDown() {
        Recorder.stopRecording();

        // Clean up any test recording files created during tests
        if (recordingsDir != null && recordingsDir.exists()) {
            File[] files = recordingsDir.listFiles((dir, name) ->
                name.startsWith("Recording") && name.endsWith(".json"));
            if (files != null) {
                for (File file : files) {
                    file.delete();
                }
            }
        }
    }

    @Test
    @DisplayName("Test basic recording creation")
    public void testRecordingCreation() {
        Recorder recorder = Recorder.of(testSaveInfo, 1, 60);

        assertNotNull(recorder, "Recorder should not be null");
        assertEquals(testSaveInfo, recorder.baseState(), "Base state should match");
        assertEquals(1, recorder.level(), "Level should match");
        assertEquals(60, recorder.timeLeft(), "Time left should match");
        assertTrue(recorder.actions().isEmpty(), "Actions list should be empty initially");

        Recorder.stopRecording();
    }

    @Test
    @DisplayName("Test action addition")
    public void testActionAddition() throws InterruptedException {
        Recorder recorder = Recorder.of(testSaveInfo, 1, 60);

        Recorder.addAction("up");
        Thread.sleep(20);
        Recorder.addAction("right");

        assertFalse(recorder.actions().isEmpty(), "Should have recorded actions");

        Recorder.stopRecording();
    }

    @Test
    @DisplayName("Test seeking functionality")
    public void testSeeking() {
        Recorder recorder = new Recorder(testSaveInfo, 1, 60);

        assertFalse(recorder.isSeeking(), "Should not be seeking initially");

        recorder.setSeeking(true);
        assertTrue(recorder.isSeeking(), "Should be seeking after setting to true");

        recorder.setSeeking(false);
        assertFalse(recorder.isSeeking(), "Should not be seeking after setting to false");
    }

    @Test
    @DisplayName("Test timer operations")
    public void testTimerOperations() {
        Recorder.of(testSaveInfo, 1, 60);

        assertDoesNotThrow(Recorder::pauseTimer, "Pause timer should not throw");
        assertDoesNotThrow(Recorder::resumeTimer, "Resume timer should not throw");

        Recorder.stopRecording();
    }

    @Test
    @DisplayName("Test stop recording without active recorder")
    public void testStopRecordingWithoutActive() {
        Recorder.stopRecording();
        assertDoesNotThrow(Recorder::stopRecording, "Should not throw when no active recorder");
    }
}
