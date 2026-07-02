package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;

/**
 * Overlay displayed when a level is completed, providing options to proceed to the next level or restart.
 *
 * @author Damon Sue, 300666842
 */
public class LevelCompletedOverlay extends GameOutcomeOverlay {

    /**
     * Constructor to create the level completed overlay.
     *
     * @param window the application window
     */
    public LevelCompletedOverlay(AppWindow window) {
        super(window);
    }

    @Override
    protected String getTitleText() {
        return "Level Completed!";
    }

    @Override
    protected Color getTitleColour() {
        return Color.GREEN;
    }

    @Override
    protected JPanel createCustomButtons() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        GameButton nextLevelButton = new GameButton("Next Level", w -> w.startLevel(w.getLevel() + 1),
                window, 300, 50, Component.CENTER_ALIGNMENT, SwingConstants.CENTER);

        GameButton restartButton = new GameButton("Restart Level", w -> w.startLevel(w.getLevel()),
                window, 300, 50, Component.CENTER_ALIGNMENT, SwingConstants.CENTER);

        if (window.getLevel() >= AppWindow.MAX_LEVEL) {
            nextLevelButton.setEnabled(false);
            nextLevelButton.setText("No More Levels");
        }

        buttonPanel.add(nextLevelButton);
        buttonPanel.add(Box.createVerticalStrut(20));
        buttonPanel.add(restartButton);
        return buttonPanel;
    }
}
