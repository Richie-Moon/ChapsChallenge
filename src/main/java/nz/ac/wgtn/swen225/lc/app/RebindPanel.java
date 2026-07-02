package nz.ac.wgtn.swen225.lc.app;


import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.*;
import java.util.List;

/**
 * <p>Menu for rebinding keys.</p>
 * <p>The movement keys can be rebound, but the fixed keys cannot.</p>
 *
 * @author Damon Sue, 300666842
 */
public class RebindPanel extends JPanel {

    private final Set<Integer> usedKeys = new HashSet<>();
    private final List<GameButton> buttons = new ArrayList<>();

    /**
     * Create the rebind panel.
     *
     * @param window The application window.
     */
    public RebindPanel(AppWindow window) {
        setLayout(new BorderLayout());

        // Track used keys to prevent duplicates
        KeyBind.movementBinds().forEach(kb -> usedKeys.add(kb.get().getKeyCode()));

        JPanel rebindPanel = new JPanel();
        rebindPanel.setLayout(new BoxLayout(rebindPanel, BoxLayout.Y_AXIS));
        rebindPanel.setOpaque(false);
        rebindPanel.setBorder(new EmptyBorder(80, 80, 80, 80));
        rebindPanel.add(Box.createVerticalStrut(80));

        JLabel movementLabel = new JLabel("Movement Keys");
        movementLabel.setFont(Futura.SIZE_20.bold());
        movementLabel.setForeground(GameButton.COLOUR);
        rebindPanel.add(movementLabel);

        // Add the rebindable movement keys
        KeyBind.movementBinds().forEach(kb -> {
            rebindPanel.add(createRebind(kb));
            rebindPanel.add(Box.createVerticalStrut(10));
        });

        JLabel fixedLabel = new JLabel("Shortcut Keys (Fixed)");
        fixedLabel.setFont(Futura.SIZE_20.bold());
        fixedLabel.setForeground(GameButton.COLOUR);
        rebindPanel.add(fixedLabel);
        rebindPanel.add(Box.createVerticalStrut(10));

        // Add the fixed keys that cannot be rebound
        KeyBind.fixedBinds().forEach(kb -> {
            rebindPanel.add(createFixed(kb));
            rebindPanel.add(Box.createVerticalStrut(5));
        });

        rebindPanel.add(Box.createVerticalStrut(20));
        rebindPanel.add(new GameButton("Back", e -> window.setScreen(Screen.MAIN_MENU),
                300, 30, Component.LEFT_ALIGNMENT, SwingConstants.LEFT));

        add(rebindPanel, BorderLayout.WEST);
    }

    /**
     * Create a row for rebinding a key.
     *
     * @param kb The keybind to rebind.
     * @return The panel row.
     */
    public JPanel createRebind(KeyBind kb) {
        // panel to hold everything
        JPanel kbRow = new JPanel();
        kbRow.setLayout(new BoxLayout(kbRow, BoxLayout.Y_AXIS));
        kbRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        kbRow.setMaximumSize(new Dimension(350, 40));
        kbRow.setOpaque(false);

        // panel to hold label and button
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.X_AXIS));
        inner.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.setOpaque(false);

        JLabel label = new JLabel(kb + ": ");
        label.setPreferredSize(new Dimension(125, 30));
        label.setMaximumSize(new Dimension(125, 30));
        label.setMinimumSize(new Dimension(125, 30));
        label.setFont(Futura.SIZE_12.bold());
        label.setForeground(GameButton.COLOUR);

        GameButton button = new GameButton(KeyEvent.getKeyText(kb.get().getKeyCode()), e -> {
        },
                200, 30, Component.LEFT_ALIGNMENT, SwingConstants.LEFT);

        // Error label for invalid or duplicate keys, hidden by default
        JLabel errorLabel = new JLabel("");
        errorLabel.setPreferredSize(new Dimension(250, 15));
        errorLabel.setMaximumSize(new Dimension(250, 15));
        errorLabel.setMinimumSize(new Dimension(250, 15));
        errorLabel.setFont(Futura.SIZE_12.font());
        errorLabel.setForeground(Color.RED);

        button.addActionListener(e -> {
            button.setText("Press a key...");
            errorLabel.setText("");

            // Remove all existing key listeners to prevent stacking
            Arrays.stream(button.getKeyListeners()).forEach(button::removeKeyListener);
            disableOtherButtons(button);

            button.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    int keyCode = e.getKeyCode();
                    char keyChar = e.getKeyChar();

                    if (!isValidKey(keyCode, keyChar)) {
                        errorLabel.setText("Must be A-Z or 0-9 or Arrow Key");
                    } else if (usedKeys.contains(e.getKeyCode())) {
                        errorLabel.setText("Key already in use");
                    } else {
                        usedKeys.remove(kb.get().getKeyCode());
                        usedKeys.add(e.getKeyCode());
                        errorLabel.setText("");
                        kb.set(KeyStroke.getKeyStroke(e.getKeyCode(), 0));
                    }

                    button.setText(KeyEvent.getKeyText(kb.get().getKeyCode()));
                    enableButtons();
                }
            });
        });

        buttons.add(button);
        inner.add(label);
        inner.add(Box.createHorizontalStrut(10));
        inner.add(button);
        inner.add(Box.createHorizontalGlue());

        kbRow.add(inner);
        kbRow.add(errorLabel);

        return kbRow;
    }

    /**
     * Disable all buttons except the active one.
     *
     * @param active The button to keep enabled.
     */
    private void disableOtherButtons(GameButton active) {
        buttons.forEach(b -> b.setEnabled(b == active));
    }

    /**
     * Re-enable all buttons.
     */
    private void enableButtons() {
        buttons.forEach(b -> b.setEnabled(true));
    }

    /**
     * Check if a key is valid for rebinding, i.e. alphanumeric or arrow keys.
     *
     * @param keyCode The key code.
     * @param keyChar The key character.
     * @return True if valid, false otherwise.
     */
    private boolean isValidKey(int keyCode, char keyChar) {
        return Character.isLetterOrDigit(keyChar) || keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_DOWN ||
                keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_RIGHT;
    }

    /**
     * Create a row for a fixed keybind that cannot be changed.
     *
     * @param kb The keybind.
     * @return The panel row.
     */
    private JPanel createFixed(KeyBind kb) {
        JPanel kbRow = new JPanel();
        kbRow.setLayout(new BoxLayout(kbRow, BoxLayout.X_AXIS));
        kbRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        kbRow.setOpaque(false);

        JLabel key = new JLabel(kb + ":");
        key.setFont(Futura.SIZE_12.bold());
        key.setForeground(GameButton.COLOUR);
        key.setPreferredSize(new Dimension(125, 10));
        key.setMaximumSize(new Dimension(125, 10));
        key.setMinimumSize(new Dimension(125, 10));

        // Show the key without the "pressed " section
        JLabel bind = new JLabel(kb.get().toString().replace("pressed ", ""));
        bind.setFont(Futura.SIZE_12.bold());
        bind.setForeground(GameButton.COLOUR);

        kbRow.add(key);
        kbRow.add(bind);
        kbRow.add(Box.createHorizontalGlue());
        return kbRow;
    }
}
