package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;

/**
 * Overlay panel displayed when the help screen is activated.
 *
 * @author Damon Sue, 300666842
 */
public class HelpOverlay extends PauseOverlay {

    /**
     * Create a new help overlay for the given application window.
     *
     * @param window The application window.
     */
    public HelpOverlay(AppWindow window) {
        super(window);

        removeAll();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(createHeader());
        add(Box.createVerticalStrut(20));
        add(createHelpText());
        add(Box.createVerticalStrut(40));
        add(createCloseButton());
        add(Box.createVerticalStrut(20));
    }

    /**
     * Create the header panel with title.
     * @return The header panel.
     */
    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));

        JLabel title = new JLabel("Game Rules");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(Futura.SIZE_32.bold());
        title.setForeground(GameButton.COLOUR);

        header.add(title);

        return header;
    }

    /**
     * Create the help text area.
     * @return The help text area.
     */
    private JScrollPane createHelpText() {
        String helpText = """
    <html>
    <body style='font-family: Arial; color: white; padding: 20px; text-align: center; line-height: 1.6; max-width: 800px; margin: 0 auto;'>
    
    <h3 style='color: #FFD700; margin-top: 25px;'>Objective</h3>
    <p>Navigate through the maze, collect all treasures, and reach the exit before the timer runs out.</p>

    <h3 style='color: #FFD700; margin-top: 25px;'>Game Elements</h3>
    <p><b>Chap:</b> The astronaut you control through the maze<br>
    <b>Treasures:</b> Collectibles scattered throughout the level. All must be gathered to progress<br>
    <b>Key Cards:</b> Available in red, blue, and green. Each opens the corresponding coloured door<br>
    <b>Locked Doors:</b> Colour-coded barriers. Walking into one with the matching key card opens it permanently<br>
    <b>Exit Lock:</b> A barrier blocking access to the exit. Becomes passable once all treasures are collected<br>
    <b>Exit:</b> The goal tile. Reaching it completes the current level<br>
    <b>Enemies:</b> Moving entities that patrol the maze. Contact with an enemy results in death<br>
    <b>Holes:</b> Falling into a hole results in instant death<br>
    <b>Ice Tiles:</b> Stepping on ice freezes Chap in place for 3 seconds, preventing any movement<br>
    <b>Walls:</b> Solid obstacles that cannot be passed through<br>
    <b>Info Tiles:</b> Standing on these tiles displays helpful information about the level<br>
    <b>Free Tiles:</b> Standard floor tiles that can be walked on safely</p>

    <h3 style='color: #FFD700; margin-top: 25px;'>Gameplay</h3>
    <p>Use the arrow keys to move Chap through the maze. Walking over a key card automatically picks it up and adds it to your inventory. You can hold multiple key cards at once.<br><br>
    
    When you walk into a locked door, if you have the matching coloured key card, the door opens immediately. Doors stay open once unlocked.<br><br>
    
    The primary objective is collecting every treasure in the level. The exit lock remains impassable until all treasures have been collected. Once you have them all, the exit lock opens and you can proceed to the exit tile to complete the level.<br><br>
    
    Each level has a countdown timer visible on screen. If the timer reaches zero before you reach the exit, the level restarts from the beginning.</p>

    <h3 style='color: #FFD700; margin-top: 25px;'>Hazards</h3>
    <p><b>Enemies:</b> Any contact results  in death. Avoid at all costs, make sure to move quickly to avoid them<br><br>
    
    <b>Holes:</b> Instant death. Avoid at all costs, be careful when moving quickly or evading enemies.<br><br>
    
    <b>Ice Tiles:</b> Freeze you in place for 3 seconds. This leaves you vulnerable to approaching enemies and wastes precious time.</p>

    <h3 style='color: #FFD700; margin-top: 25px;'>Progression</h3>
    <p>The game contains two levels, each with unique layouts and challenges. Complete both levels to finish the game.</p>
    
    </body>
    </html>
    """;

        JEditorPane helpTextArea = new JEditorPane("text/html", helpText);
        helpTextArea.setEditable(false);
        helpTextArea.setOpaque(false);
        helpTextArea.setForeground(GameButton.COLOUR);
        helpTextArea.setFont(Futura.SIZE_12.font());

        JScrollPane scrollPane = new JScrollPane(helpTextArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setPreferredSize(new Dimension(850, 400));
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        return scrollPane;
    }

    /**
     * Create the close button to hide the help overlay.
     * @return The close button.
     */
    private JPanel createCloseButton() {
        JPanel button_panel = new JPanel();
        button_panel.setOpaque(false);
        button_panel.setLayout(new BoxLayout(button_panel, BoxLayout.Y_AXIS));

        GameButton closeButton = new GameButton("Close", AppWindow::hideHelpOverlay, window, 200, 50,
                Component.CENTER_ALIGNMENT, SwingConstants.CENTER);

        button_panel.add(closeButton);

        return button_panel;
    }
}
