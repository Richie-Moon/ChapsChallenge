package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;

/**
 * A JPanel that displays a background image for {@link AppWindow}
 *
 * @author Damon Sue, 300666842
 */
public class BackgroundPanel extends JPanel {

    private final Image image = new ImageIcon("src/main/resources/assets/images/background.png").getImage();

    /**
     * Creates a new BackgroundPanel with a BorderLayout.
     */
    public BackgroundPanel() {
        setLayout(new BorderLayout());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(image, 0, 0, getWidth(), getHeight(), this);

        // Apply dark overlay
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setColor(new Color(0, 0, 0, 75));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        g2d.dispose();
    }
}

