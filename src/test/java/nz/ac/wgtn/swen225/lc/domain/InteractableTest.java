package nz.ac.wgtn.swen225.lc.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;


public class InteractableTest {
    private Tile f() {
        Tile f = Tile.of("f");
        f.interactable(Interactable.of(""));
        return f;
    }

    private Tile[][] getMaze() {
        Tile w = Tile.of("w");

        Tile fp = Tile.of("f");
        Player p = (Player) Interactable.of("p");
        p.location(new Maze.Point(1, 1));
        p.setAlive();
        fp.interactable(p);

        Tile ft = Tile.of("f");
        ft.interactable(Interactable.of("t"));

        Tile lt = Tile.of("f");
        lt.interactable(Interactable.of("l"));

        Tile ex = Tile.of("f");
        ex.interactable(Interactable.of("ex"));

        return new Tile[][]{
                {w, w, w, w, w, w, w},
                {w, fp, f(), f(), f(), f(), w},
                {w, ex, lt, ft, f(), f(), w},
                {w, w, w, w, w, w, w}
        };
    }

    @BeforeEach
    public void setUp() {
        Maze.clearBoard();
        Player p = (Player) Interactable.of("p");
        Maze.setVisitor(new MockVisitor(new ArrayList<>()));
        Maze.setupBoard(getMaze(), 1, p);
    }

    @Test
    @DisplayName("Test Interactable factory method")
    public void testInteractableFactory() {
        Interactable key = Interactable.of("bk");
        Interactable door = Interactable.of("bd");
        Interactable treasure = Interactable.of("t");
        Interactable enemy = Interactable.of("e");
        Interactable player = Interactable.of("p");
        Interactable lock = Interactable.of("l");
        Interactable empty = Interactable.of("");
        Interactable exit = Interactable.of("ex");

        Assertions.assertInstanceOf(Key.class, key);
        Assertions.assertInstanceOf(Door.class, door);
        Assertions.assertInstanceOf(Treasure.class, treasure);
        Assertions.assertInstanceOf(Enemy.class, enemy);
        Assertions.assertInstanceOf(Actor.class, player);
        Assertions.assertInstanceOf(Player.class, player);
        Assertions.assertInstanceOf(Lock.class, lock);
        Assertions.assertInstanceOf(VoidInteractable.class, empty);
        Assertions.assertInstanceOf(Exit.class, exit);

        Assertions.assertThrows(IllegalArgumentException.class, () -> Interactable.of("invalid"));
    }

    @Test
    @DisplayName("Test Keys")
    public void testKeys() {
        Key bk = (Key) Interactable.of("bk");
        Key rk = (Key) Interactable.of("rk");
        Key gk = (Key) Interactable.of("gk");

        Assertions.assertEquals(Color.BLUE, bk.color());
        Assertions.assertEquals(Color.RED, rk.color());
        Assertions.assertEquals(Color.GREEN, gk.color());

        Assertions.assertEquals("bk", bk.filenameKey());
        Assertions.assertEquals("rk", rk.filenameKey());
        Assertions.assertEquals("gk", gk.filenameKey());

        Assertions.assertTrue(bk.isWalkable());
        Assertions.assertTrue(rk.isWalkable());
        Assertions.assertTrue(gk.isWalkable());

        Assertions.assertFalse(bk.isVoid());
        Assertions.assertFalse(rk.isVoid());
        Assertions.assertFalse(gk.isVoid());

        Maze.Point point = new Maze.Point(2, 1);
        Assertions.assertTrue(point.isValid());

        Maze.setInteractable(point, bk);
        // Would normally call Maze.move(Direction) instead of Maze.getTile() to trigger this code
        Maze.getTile(point).interact(point);
        Assertions.assertTrue(Maze.player().hasKey(bk.color()));
        Assertions.assertSame(Interactable.of(""), Maze.getTile(point).interactable());

        Maze.setInteractable(point, rk);
        Maze.getTile(point).interact(point);
        Assertions.assertTrue(Maze.player().hasKey(rk.color()));
        Assertions.assertSame(Interactable.of(""), Maze.getTile(point).interactable());

        Maze.setInteractable(point, gk);
        Maze.getTile(point).interact(point);
        Assertions.assertTrue(Maze.player().hasKey(gk.color()));
        Assertions.assertSame(Interactable.of(""), Maze.getTile(point).interactable());
    }

