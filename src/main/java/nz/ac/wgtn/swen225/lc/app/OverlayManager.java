package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;

/**
 * Manager for creating and caching overlay panels.
 *
 * @author Damon Sue, 300666842
 */
public class OverlayManager {

    private final AppWindow window;
    private final BackgroundPanel background;
    private JPanel currentOverlay = null;

    /**
     * Enum of available overlays with their factory methods.
     */
    public enum Overlay {

        /**
         * Overlay to appear when the game is paused.
         */
        PAUSE(PauseOverlay::new),

        /**
         * Overlay to appear for help/instructions.
         */
        HELP(HelpOverlay::new),

        /**
         * Overlay to appear when a level is completed successfully.
         */
        LEVEL_WON(LevelCompletedOverlay::new),

        /**
         * Overlay to appear when a level is failed.
         */
        LEVEL_LOST(LevelLostOverlay::new);

        private final PanelFactory factory;
        private JPanel cachedOverlay = null;

        /**
         * Factory interface for creating overlay panels.
         *
         * @param factory The factory method to create the overlay panel.
         */
        Overlay(PanelFactory factory) {
            this.factory = factory;
        }

        /**
         * Factory method interface for creating overlay panels.
         *
         * @param window The application window.
         * @return The created overlay panel.
         */
        public JPanel get(AppWindow window) {
            if (cachedOverlay == null) {
                cachedOverlay = factory.create(window);
                cachedOverlay.setOpaque(false);
            }

            if (cachedOverlay instanceof GameOutcomeOverlay overlayPanel) {
                overlayPanel.setUp();
            }
            return cachedOverlay;
        }
    }

    /**
     * Create a new overlay manager for the given application window and background panel.
     *
     * @param window     The application window.
     * @param background The background panel.
     */
    public OverlayManager(AppWindow window, BackgroundPanel background) {
        this.window = window;
        this.background = background;
    }

    /**
     * Show the specified overlay panel.
     *
     * @param overlay The overlay to show.
     */
    public void show(Overlay overlay) {
        if (currentOverlay != null) {
            hide();
        }

        currentOverlay = overlay.get(window);

        background.add(currentOverlay, BorderLayout.CENTER);
        currentOverlay.setVisible(true);
        background.setComponentZOrder(currentOverlay, 0);
        background.requestFocusInWindow();
        background.revalidate();
        background.repaint();
    }

    /**
     * Hide the currently shown overlay panel.
     */
    public void hide() {
        if (currentOverlay == null) {
            return;
        }

        background.remove(currentOverlay);
        currentOverlay.setVisible(false);
        background.revalidate();
        background.repaint();

        currentOverlay = null;
    }

    /**
     * Check if an overlay is currently visible.
     *
     * @return True if an overlay is visible, false otherwise.
     */
    public boolean isVisible() {
        return currentOverlay != null;
    }

    /**
     * Check if the currently shown overlay is a level end overlay (either level won or level lost).
     *
     * @return True if the current overlay is a level end overlay, false otherwise.
     */
    public boolean isLevelEndOverlay() {
        return currentOverlay == Overlay.LEVEL_WON.get(window) || currentOverlay == Overlay.LEVEL_LOST.get(window);
    }
}
