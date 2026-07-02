package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;

/**
 * Overlay panel displayed when the game is paused.
 *
 * @author Damon Sue, 300666842
 */
public class PauseOverlay extends JPanel {

    /**
     * The application window.
     */
    protected final AppWindow window;

    /**
     * Create a new pause overlay for the given application window.
     *
     * @param window The application window.
     */
    public PauseOverlay(AppWindow window) {
        this.window = window;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setVisible(false);

        add(createHeader());
        add(Box.createVerticalStrut(40));
        add(createButtons());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setColor(GameButton.COLOUR);
        g2d.setStroke(new BasicStroke(5));
        g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);

        g2d.dispose();
    }

    /**
     * Create the header panel with title and subtitle.
     *
     * @return The header panel.
     */
    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));

        JLabel title = new JLabel("Game Paused");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(Futura.SIZE_32.bold());
        title.setForeground(GameButton.COLOUR);

        JLabel subtitle = new JLabel("Press ESC to Resume");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setFont(Futura.SIZE_16.font());
        subtitle.setForeground(GameButton.COLOUR);

        header.add(title);
        header.add(Box.createVerticalStrut(10));
        header.add(subtitle);

        return header;
    }

    /**
     * Create the button panel with resume, save and exit, and exit without saving buttons.
     *
     * @return The button panel.
     */
    private JPanel createButtons() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        GameButton resumeButton = new GameButton("Resume Game", AppWindow::resumeGame, window, 300, 50,
                Component.CENTER_ALIGNMENT, SwingConstants.CENTER);

        GameButton saveExitButton = new GameButton("Save and Exit", AppWindow::saveAndExit, window, 300, 50,
                Component.CENTER_ALIGNMENT, SwingConstants.CENTER);

        GameButton exitButton = new GameButton("Exit without Saving", w -> {
            w.setScreen(Screen.MAIN_MENU);
        }, window, 300, 50,
                Component.CENTER_ALIGNMENT, SwingConstants.CENTER);

        buttonPanel.add(resumeButton);
        buttonPanel.add(Box.createVerticalStrut(15));
        buttonPanel.add(saveExitButton);
        buttonPanel.add(Box.createVerticalStrut(15));
        buttonPanel.add(exitButton);

        return buttonPanel;
    }
}
