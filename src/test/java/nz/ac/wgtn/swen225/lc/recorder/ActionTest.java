package nz.ac.wgtn.swen225.lc.recorder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;

/**
 * Test class for the Action record.
 */
public class ActionTest {

    @Test
    @DisplayName("Test Action creation and accessors")
    public void testActionCreation() {
        Action action = new Action("up", 100);

        assertEquals("up", action.direction(), "Direction should be 'up'");
        assertEquals(100, action.millisecond(), "Millisecond should be 100");
        assertEquals("player", action.type(), "Type should be 'player'");
        assertNull(action.enemyPositions(), "Enemy positions should be null for player action");
    }

    @Test
    @DisplayName("Test Action with different directions")
    public void testActionDirections() {
        String[] directions = {"up", "down", "left", "right"};

        for (int i = 0; i < directions.length; i++) {
            Action action = new Action(directions[i], i * 10);
            assertEquals(directions[i], action.direction(), "Direction should match input");
            assertEquals(i * 10, action.millisecond(), "Millisecond should match input");
        }
    }

    @Test
    @DisplayName("Test Action equality")
    public void testActionEquality() {
        Action action1 = new Action("up", 100);
        Action action2 = new Action("up", 100);
        Action action3 = new Action("down", 100);
        Action action4 = new Action("up", 200);

        assertEquals(action1, action2, "Actions with same parameters should be equal");
        assertNotEquals(action1, action3, "Actions with different directions should not be equal");
        assertNotEquals(action1, action4, "Actions with different milliseconds should not be equal");
    }

    @Test
    @DisplayName("Test Action toString")
    public void testActionToString() {
        Action action = new Action("right", 150);
        String toString = action.toString();

        assertTrue(toString.contains("right"), "ToString should contain direction");
        assertTrue(toString.contains("150"), "ToString should contain millisecond");
    }

    @Test
    @DisplayName("Test Action with null direction")
    public void testActionWithNullDirection() {
        assertDoesNotThrow(() -> new Action(null, 100));
        Action action = new Action(null, 100);
        assertNull(action.direction(), "Direction should be null");
        assertEquals(100, action.millisecond(), "Millisecond should still be accessible");
    }

    @Test
    @DisplayName("Test Action with negative millisecond")
    public void testActionWithNegativeMillisecond() {
        Action action = new Action("left", -50);
        assertEquals("left", action.direction(), "Direction should be accessible");
        assertEquals(-50, action.millisecond(), "Negative millisecond should be allowed");
    }

    @Test
    @DisplayName("Test enemy snapshot creation")
    public void testEnemySnapshotCreation() {
        List<Action.EnemyPosition> positions = Arrays.asList(
            new Action.EnemyPosition(5, 10, "up"),
            new Action.EnemyPosition(3, 7, "down")
        );

        Action enemyAction = Action.enemySnapshot(250, positions);

        assertEquals("", enemyAction.direction(), "Enemy snapshot should have empty direction");
        assertEquals(250, enemyAction.millisecond(), "Millisecond should match");
        assertEquals("enemy_snapshot", enemyAction.type(), "Type should be enemy_snapshot");
        assertEquals(positions, enemyAction.enemyPositions(), "Enemy positions should match");
    }

    @Test
    @DisplayName("Test isPlayerAction method")
    public void testIsPlayerAction() {
        Action playerAction = new Action("up", 100);
        Action enemyAction = Action.enemySnapshot(100, List.of());

        assertTrue(playerAction.isPlayerAction(), "Player action should return true");
        assertFalse(enemyAction.isPlayerAction(), "Enemy snapshot should return false");
    }

    @Test
    @DisplayName("Test isEnemySnapshot method")
    public void testIsEnemySnapshot() {
        Action playerAction = new Action("up", 100);
        Action enemyAction = Action.enemySnapshot(100, List.of());

        assertFalse(playerAction.isEnemySnapshot(), "Player action should return false");
        assertTrue(enemyAction.isEnemySnapshot(), "Enemy snapshot should return true");
    }

    @Test
    @DisplayName("Test EnemyPosition record")
    public void testEnemyPosition() {
        Action.EnemyPosition position = new Action.EnemyPosition(10, 15, "right");

        assertEquals(10, position.x(), "X coordinate should match");
        assertEquals(15, position.y(), "Y coordinate should match");
        assertEquals("right", position.direction(), "Direction should match");
    }

    @Test
    @DisplayName("Test EnemyPosition equality")
    public void testEnemyPositionEquality() {
        Action.EnemyPosition pos1 = new Action.EnemyPosition(5, 8, "left");
        Action.EnemyPosition pos2 = new Action.EnemyPosition(5, 8, "left");
        Action.EnemyPosition pos3 = new Action.EnemyPosition(5, 8, "right");

        assertEquals(pos1, pos2, "Same positions should be equal");
        assertNotEquals(pos1, pos3, "Different directions should not be equal");
    }

    @Test
    @DisplayName("Test full Action constructor")
    public void testFullActionConstructor() {
        List<Action.EnemyPosition> positions = List.of(
                new Action.EnemyPosition(1, 2, "up")
        );

        Action action = new Action("test", 500, "custom", positions);

        assertEquals("test", action.direction());
        assertEquals(500, action.millisecond());
        assertEquals("custom", action.type());
        assertEquals(positions, action.enemyPositions());
        assertFalse(action.isPlayerAction());
        assertFalse(action.isEnemySnapshot());
    }
}
