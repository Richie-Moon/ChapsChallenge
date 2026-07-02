package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.renderer.SoundManager;

import java.awt.event.ActionListener;

/**
 * Utility class providing helper methods for the application.
 *
 * @author Damon Sue, 300666842
 */
public class Utility {

    private Utility() {
    }

    /**
     * Wraps an ActionListener to play a specified sound before executing the action.
     *
     * @param action the original ActionListener to wrap
     * @param sound  the sound to play before executing the action
     * @return a new ActionListener that plays the sound and then executes the original action
     */
    public static ActionListener actionWithSound(ActionListener action, String sound) {
        return e -> {
            SoundManager.play(sound);
            action.actionPerformed(e);
        };
    }


}
