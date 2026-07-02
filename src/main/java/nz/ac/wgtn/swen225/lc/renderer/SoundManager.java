package nz.ac.wgtn.swen225.lc.renderer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * SoundManager is responsible for playing sounds.
 * It preloads all available sound files and provides methods to play, stop, and
 * loop sounds by their key name. In addition, it includes a priority-based
 * queueing system to ensure that only the most important sound effect plays
 * during each game update cycle.
 *
 * @author Samuel Collinson 300664167
 */
public class SoundManager {
    // Map of sound name to a Supplier of Sound objects.
    private static final Map<String, Supplier<? extends Sound>> sounds = new HashMap<>();
    // Singleton instances of the sounds.
    private static final Sound lm = new Sound("src/main/resources/assets/sounds/lobby_music.wav");
    private static final Sound gm = new Sound("src/main/resources/assets/sounds/game_music.wav");
    private static final Sound es = new Sound("src/main/resources/assets/sounds/enemy_sound.wav");

    // Map of sound name to its priority.
    private static final Map<String, Integer> soundPriorities = new HashMap<>();
    // Sound priority constants.
    private static final int PRIORITY_LOW = 0;
    private static final int PRIORITY_MEDIUM = 1;
    private static final int PRIORITY_HIGH = 2;
    /**
     * Queued sound to be played.
     */
    public static String queuedSound = null;
    /**
     * Queued sound priority.
     */
    public static int queuedPriority = 0;

    // Static block to initialise the map of sounds and their priorities.
    static {
        // initialise the sound map
        sounds.put("lobby_music", () -> lm);
        sounds.put("game_music", () -> gm);
        sounds.put("game_over", () -> new Sound("src/main/resources/assets/sounds/game_over.wav"));
        sounds.put("info_sound", () -> new Sound("src/main/resources/assets/sounds/info_sound.wav"));
        sounds.put("key_pickup", () -> new Sound("src/main/resources/assets/sounds/key_pickup.wav"));
        sounds.put("level_complete", () -> new Sound("src/main/resources/assets/sounds/level_complete.wav"));
        sounds.put("player_step", () -> new Sound("src/main/resources/assets/sounds/player_step.wav"));
        sounds.put("treasure_pickup", () -> new Sound("src/main/resources/assets/sounds/treasure_pickup.wav"));
        sounds.put("unlock_door", () -> new Sound("src/main/resources/assets/sounds/unlock_door.wav"));
        sounds.put("unlock_lock", () -> new Sound("src/main/resources/assets/sounds/unlock_lock.wav"));
        sounds.put("button", () -> new Sound("src/main/resources/assets/sounds/button.wav"));
        sounds.put("button2", () -> new Sound("src/main/resources/assets/sounds/button2.wav"));
        sounds.put("freezing", ()-> new Sound("src/main/resources/assets/sounds/freezing.wav"));
        sounds.put("ice_cracking", ()-> new Sound("src/main/resources/assets/sounds/ice_cracking.wav"));
        sounds.put("enemy_sound", () -> es);
        // initialise the sound priorities
        soundPriorities.put("lobby_music", PRIORITY_LOW);
        soundPriorities.put("game_music", PRIORITY_LOW);
        soundPriorities.put("player_step", PRIORITY_LOW);
        soundPriorities.put("treasure_pickup", PRIORITY_MEDIUM);
        soundPriorities.put("key_pickup", PRIORITY_MEDIUM);
        soundPriorities.put("info_sound", PRIORITY_MEDIUM);
        soundPriorities.put("unlock_door", PRIORITY_MEDIUM);
        soundPriorities.put("level_complete", PRIORITY_MEDIUM);
        soundPriorities.put("game_over", PRIORITY_MEDIUM);
        soundPriorities.put("button", PRIORITY_MEDIUM);
        soundPriorities.put("button2", PRIORITY_MEDIUM);
        soundPriorities.put("freezing", PRIORITY_MEDIUM);
        soundPriorities.put("ice_cracking", PRIORITY_MEDIUM);
        soundPriorities.put("unlock_lock", PRIORITY_HIGH);
    }

    /**
     * Default constructor for SoundManager.
     */
    private SoundManager() {}

    /**
     * Queues a sound to be played based on its priority.
     * @param soundKey The name of the sound to queue.
     */
    public static void queueSound(String soundKey){
        int priority = soundPriorities.getOrDefault(soundKey, PRIORITY_LOW);
        if(priority > queuedPriority || queuedSound == null){
            queuedSound = soundKey;
            queuedPriority = priority;
        }
    }

    /**
     * Plays the queued sound if there is one.
     */
    public static void playQueuedSound(){
        if(queuedSound != null){
            play(queuedSound);
            queuedSound = null;
            queuedPriority = 0;
        }
    }

    /**
     * Plays the sound with the given key.
     * @param soundKey The name of the sound to play.
     */
    public static void play(String soundKey) {
        sounds.get(soundKey).get().playSound();
    }

    /**
     * Stops the sound with the given key.
     * @param soundKey The name of the sound to stop.
     */
    public static void stop(String soundKey) {
        sounds.get(soundKey).get().stopSound();
    }

    /**
     * Loops the sound with the given key.
     * @param soundKey The name of the sound to loop.
     */
    public static void loop(String soundKey) {
        sounds.get(soundKey).get().loopSound();
    }
}
