package nz.ac.wgtn.swen225.lc.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class TileTest {
    @BeforeEach
    public void resetPlayer() {
        Player p = ((Player) Interactable.of("p"));
        p.direction(Direction.DOWN);
        p.unFreeze();
        p.setAlive();
        p.onIce(false);
    }

    @Test
    @DisplayName("Test tile factory method")
    public void testTileFactory() {
        Assertions.assertInstanceOf(FloorTile.class, Tile.of("f"));
        Assertions.assertInstanceOf(WallTile.class, Tile.of("w"));
        Assertions.assertInstanceOf(VoidTile.class, Tile.of(""));
        Assertions.assertInstanceOf(InfoTile.class, Tile.of("i"));
        Assertions.assertInstanceOf(IceTile.class, Tile.of("if"));
        Assertions.assertInstanceOf(HoleTile.class, Tile.of("h"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> Tile.of("invalid"));
    }

    @Test
    @DisplayName("Test interactables on Wall tile")
    public void testWallTile() {
        Tile wall = Tile.of("w");
        Assertions.assertSame(wall, Tile.of("w"));  // Singleton
        Assertions.assertSame(Interactable.of(""), wall.interactable());
        wall.interactable(Interactable.of(""));
        Assertions.assertFalse(wall.isWalkable());
        Assertions.assertEquals("w", wall.filenameKey());
        Assertions.assertTrue(wall.isEmpty());
        Assertions.assertFalse(wall.isIce());
        Assertions.assertFalse(wall.isVoid());
        Assertions.assertThrows(IllegalStateException.class, () -> wall.interactable(Interactable.of("bk")));
    }

    @Test
    @DisplayName("Test interactables on Void tile")
    public void testVoidTile() {
        Tile voidTile = Tile.of("");
        Assertions.assertSame(voidTile, Tile.of(""));  // Singleton
        Assertions.assertSame(Interactable.of(""), voidTile.interactable());
        Assertions.assertTrue(voidTile.isEmpty());
        Assertions.assertFalse(voidTile.isIce());
        Assertions.assertTrue(voidTile.isVoid());
        Assertions.assertEquals("v", voidTile.filenameKey());
        Assertions.assertThrows(IllegalStateException.class, voidTile::isWalkable);
        Assertions.assertThrows(IllegalStateException.class, () -> voidTile.interactable(Interactable.of("bk")));
    }

    @Test
    @DisplayName("Test interactables on Floor tile")
    public void testFloorTile() {
        Tile floorTile = Tile.of("f");
        floorTile.interactable(Interactable.of(""));
        Assertions.assertFalse(floorTile.isVoid());
        Assertions.assertTrue(floorTile.isEmpty());
        Assertions.assertTrue(floorTile.isWalkable());
        Assertions.assertEquals("f", floorTile.filenameKey());
        floorTile.interactable(Interactable.of("bk"));
        Assertions.assertFalse(floorTile.isIce());
        Assertions.assertEquals("bk", floorTile.filenameKey());
    }

    @Test
    @DisplayName("Test interactables on Info tiles")
    public void testInfoTile() {
        Tile infoTile = Tile.of("i");
        Assertions.assertFalse(infoTile.isVoid());
        Assertions.assertFalse(infoTile.isIce());
        infoTile.interactable(Interactable.of(""));
        Assertions.assertSame(Interactable.of(""), infoTile.interactable());
        Assertions.assertEquals("i", infoTile.filenameKey());
        infoTile.interactable(Interactable.of("p"));
        Assertions.assertSame(Interactable.of("p"), infoTile.interactable());
        Assertions.assertEquals("ad", infoTile.filenameKey());

        // Should do nothing
        infoTile.interact(new Maze.Point(0, 0));

        Assertions.assertThrows(IllegalArgumentException.class, () -> infoTile.interactable(Interactable.of("gk")));
        Assertions.assertFalse(infoTile.isEmpty());
        Assertions.assertTrue(infoTile.isWalkable());
    }

    @Test
    @DisplayName("Test text on InfoTiles")
    public void testInfoTileText() {
        InfoTile infoTile = (InfoTile) Tile.of("i");
        Assertions.assertEquals("", infoTile.text());
        infoTile.text("Hello World!");
        Assertions.assertEquals("Hello World!", infoTile.text());
    }

    @Test
    @DisplayName("Test Ice Tiles")
    public void testIceTile() {
        Tile iceTile = Tile.of("if");
        Assertions.assertDoesNotThrow(() -> iceTile.interactable(Interactable.of("")));
        Assertions.assertFalse(iceTile.isVoid());
        Assertions.assertTrue(iceTile.isEmpty());
        Assertions.assertTrue(iceTile.isWalkable());
        Assertions.assertTrue(iceTile.isIce());
        Assertions.assertEquals("if", iceTile.filenameKey());
        Assertions.assertDoesNotThrow(() -> iceTile.interactable(Interactable.of("p")));
    }

    @Test
    @DisplayName("testHoleTile")
    public void testHoleTile() {
        Tile h = Tile.of("h");
        Assertions.assertSame(h, Tile.of("h"));
        Assertions.assertSame(Interactable.of(""), h.interactable());
        h.interactable(Interactable.of(""));
        Assertions.assertTrue(h.isWalkable());
        Assertions.assertEquals("h", h.filenameKey());
        Assertions.assertTrue(h.isEmpty());
        Assertions.assertFalse(h.isIce());
        Assertions.assertFalse(h.isVoid());
        Assertions.assertThrows(IllegalStateException.class, () -> h.interactable(Interactable.of("bk")));
    }

    @Test
    @DisplayName("Test that items cannot be placed on the wall tile")
    public void testItemsCannotBeOnWall() {
        Tile wall = Tile.of("w");
        wall.interactable(Interactable.of(""));
        Assertions.assertThrows(IllegalStateException.class, () -> wall.interactable(Interactable.of("bk")));
        Assertions.assertThrows(IllegalStateException.class, () -> wall.interactable(Interactable.of("p")));
    }

    @Test
    @DisplayName("Test that items cannot be placed on the void tile")
    public void testItemsCannotBeOnVoid() {
        Tile voidTile = Tile.of("");
        voidTile.interactable(Interactable.of(""));
        Assertions.assertThrows(IllegalStateException.class, () -> voidTile.interactable(Interactable.of("rk")));
    }

    @Test
    @DisplayName("Test that items cannot be placed on the info tile")
    public void testItemsCannotBeOnInfoTile() {
        Tile infoTile = Tile.of("i");
        infoTile.interactable(Interactable.of(""));
        Assertions.assertThrows(IllegalArgumentException.class, () -> infoTile.interactable(Interactable.of("rk")));
    }

    @Test
    @DisplayName("Test that items cannot be placed on the ice tile")
    public void testItemsCannotBeOnIceTile() {
        Tile iceTile = Tile.of("if");
        iceTile.interactable(Interactable.of(""));
        Assertions.assertThrows(IllegalArgumentException.class, () -> iceTile.interactable(Interactable.of("rk")));
    }

    @Test
    @DisplayName("Test null interactable")
    public void testNullInteractable() {
        Assertions.assertThrows(IllegalStateException.class, () -> Tile.of("f").interactable());
        Assertions.assertThrows(IllegalArgumentException.class, () -> Tile.of("f").interactable(null));
    }
}
