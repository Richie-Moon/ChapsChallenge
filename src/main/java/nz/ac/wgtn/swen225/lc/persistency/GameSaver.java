package nz.ac.wgtn.swen225.lc.persistency;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import nz.ac.wgtn.swen225.lc.domain.Enemy;
import nz.ac.wgtn.swen225.lc.domain.InfoTile;
import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.domain.Tile;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * Contains methods for saving the game information to a JSON file.
 * Saves the relevant game information such as the map tiles, interactable locations,
 * player/enemy positions and time remaining.
 *
 * @author Joey Manuguid 300663583
 */
public class GameSaver {

	/**
	 * Made private so new GameSavers aren't made.
	 */
	private GameSaver() {}

	/**
	 * Gets the entire game board and goes through each cell, writing each tile
	 * into a JSON file and saving it into the levels folder
	 *
	 * @param fileName The file that the game information will be saved to.
	 * @return The SaveInfo instance containing all the save data.
	 * @throws IllegalArgumentException When the tile/interactable isn't there when it's supposed to be.
	 * @throws RuntimeException When the program fails to save to a file.
	 */
	public static SaveInfo save(String fileName) {
		// Retrieves current information from the game.
		Tile[][] board = Maze.board();
		String[][] mapTiles = new String[board.length][board[0].length];
		String[][] interactables = new String[board.length][board[0].length];

		String infoText = ((InfoTile)Arrays.stream(board)
			.flatMap(Arrays::stream)
			.filter(t -> t instanceof InfoTile)
			.findFirst().orElseThrow(IllegalArgumentException::new)).text();

		long enemySeed = 0;
		boolean enemyPresent = Arrays.stream(board)
			.flatMap(Arrays::stream)
			.map(Tile::interactable)
			.anyMatch(i -> i instanceof Enemy);

		if (enemyPresent) {
			enemySeed = ((Enemy) Arrays.stream(board)
				.flatMap(Arrays::stream)
				.map(Tile::interactable)
				.filter(i -> i instanceof Enemy)
				.findFirst().orElseThrow(IllegalArgumentException::new)).seed();
		}


		// Puts each tiles codename in mapTiles[][], and its interactable in interactables[][].
		for (int row = 0; row < board.length; row++) {
			for (int col = 0; col < board[row].length; col++) {
				mapTiles[row][col] = board[row][col].toString().equals("v") ? "" : board[row][col].toString();
				interactables[row][col] = board[row][col].interactable().toString().equals("v") ? ""
					: board[row][col].interactable().toString();
			}
		}

		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		String timeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
		String filePath = "src/main/resources/levels/saves/" + fileName + "_" + timeStamp + ".json";

		List<String> keys = Maze.player().keys().stream().map(c -> c.toString().charAt(0) + "k").toList();
		SaveInfo info = new SaveInfo(mapTiles, interactables, keys, infoText, enemySeed, timeStamp);

		// Writes the SaveInfo object into a JSON file.
		try {
			File file = new File(filePath);
			if (file.isDirectory()) throw new IOException("Chosen file is a directory");
			FileWriter toFile = new FileWriter(filePath, false);
			gson.toJson(info, toFile);
			toFile.flush();
		} catch (IOException e) {
			throw new RuntimeException("Failed to write to file");
		}
		return info;
	}
}