    @Test
    @DisplayName("Test Doors")
    public void testDoors() {
        Door bd = (Door) Interactable.of("bd");
        Door rd = (Door) Interactable.of("rd");
        Door gd = (Door) Interactable.of("gd");

        Assertions.assertFalse(bd.isVoid());
        Assertions.assertFalse(rd.isVoid());
        Assertions.assertFalse(gd.isVoid());

        Assertions.assertEquals(Color.BLUE, bd.color());
        Assertions.assertEquals(Color.RED, rd.color());
        Assertions.assertEquals(Color.GREEN, gd.color());

        Assertions.assertEquals("bd", bd.filenameKey());
        Assertions.assertEquals("rd", rd.filenameKey());
        Assertions.assertEquals("gd", gd.filenameKey());

        Maze.Point point = new Maze.Point(2, 1);
        Assertions.assertTrue(point.isValid());

        Maze.setInteractable(point, bd);
        Assertions.assertFalse(bd.isWalkable());
        Maze.player().collectKey(Color.BLUE);
        Assertions.assertTrue(bd.isWalkable());
        Maze.getTile(point).interact(point);
        Assertions.assertSame(Interactable.of(""), Maze.getTile(point).interactable());
    }

    @Test
    @DisplayName("Test player")
    public void testPlayer() {
        Player p = (Player) Interactable.of("p");
        Assertions.assertEquals("p", p.toString());
        Assertions.assertEquals("ad", p.filenameKey());
        Assertions.assertEquals(Direction.DOWN, p.direction());
        Assertions.assertSame(Interactable.of("p"), p);
        Assertions.assertSame(p, Maze.player());
        Assertions.assertTrue(p.isWalkable());
        Assertions.assertFalse(p.isVoid());

        p.collectKey(Color.BLUE);
        Assertions.assertTrue(p.hasKey(Color.BLUE));
        Assertions.assertFalse(p.hasKey(Color.RED));
        Assertions.assertEquals(List.of(Color.BLUE), p.keys());
        Assertions.assertThrows(IllegalArgumentException.class, () -> p.useKey(Color.RED));
        p.useKey(Color.BLUE);
        Assertions.assertFalse(p.hasKey(Color.BLUE));

        p.collectKey(Color.RED);
        p.clearKeys();
        Assertions.assertFalse(p.hasKey(Color.RED));

        Assertions.assertTrue(p.alive());
        p.interact(new Maze.Point(0, 0));  // Point is unused
        Assertions.assertFalse(p.alive());

        // Invalid movement point
        Assertions.assertThrows(IllegalStateException.class, () -> p.move(new Maze.Point(0, 0)));

        p.move(new Maze.Point(2, 1));
        Assertions.assertEquals(new Maze.Point(2, 1), p.location());
        Assertions.assertEquals(Direction.DOWN, p.direction());

        p.direction(Direction.RIGHT);
        Assertions.assertEquals(Direction.RIGHT, p.direction());
        Assertions.assertEquals("ar", p.filenameKey());

        p.direction(Direction.UP);
        Assertions.assertEquals(Direction.UP, p.direction());
        Assertions.assertEquals("au", p.filenameKey());

        p.direction(Direction.LEFT);
        Assertions.assertEquals(Direction.LEFT, p.direction());
        Assertions.assertEquals("al", p.filenameKey());

        p.direction(Direction.DOWN);
        Assertions.assertEquals(Direction.DOWN, p.direction());
        Assertions.assertEquals("ad", p.filenameKey());
    }

