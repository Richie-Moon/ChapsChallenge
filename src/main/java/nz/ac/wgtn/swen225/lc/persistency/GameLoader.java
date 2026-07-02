package nz.ac.wgtn.swen225.lc.persistency;

import com.google.gson.Gson;
import nz.ac.wgtn.swen225.lc.domain.*;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.stream.IntStream;

/**
 * Contains methods which loads game data from a JSON file.
 * Loads the relevant game information such as the map tiles, interactable locations,
 * player/enemy positions and time remaining.
 *
 * @author Joey Manuguid 300663583
 */
public class GameLoader {

	/**
	 * Constructor is private so new GameLoaders aren't made.
	 */
	private GameLoader() {}

	/**
	 * Reads a JSON file containing all the level information, making a
	 * SaveInfo object from it, then passes the SaveInfo to createObjects().
	 *
	 * @param fileName The name of the JSON file where the data is loaded from.
	 * @return The SaveInfo instance containing all the save data.
	 * @throws IllegalArgumentException When the file is not a JSON.
	 * @throws RuntimeException When the file path does not exist.
	 */
	public static SaveInfo load(String fileName) {
		if (!fileName.endsWith(".json")) throw new IllegalArgumentException("Not a JSON file");
		Gson gson = new Gson();
		String path = "src/main/resources/levels/";
		if (!(fileName.equals("level1.json") || fileName.equals("level2.json"))) path += "saves/";
		path += fileName;
		try {
			FileReader reader = new FileReader(path);
			SaveInfo info = gson.fromJson(reader, SaveInfo.class);
			info.countTreasure();
			createObjects(info);
			return info;
		} catch (FileNotFoundException e) {
			throw new RuntimeException("File " + path + " not found");
		}
	}

	/**
	 * Uses the data stored in the SaveInfo object to create the various
	 * objects within the game by calling factory methods.
	 *
	 * @param info Contains game data.
	 */
	public static void createObjects(SaveInfo info) {
		Tile[][] newBoard = new Tile[info.map().length][info.map()[0].length];
		String[][] map = info.map();
		String[][] interactables = info.interactables();

		// Creates the player character.
		Player player = Player.instance();

		// Creates each tile object and sets their interactable, then puts the tile on the board.
		IntStream.range(0, map.length)
		.forEach(row -> IntStream.range(0, map[row].length)
			.forEach(col -> {
				Tile t = Tile.of(map[row][col]);
				if (t instanceof InfoTile infoTile) infoTile.text(info.infoText());
				Interactable i = Interactable.of(interactables[row][col]);
				t.interactable(i);
				newBoard[row][col] = t;
				if (i.toString().equals("p")) player.location(new Maze.Point(col, row));
				if (i instanceof Enemy e) {
					e.setSeed(info.enemySeed());
					e.location(new Maze.Point(col, row));
					Maze.addEnemy(e);
				}
			})
		);

		Maze.setupBoard(newBoard, info.remainingTreasure(), player);

		// Adds each key back into the player's inventory.
		info.keys().forEach(k -> {
			Key key = (Key)Interactable.of(k);
			player.collectKey(key.color());
		});
	}
}

