package nz.ac.wgtn.swen225.lc.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class MazeTest {

    private static MockVisitor visitor;

    private Tile f() {
        Tile f = Tile.of("f");
        f.interactable(Interactable.of(""));
        return f;
    }

    private Tile[][] getBaseMaze() {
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

        Tile ic = Tile.of("if");
        ic.interactable(Interactable.of(""));

        return new Tile[][]{
                {w, w, w, w, w, w, w},
                {w, fp, f(), f(), f(), f(), w},
                {w, ex, lt, ft, ic, f(), w},
                {w, w, w, w, w, w, w}
        };
    }

    @BeforeEach
    public void setUp() {
        Maze.clearBoard();
        visitor = new MockVisitor(new ArrayList<>());
        Maze.setVisitor(visitor);
        Maze.setupBoard(getBaseMaze(), 1, (Player) Interactable.of("p"));
    }

    @Test
    @DisplayName("Test Maze setup")
    public void testSetUp() {
        Maze.clearBoard();
        MockVisitor visitor = new MockVisitor(new ArrayList<>());
        Maze.setVisitor(visitor);
        Maze.setupBoard(getBaseMaze(), 1, (Player) Interactable.of("p"));
        Assertions.assertEquals(7, Maze.width());
        Assertions.assertEquals(4, Maze.height());

        Assertions.assertEquals(1, Maze.treasuresRemaining());

        Assertions.assertEquals(List.of("Game Started"), visitor.getLog());

        Assertions.assertThrows(IllegalStateException.class, () -> Maze.setupBoard(getBaseMaze(), 1, (Player) Interactable.of("p")));
        Assertions.assertThrows(IllegalArgumentException.class, () -> Maze.setInteractable(new Maze.Point(200, 200), Interactable.of("")));
    }

    @Test
    @DisplayName("Test Maze movement")
    public void testMovement() {
        Maze.move(Direction.UP);
        Assertions.assertEquals("wwwwwww\nwfffffw\nwfffiffw\nwwwwwww\n", Maze.tilesAsString());
        Assertions.assertEquals("vvvvvvv\nvpvvvvv\nvexltvvv\nvvvvvvv\n", Maze.interactablesAsString());
        Assertions.assertEquals(Direction.UP, Maze.player().direction());

        Assertions.assertEquals(List.of("Game Started"), visitor.getLog());

        Maze.move(Direction.RIGHT);
        Assertions.assertEquals(Direction.RIGHT, Maze.player().direction());
        Assertions.assertEquals("ar", Maze.player().filenameKey());
        Assertions.assertEquals("wwwwwww\nwfffffw\nwfffiffw\nwwwwwww\n", Maze.tilesAsString());
        Assertions.assertEquals("vvvvvvv\nvvpvvvv\nvexltvvv\nvvvvvvv\n", Maze.interactablesAsString());

        Assertions.assertEquals(List.of("Game Started", "Player Step", "Player out of Range"), visitor.getLog());
    }

    @Test
    @DisplayName("Test Collecting Treasure")
    public void testCollectingTreasure() {
        Maze.move(Direction.RIGHT);
        Maze.move(Direction.RIGHT);
        Maze.move(Direction.DOWN);

        Assertions.assertEquals(List.of("Game Started",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Treasure Collected",
                "Player Step", "Player out of Range"), visitor.getLog());

        Assertions.assertEquals("wwwwwww\nwfffffw\nwfffiffw\nwwwwwww\n", Maze.tilesAsString());
        Assertions.assertEquals("vvvvvvv\nvvvvvvv\nvexlpvvv\nvvvvvvv\n", Maze.interactablesAsString());
        Assertions.assertEquals(0, Maze.treasuresRemaining());
        Assertions.assertThrows(IllegalStateException.class, Maze::collectTreasure);
        Assertions.assertEquals(new Maze.Point(3, 2), Maze.player().location());
    }


    @Test
    @DisplayName("Test Unlocking Lock")
    public void testUnlockingLock() {
        Maze.move(Direction.RIGHT);
        Maze.move(Direction.DOWN);

        Assertions.assertEquals(List.of("Game Started",
                "Player Step", "Player out of Range"), visitor.getLog());

        Assertions.assertEquals("l", Maze.getTile(new Maze.Point(2, 2)).interactable().toString());
        Assertions.assertFalse(Maze.getTile(new Maze.Point(2, 2)).interactable().isWalkable());
        Assertions.assertEquals("l", Maze.getTile(new Maze.Point(2, 2)).filenameKey());
        Assertions.assertEquals("wwwwwww\nwfffffw\nwfffiffw\nwwwwwww\n", Maze.tilesAsString());
        Assertions.assertEquals("vvvvvvv\nvvpvvvv\nvexltvvv\nvvvvvvv\n", Maze.interactablesAsString());

        Maze.move(Direction.RIGHT);
        Maze.move(Direction.DOWN);

        Assertions.assertEquals(List.of("Game Started",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Treasure Collected",
                "Player Step", "Player out of Range"), visitor.getLog());

        Assertions.assertEquals("l", Maze.getTile(new Maze.Point(2, 2)).interactable().toString());
        Assertions.assertTrue(Maze.getTile(new Maze.Point(2, 2)).interactable().isWalkable());
        Assertions.assertEquals("ul", Maze.getTile(new Maze.Point(2, 2)).filenameKey());
        Assertions.assertEquals("wwwwwww\nwfffffw\nwfffiffw\nwwwwwww\n", Maze.tilesAsString());
        Assertions.assertEquals("vvvvvvv\nvvvvvvv\nvexlpvvv\nvvvvvvv\n", Maze.interactablesAsString());

        // Step onto lock
        Maze.move(Direction.LEFT);
        Assertions.assertEquals("wwwwwww\nwfffffw\nwfffiffw\nwwwwwww\n", Maze.tilesAsString());
        Assertions.assertEquals("vvvvvvv\nvvvvvvv\nvexpvvvv\nvvvvvvv\n", Maze.interactablesAsString());

        Assertions.assertEquals(List.of("Game Started",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Treasure Collected",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range"), visitor.getLog());
    }

    @Test
    @DisplayName("Test Ice Tile")
    public void testIceTile() {
        Maze.move(Direction.RIGHT);
        Maze.move(Direction.RIGHT);
        Maze.move(Direction.RIGHT);
        Maze.move(Direction.DOWN);

        Assertions.assertEquals(List.of("Game Started",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Player Freeze",
                "Player Step", "Player out of Range"), visitor.getLog());

        Assertions.assertEquals("wwwwwww\nwfffffw\nwfffiffw\nwwwwwww\n", Maze.tilesAsString());
        Assertions.assertEquals("vvvvvvv\nvvvvvvv\nvexltpvv\nvvvvvvv\n", Maze.interactablesAsString());

        Assertions.assertEquals("fad", Maze.player().filenameKey());
        Assertions.assertTrue(Maze.player().isFrozen());
        Assertions.assertTrue(Maze.player().onIce());

        // Try move left, should not move
        Maze.move(Direction.LEFT);
        Assertions.assertEquals("wwwwwww\nwfffffw\nwfffiffw\nwwwwwww\n", Maze.tilesAsString());
        Assertions.assertEquals("vvvvvvv\nvvvvvvv\nvexltpvv\nvvvvvvv\n", Maze.interactablesAsString());
        Assertions.assertEquals("fad", Maze.player().filenameKey());
        Assertions.assertEquals(Direction.DOWN, Maze.player().direction());
        Assertions.assertTrue(Maze.player().isFrozen());
        Assertions.assertTrue(Maze.player().onIce());

        Assertions.assertEquals(List.of("Game Started",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Player Freeze",
                "Player Step", "Player out of Range"), visitor.getLog());

        try {
            Thread.sleep(3500);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }


        Assertions.assertEquals(List.of("Game Started",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Player Freeze",
                "Player Step", "Player out of Range",
                "Player Unfreeze"), visitor.getLog());

        // Not frozen anymore
        Assertions.assertFalse(Maze.player().isFrozen());
        Assertions.assertTrue(Maze.player().onIce());
        Assertions.assertEquals("iad", Maze.player().filenameKey());

        Maze.move(Direction.RIGHT);
        Assertions.assertEquals(Direction.RIGHT, Maze.player().direction());
        Assertions.assertEquals("ar", Maze.player().filenameKey());
        Assertions.assertEquals("wwwwwww\nwfffffw\nwfffiffw\nwwwwwww\n", Maze.tilesAsString());
        Assertions.assertEquals("vvvvvvv\nvvvvvvv\nvexltvpv\nvvvvvvv\n", Maze.interactablesAsString());
        Assertions.assertFalse(Maze.player().isFrozen());
        Assertions.assertFalse(Maze.player().onIce());


        Assertions.assertEquals(List.of("Game Started",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Player Freeze",
                "Player Step", "Player out of Range",
                "Player Unfreeze",
                "Player Step", "Player out of Range"), visitor.getLog());
    }

    @Test
    @DisplayName("Test Game Completion")
    public void testGameCompletion() {
        Maze.move(Direction.RIGHT);
        Maze.move(Direction.RIGHT);
        Maze.move(Direction.DOWN);
        Maze.move(Direction.LEFT);
        Maze.move(Direction.LEFT);

        Assertions.assertEquals(List.of("Game Started",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Treasure Collected",
                "Player Step", "Player out of Range",
                "Player Step", "Player out of Range",
                "Level Complete",
                "Player Step", "Player out of Range"), visitor.getLog());
    }

    private Tile[][] getDeathBoard() {
        Tile w = Tile.of("w");
        Tile fp = f();
        Tile fe = f();

        Player p = (Player) Interactable.of("p");
        p.location(new Maze.Point(1, 1));
        Enemy e = (Enemy) Interactable.of("e");
        e.location(new Maze.Point(2, 1));

        fp.interactable(p);
        fe.interactable(e);

        Tile exit = f();
        exit.interactable(Interactable.of("ex"));
        Maze.addEnemy(e);

        return new Tile[][]{
                {w, Tile.of("h"), w, w},
                {exit, fp, fe, w},
                {w, w, w, w}
        };
    }

    @Test
    @DisplayName("Test Death to Enemy (Enemy move)")
    public void testEnemyMoveDeath() {
        Maze.clearBoard();
        visitor = new MockVisitor(new ArrayList<>());
        Maze.setVisitor(visitor);
        Maze.setupBoard(getDeathBoard(), 0, (Player) Interactable.of("p"));

        Maze.moveEnemies();

        Assertions.assertEquals("vvvv\nexevv\nvvvv\n", Maze.interactablesAsString());
        Assertions.assertFalse(Maze.player().alive());
        Assertions.assertEquals(List.of("Game Started", "Player Death", "Player in Range"), visitor.getLog());
    }

    @Test
    @DisplayName("Test Death to Enemy (Player move)")
    public void testPlayerMoveDeath() {
        Maze.clearBoard();
        visitor = new MockVisitor(new ArrayList<>());
        Maze.setVisitor(visitor);
        Maze.setupBoard(getDeathBoard(), 0, (Player) Interactable.of("p"));

        Maze.move(Direction.RIGHT);

        Assertions.assertEquals("vvvv\nexvev\nvvvv\n", Maze.interactablesAsString());
        Assertions.assertFalse(Maze.player().alive());
        Assertions.assertEquals(new Maze.Point(2, 1), Maze.player().location());
        Assertions.assertEquals(List.of("Game Started", "Player Death", "Player in Range"), visitor.getLog());
    }

    @Test
    @DisplayName("Test Player Death to Hole")
    public void testPlayerDeathToHole() {
        Maze.clearBoard();
        visitor = new MockVisitor(new ArrayList<>());
        Maze.setVisitor(visitor);
        Maze.setupBoard(getDeathBoard(), 0, (Player) Interactable.of("p"));

        Maze.move(Direction.UP);

        Assertions.assertEquals("vvvv\nexvev\nvvvv\n", Maze.interactablesAsString());
        Assertions.assertFalse(Maze.player().alive());
        Assertions.assertEquals(new Maze.Point(1, 0), Maze.player().location());
        Assertions.assertEquals(List.of("Game Started", "Player Death", "Player in Range"), visitor.getLog());
    }

    public Tile[][] getEnemyMaze() {
        Tile w = Tile.of("w");
        Interactable empty = Interactable.of("");
        w.interactable(empty);

        Interactable p = Interactable.of("p");
        ((Player) p).location(new Maze.Point(0, 0));
        Tile fp = Tile.of("f");
        fp.interactable(p);
        Tile fl = Tile.of("f");
        fl.interactable(Interactable.of("l"));
        Tile et = Tile.of("f");
        et.interactable(Interactable.of("ex"));
        Tile ft = Tile.of("f");
        ft.interactable(Interactable.of("t"));
        Tile fe = Tile.of("f");
        fe.interactable(Interactable.of("e"));

        return new Tile[][]{
                {fp, fl, et, w},
                {w, w, w, w},
                {ft, fe, f(), w},
                {w, f(), f(), w},
                {w, w, w, w}
        };
    }

    @Test
    @DisplayName("Test enemy movements")
    public void testEnemyMovement() {
        Maze.clearBoard();

        Player p = (Player) Interactable.of("p");
        Maze.setupBoard(getEnemyMaze(), 1, p);

        Enemy e = (Enemy) Maze.getTile(new Maze.Point(1, 2)).interactable();
        e.location(new Maze.Point(1, 2));
        Maze.addEnemy(e);
        Assertions.assertEquals(new Maze.Point(1, 2), e.location());

        Assertions.assertEquals("fffw\nwwww\nfffw\nwffw\nwwww\n", Maze.tilesAsString());
        Assertions.assertEquals("plexv\nvvvv\ntevv\nvvvv\nvvvv\n", Maze.interactablesAsString());

        List<Maze.Point> validPoint = List.of(new Maze.Point(1, 2), new Maze.Point(2, 2), new Maze.Point(1, 3), new Maze.Point(2, 3));
        for (int i = 0; i < 100; i++) {
            Maze.Point oldPoint = e.location();
            Maze.moveEnemies();
            Maze.Point newPoint = e.location();
            Assertions.assertTrue(validPoint.contains(newPoint));
            Assertions.assertNotEquals(oldPoint, newPoint);
        }
    }

    @Test
    @DisplayName("Test enemy seed")
    public void testEnemySeed() {
        Enemy e1 = (Enemy) Interactable.of("e");
        Enemy e2 = (Enemy) Interactable.of("e");

        e1.setSeed(12345);
        e2.setSeed(12345);

        Assertions.assertEquals(12345, e1.seed());
        Assertions.assertEquals(12345, e2.seed());

        for (int i = 0; i < 100; i++) {
            Assertions.assertEquals(e1.nextDir(), e2.nextDir());
        }
    }

    @Test
    @DisplayName("Test maze not setup")
    public void testMazeNotSetup() {
        Maze.clearBoard();
        Assertions.assertThrows(IllegalStateException.class, Maze::player);
        Assertions.assertThrows(IllegalStateException.class, () -> Maze.player((Player) Interactable.of("p")));
        Assertions.assertThrows(IllegalStateException.class, Maze::board);
        Assertions.assertThrows(IllegalStateException.class, () -> Maze.getTile(new Maze.Point(0, 0)));
        Assertions.assertThrows(IllegalStateException.class, () -> Maze.setInteractable(new Maze.Point(0, 0), Interactable.of("")));
        Assertions.assertThrows(IllegalStateException.class, () -> Maze.clearInteractable(new Maze.Point(0, 0)));
        Assertions.assertThrows(IllegalStateException.class, Maze::collectTreasure);
        Assertions.assertThrows(IllegalStateException.class, () -> Maze.move(Direction.RIGHT));
        Assertions.assertThrows(IllegalStateException.class, Maze::moveEnemies);
        Assertions.assertThrows(IllegalStateException.class, () -> new Maze.Point(0, 0).isValid());
    }

    @Test
    @DisplayName("Test Maze points")
    public void testMazePoints() {
        Maze.clearBoard();
        Maze.setupBoard(getBaseMaze(), 1, (Player) Interactable.of("p"));
        Maze.Point p = new Maze.Point(1, 1);
        Assertions.assertTrue(p.isValid());
        Assertions.assertEquals(1, p.x());
        Assertions.assertEquals(1, p.y());
        Assertions.assertEquals(new Maze.Point(1, 1), p);
        Assertions.assertNotEquals(new Maze.Point(1, 2), p);

        Assertions.assertFalse(new Maze.Point(100, 0).isValid());
        Assertions.assertFalse(new Maze.Point(-100, 0).isValid());
        Assertions.assertFalse(new Maze.Point(0, -100).isValid());
        Assertions.assertFalse(new Maze.Point(0, 100).isValid());

        Assertions.assertThrows(IllegalArgumentException.class, () -> new Maze.Point(0, 0).add(Direction.LEFT));

    }
}
