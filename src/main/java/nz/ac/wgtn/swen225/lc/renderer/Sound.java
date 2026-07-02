package nz.ac.wgtn.swen225.lc.renderer;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * Class for a Sound effect.
 * Loads the audio file and provides methods to play, stop, and loop the sound.
 *
 * @author Samuel Collinson 300664167
 */
public class Sound {
    // The sound effect clip.
    private Clip clip;

    /**
     * Constructor for Sound.
     * @param filename path to a sound effect file. Must be WAV format.
     */
    public Sound(String filename){
        try{
            // Load the sound effect.
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new File(filename));
            clip = AudioSystem.getClip();
            clip.open(audioInputStream);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Play the sound effect.
     */
    public void playSound(){
        if(clip != null) {
            // Position the clip to the beginning of the sound effect.
            clip.setFramePosition(0);
            clip.start();
        }
    }

    /**
     * Stop the sound effect.
     */
    public void stopSound(){
        // Check if the clip is running before stopping it.
        if(clip != null && clip.isRunning()){
            clip.stop();
        }
    }

    /**
     * Loop the sound effect.
     */
    public void loopSound(){
        if(clip != null) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }
}