    @Test
    @DisplayName("Test Enemy")
    public void testEnemy() {
        Enemy e = (Enemy) Interactable.of("e");
        Assertions.assertEquals("e", e.toString());
        Assertions.assertEquals("ed", e.filenameKey());
        Assertions.assertEquals(Direction.DOWN, e.direction());
        Assertions.assertTrue(e.isWalkable());
        Assertions.assertFalse(e.isVoid());

        e.move(new Maze.Point(2, 1));
        Assertions.assertEquals(new Maze.Point(2, 1), e.location());
        Assertions.assertEquals(Direction.DOWN, e.direction());

        // Invalid movement point
        Assertions.assertThrows(IllegalStateException.class, () -> e.move(new Maze.Point(0, 0)));

        e.interact(new Maze.Point(0, 0));
        Assertions.assertFalse(Maze.player().alive());

        e.direction(Direction.UP);
        Assertions.assertEquals("eu", e.filenameKey());

        e.direction(Direction.LEFT);
        Assertions.assertEquals("el", e.filenameKey());

        e.direction(Direction.DOWN);
        Assertions.assertEquals("ed", e.filenameKey());

        e.direction(Direction.RIGHT);
        Assertions.assertEquals("er", e.filenameKey());
    }

    @Test
    @DisplayName("Test Exit")
    public void testExit() {
        Exit ex = (Exit) Interactable.of("ex");
        Assertions.assertEquals("ex", ex.filenameKey());
        Assertions.assertSame(Interactable.of("ex"), ex);
        Assertions.assertTrue(ex.isWalkable());
        Assertions.assertFalse(ex.isVoid());
    }

    @Test
    @DisplayName("Test Treasure")
    public void testTreasure() {
        Treasure t = (Treasure) Interactable.of("t");
        Assertions.assertEquals("t", t.filenameKey());
        Assertions.assertTrue(t.isWalkable());
        Assertions.assertFalse(t.isVoid());

        Assertions.assertEquals(1, Maze.treasuresRemaining());

        t.interact(new Maze.Point(3, 2));
        Assertions.assertEquals(0, Maze.treasuresRemaining());
    }

    @Test
    @DisplayName("Test Lock Interactable")
    public void testLock() {
        Lock l = (Lock) Interactable.of("l");
        Lock.setLock(true);
        Assertions.assertEquals("l", l.filenameKey());
        Assertions.assertEquals("l", l.toString());
        Assertions.assertSame(Interactable.of("l"), l);
        Assertions.assertFalse(l.isWalkable());
        Assertions.assertFalse(l.isVoid());

        Maze.collectTreasure();
        Assertions.assertEquals("ul", l.filenameKey());
        Assertions.assertEquals("l", l.toString());
        Assertions.assertTrue(l.isWalkable());
    }

    @Test
    @DisplayName("Test Void Interactable")
    public void testVoid() {
        VoidInteractable v = (VoidInteractable) Interactable.of("");
        Assertions.assertSame(Interactable.of(""), v);
        Assertions.assertEquals("v", v.filenameKey());
        Assertions.assertTrue(v.isVoid());
        Assertions.assertTrue(v.isWalkable());
    }

    @Test
    @DisplayName("Test Directions")
    public void testDirections() {
        Direction d = Direction.UP;
        Assertions.assertEquals(Direction.UP, d);
        Assertions.assertEquals("up", d.toString());
        d = Direction.DOWN;
        Assertions.assertEquals(Direction.DOWN, d);
        Assertions.assertEquals("down", d.toString());
        d = Direction.LEFT;
        Assertions.assertEquals(Direction.LEFT, d);
        Assertions.assertEquals("left", d.toString());
        d = Direction.RIGHT;
        Assertions.assertEquals(Direction.RIGHT, d);
        Assertions.assertEquals("right", d.toString());
    }
}
