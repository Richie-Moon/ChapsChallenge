package nz.ac.wgtn.swen225.lc.persistency;

import nz.ac.wgtn.swen225.lc.domain.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class PersistencyTests {

	@Test public void testSave() {
		Maze.clearBoard();
		GameLoader.load("savetest.json");
		Assertions.assertEquals("wwwwwwwwwwv\nwffffffiifhw\nwwwwwwwwwwv\n", Maze.tilesAsString());
		Assertions.assertEquals("vvvvvvvvvvv\nvprkvlexevvvv\nvvvvvvvvvvv\n", Maze.interactablesAsString());
		Assertions.assertEquals("[]", Maze.player().keys().toString());

		InfoTile infoTile = (InfoTile)Arrays.stream(Maze.board()).flatMap(Arrays::stream)
			.filter(t -> t instanceof InfoTile).findFirst().orElseThrow(IllegalArgumentException::new);
		Assertions.assertEquals("This is a test save", infoTile.text());

		Enemy enemy = (Enemy)Arrays.stream(Maze.board()).flatMap(Arrays::stream)
			.map(Tile::interactable).filter(i -> i instanceof Enemy)
			.findFirst().orElseThrow(IllegalArgumentException::new);
		Assertions.assertEquals(98349345964L, enemy.seed());

		Maze.move(Direction.RIGHT);
		Assertions.assertEquals("wwwwwwwwwwv\nwffffffiifhw\nwwwwwwwwwwv\n", Maze.tilesAsString());
		Assertions.assertEquals("vvvvvvvvvvv\nvvpvlexevvvv\nvvvvvvvvvvv\n", Maze.interactablesAsString());
		Assertions.assertEquals("[red]", Maze.player().keys().toString());

		SaveInfo info = GameSaver.save("newsave");
		Maze.clearBoard();

		GameLoader.load("newsave_" + info.timeStamp() + ".json");
		Assertions.assertEquals("wwwwwwwwwwv\nwffffffiifhw\nwwwwwwwwwwv\n", Maze.tilesAsString());
		Assertions.assertEquals("vvvvvvvvvvv\nvvpvlexevvvv\nvvvvvvvvvvv\n", Maze.interactablesAsString());
		Assertions.assertEquals("[red]", Maze.player().keys().toString());
	}

	@Test public void testLoading() {
		Maze.clearBoard();
		SaveInfo info = GameLoader.load("test.json");
		Assertions.assertEquals(3, info.map().length);
		Assertions.assertEquals(3, info.interactables().length);

		Assertions.assertEquals(3 , Maze.board().length);
		Assertions.assertEquals(14, Maze.board()[0].length);

		Assertions.assertEquals("iwwwwwwwwwwvifh\nffffffffffffff\nwwwwwwwwwwwvvv\n", Maze.tilesAsString());
		Assertions.assertEquals("vvvvvvvvvvvvvv\nprdgdbdexrkgkbkltevvv\nvvvvvvvvvvvvvv\n", Maze.interactablesAsString());
		Assertions.assertEquals("[red, blue, green, red]" , Maze.player().keys().toString());
	}

	@Test public void testAtLeastOne() {
		Maze.clearBoard();
		SaveInfo level1 = GameLoader.load("level1.json");
		boolean hasLock = Stream.of(level1.interactables())
				.flatMap(Stream::of).anyMatch(i -> Interactable.of(i) instanceof Lock);
		boolean hasExit = Stream.of(level1.interactables())
				.flatMap(Stream::of).anyMatch(i -> Interactable.of(i) instanceof Exit);
		Assertions.assertNotNull(Maze.player());
		Assertions.assertTrue(hasLock && hasExit);

		Maze.clearBoard();
		SaveInfo level2 = GameLoader.load("level2.json");
		hasLock = Stream.of(level2.interactables())
				.flatMap(Stream::of).anyMatch(i -> Interactable.of(i) instanceof Lock);
		hasExit = Stream.of(level2.interactables())
				.flatMap(Stream::of).anyMatch(i -> Interactable.of(i) instanceof Exit);
		Assertions.assertNotNull(Maze.player());
		Assertions.assertTrue(hasLock && hasExit);
	}

	@Test public void loadInvalidFile() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> GameLoader.load("invalid"));
	}

	@Test public void testSaveInfoContent() {
		Maze.clearBoard();
		SaveInfo info = GameLoader.load("savetest.json");
		Assertions.assertEquals("This is a test save", info.infoText());
		Assertions.assertEquals(98349345964L, info.enemySeed());
		Assertions.assertEquals(List.of(), info.keys());

		String[][] map = new String[][]{
			{"w", "w", "w", "w", "w", "w", "w", "w", "w", "w", ""},
			{"w", "f", "f", "f", "f", "f", "f", "i", "if", "h", "w"},
			{"w", "w", "w", "w", "w", "w", "w", "w", "w", "w", ""}};
		String[][] interactables = new String[][]{
			{"", "", "", "", "", "", "", "", "", "", ""},
			{"", "p", "rk", "", "l", "ex", "e", "", "", "", ""},
			{"", "", "", "", "", "", "", "", "", "", ""}};

		Assertions.assertTrue(Arrays.deepEquals(map, info.map()));
		Assertions.assertTrue(Arrays.deepEquals(interactables, info.interactables()));
	}
}
