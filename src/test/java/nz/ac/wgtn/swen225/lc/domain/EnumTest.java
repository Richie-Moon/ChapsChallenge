package nz.ac.wgtn.swen225.lc.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class EnumTest {

    @Test
    @DisplayName("Test Direction Singletons")
    public void testDirectionSingleton() {
        Direction d = Direction.DOWN;
        Assertions.assertSame(d, Direction.DOWN);

        Direction u = Direction.UP;
        Assertions.assertSame(u, Direction.UP);

        Direction r = Direction.RIGHT;
        Assertions.assertSame(r, Direction.RIGHT);

        Direction l = Direction.LEFT;
        Assertions.assertSame(l, Direction.LEFT);
    }

    @Test
    @DisplayName("Test Direction fromString")
    public void testDirectionFromString() {
        Assertions.assertEquals(Direction.DOWN, Direction.fromString("down"));
        Assertions.assertEquals(Direction.UP, Direction.fromString("up"));
        Assertions.assertEquals(Direction.RIGHT, Direction.fromString("right"));
        Assertions.assertEquals(Direction.LEFT, Direction.fromString("left"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> Direction.fromString("invalid"));
    }

    @Test
    @DisplayName("Test Direction from int")
    public void testDirectionFromInt() {
        Assertions.assertEquals(Direction.UP, Direction.fromInt(0));
        Assertions.assertEquals(Direction.DOWN, Direction.fromInt(1));
        Assertions.assertEquals(Direction.LEFT, Direction.fromInt(2));
        Assertions.assertEquals(Direction.RIGHT, Direction.fromInt(3));
        Assertions.assertThrows(IllegalArgumentException.class, () -> Direction.fromInt(4));
    }

    @Test
    @DisplayName("Test Color Singleton")
    public void testColorSingleton() {
        Color c = Color.RED;
        Assertions.assertSame(c, Color.RED);

        c = Color.BLUE;
        Assertions.assertSame(c, Color.BLUE);

        c = Color.GREEN;
        Assertions.assertSame(c, Color.GREEN);
    }

    @Test
    @DisplayName("Test Color toChar")
    public void testToChar() {
        Assertions.assertEquals("r", Color.RED.toChar());
        Assertions.assertEquals("b", Color.BLUE.toChar());
        Assertions.assertEquals("g", Color.GREEN.toChar());
    }

    @Test
    @DisplayName("Test Color toString")
    public void testToString() {
        Assertions.assertEquals("red", Color.RED.toString());
        Assertions.assertEquals("blue", Color.BLUE.toString());
        Assertions.assertEquals("green", Color.GREEN.toString());
    }

}
