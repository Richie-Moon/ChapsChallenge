package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;

/**
 * Abstract overlay for game outcomes such as winning or losing.
 * Provides a common layout and structure for specific outcome overlays.
 *
 * @author Damon Sue, 300666842
 */
public abstract class GameOutcomeOverlay extends PauseOverlay {

    /**
     * Create the overlay for game outcomes.
     *
     * @param window the application window
     */
    public GameOutcomeOverlay(AppWindow window) {
        super(window);
        setUp();
    }

    /**
     * Set up the overlay layout and components.
     */
    public void setUp() {
        removeAll();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(Box.createVerticalStrut(150));
        add(createHeader());
        add(Box.createVerticalStrut(20));
        add(createButtons());
    }

    /**
     * Create the header panel with title.
     *
     * @return the header panel
     */
    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));

        String titleText = getTitleText();
        JLabel title = new JLabel(titleText);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(Futura.SIZE_32.bold());
        title.setForeground(getTitleColour());

        header.add(title);

        return header;
    }

    /**
     * Create the button panel with custom buttons and main menu button.
     *
     * @return the button panel
     */
    private JPanel createButtons() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        GameButton mainMenuButton = new GameButton("Main Menu", w -> w.setScreen(Screen.MAIN_MENU),
                window, 300, 50, Component.CENTER_ALIGNMENT, SwingConstants.CENTER);

        buttonPanel.add(createCustomButtons());
        buttonPanel.add(Box.createVerticalStrut(20));
        buttonPanel.add(mainMenuButton);

        return buttonPanel;
    }

    /**
     * Get the title text for the overlay.
     *
     * @return the title text
     */
    protected abstract String getTitleText();

    /**
     * Get the title colour for the overlay.
     *
     * @return the title colour
     */
    protected abstract Color getTitleColour();

    /**
     * Create custom buttons for the overlay.
     *
     * @return the panel containing custom buttons
     */
    protected abstract JPanel createCustomButtons();
}
