package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

/**
 * Custom JButton for the game with specific styling and hover effects.
 * The button has a gold border and rounded corners. When hovered over, it displays a semi-transparent gold background.
 *
 * @author Damon Sue, 300666842
 */
public class GameButton extends JButton {

    /**
     * The primary color for the button (gold).
     */
    public static final Color COLOUR = new Color(255, 215, 0);

    /**
     * The hover color for the button (semi-transparent gold).
     */
    public static final Color COLOUR_HOVER = new Color(255, 215, 0, 100);
    private boolean showBorderAlways = true;

    /**
     * Creates a new GameButton with specified text, action listener, dimensions, and alignment.
     *
     * @param text                the text to display on the button
     * @param actionListener      the action listener to handle button clicks
     * @param width               the width of the button
     * @param height              the height of the button
     * @param componentAlignmentX the button's alignment along the x-axis (Component.LEFT_ALIGNMENT, Component.CENTER_ALIGNMENT, Component.RIGHT_ALIGNMENT)
     * @param horizontalAlignment the horizontal alignment of the button's text (SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.RIGHT)
     */
    public GameButton(String text, ActionListener actionListener, int width, int height, float componentAlignmentX, int horizontalAlignment) {
        super(text);
        configureButton(width, height, componentAlignmentX, horizontalAlignment);
        addActionListener(Utility.actionWithSound(actionListener, "button2"));
    }

    /**
     * <P>Creates a new GameButton with specified text, action, argument, dimensions, and alignment.</P>
     * <P>The action is a Consumer that takes an argument of type T. When the button is clicked, the action is performed with the provided argument.</P>
     *
     * @param text                the text to display on the button
     * @param action              the action to perform when the button is clicked
     * @param arg                 the argument to pass to the action when the button is clicked
     * @param width               the width of the button
     * @param height              the height of the button
     * @param componentAlignmentX the button's alignment along the x-axis (Component.LEFT_ALIGNMENT, Component.CENTER_ALIGNMENT, Component.RIGHT_ALIGNMENT)
     * @param horizontalAlignment the horizontal alignment of the button's text (SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.RIGHT)
     * @param <T>                 the type of the argument to pass to the action
     */
    public <T> GameButton(String text, Consumer<T> action, T arg, int width, int height, float componentAlignmentX, int horizontalAlignment) {
        super(text);
        configureButton(width, height, componentAlignmentX, horizontalAlignment);
        addActionListener(Utility.actionWithSound(e -> action.accept(arg), "button2"));
    }

    /**
     * Configures the button's appearance and behavior.
     *
     * @param width               the width of the button
     * @param height              the height of the button
     * @param componentAlignmentX the button's alignment along the x-axis (Component.LEFT_ALIGNMENT, Component.CENTER_ALIGNMENT, Component.RIGHT_ALIGNMENT)
     * @param horizontalAlignment the horizontal alignment of the button's text (SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.RIGHT)
     */
    private void configureButton(int width, int height, float componentAlignmentX, int horizontalAlignment) {
        setForeground(COLOUR);
        setFont(Futura.SIZE_16.bold());
        setPreferredSize(new Dimension(width, height));
        setMaximumSize(new Dimension(width, height));
        setMinimumSize(new Dimension(width, height));
        setAlignmentX(componentAlignmentX);
        setHorizontalAlignment(horizontalAlignment);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setRolloverEnabled(true);
    }

    /**
     * Sets whether the border should always be shown, even when not hovered.
     *
     * @param showBorderAlways true to always show the border, false to only show on hover (default true)
     */
    public void setShowBorderAlways(boolean showBorderAlways) {
        this.showBorderAlways = showBorderAlways;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        boolean isHovered = getModel().isRollover();

        // Fill background if hovered
        if (isHovered) {
            g2d.setColor(COLOUR_HOVER);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        }

        if (showBorderAlways || isHovered) {
            // Draw border around button
            g2d.setColor(COLOUR);
            g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        }

        g2d.dispose();
        super.paintComponent(g);
    }
}
