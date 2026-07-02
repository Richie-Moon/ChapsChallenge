package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;

/**
 * Overlay displayed when the player loses a level, providing options to retry.
 *
 * @author Damon Sue, 300666842
 */
public class LevelLostOverlay extends GameOutcomeOverlay {

    /**
     * Constructs a LevelLostOverlay with the specified application window.
     *
     * @param window the application window
     */
    public LevelLostOverlay(AppWindow window) {
        super(window);
    }

    @Override
    protected String getTitleText() {
        return "Level Lost!";
    }

    @Override
    protected Color getTitleColour() {
        return Color.RED;
    }

    @Override
    protected JPanel createCustomButtons() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        GameButton retryButton = new GameButton("Retry Level", w -> w.startLevel(w.getLevel()),
                window, 300, 50, Component.CENTER_ALIGNMENT, SwingConstants.CENTER);

        buttonPanel.add(retryButton);
        return buttonPanel;
    }

}
