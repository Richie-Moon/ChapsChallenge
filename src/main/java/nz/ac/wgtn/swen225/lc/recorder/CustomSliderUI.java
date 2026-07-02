package nz.ac.wgtn.swen225.lc.recorder;

import nz.ac.wgtn.swen225.lc.app.GameButton;

import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;

/**
 * Custom slider UI that matches the gold theme of the application.
 *
 * @author Jacob Purdue 300664166
 */
class CustomSliderUI extends BasicSliderUI {
    private boolean isDragging = false;
    private final Rectangle previousThumbRect = new Rectangle();

    /**
     * Constructs a {@code BasicSliderUI}.
     *
     * @param b a slider
     */
    public CustomSliderUI(JSlider b) {
        super(b);
    }

    @Override
    protected TrackListener createTrackListener(JSlider slider) {
        return new TrackListener() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                // Don't handle mouse events if slider is disabled
                if (!slider.isEnabled()) {
                    return;
                }
                // Check if click is on thumb - if so, start dragging
                if (thumbRect.contains(e.getPoint())) {
                    isDragging = true;
                    previousThumbRect.setBounds(thumbRect);
                    super.mousePressed(e);
                } else {
                    // Since mousePressed is being overridden, the logic for clicking anywhere on the track is removed.
                    // Hence, it needs to be re-added here.
                    // Click is on track - jump to position
                    int value;

                    int trackLeft = trackRect.x;
                    int trackRight = trackRect.x + trackRect.width;
                    int clickX = e.getX();

                    double proportion = (double) (clickX - trackLeft) / (trackRight - trackLeft);
                    proportion = Math.max(0.0, Math.min(1.0, proportion));

                    value = (int) (slider.getMinimum() + proportion * (slider.getMaximum() - slider.getMinimum()));

                    slider.setValue(value);
                }
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                if (!slider.isEnabled()) {
                    return;
                }

                isDragging = false;
                super.mouseReleased(e);
                // Full repaint to ensure clean state
                slider.repaint();
            }

            @Override
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (!slider.isEnabled()) {
                    return;
                }

                super.mouseDragged(e);
                if (isDragging) {
                    // Force a full repaint of the slider to avoid visual artifacts
                    slider.repaint();

                    // Update previous position for next iteration
                    previousThumbRect.setBounds(thumbRect);
                }
            }

        };
    }

    @Override
    public void paintTrack(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Rectangle trackBounds = trackRect;
        int trackHeight = 6;
        int trackY = trackBounds.y + (trackBounds.height - trackHeight) / 2;

        // Use different colors for disabled state
        Color trackColor = slider.isEnabled() ? new Color(100, 100, 100) : new Color(60, 60, 60);
        Color progressColor = slider.isEnabled() ? GameButton.COLOUR : GameButton.COLOUR.darker();

        // Draw track background
        g2d.setColor(trackColor);
        g2d.fillRoundRect(trackBounds.x, trackY, trackBounds.width, trackHeight, trackHeight, trackHeight);

        // Draw progress - calculate based on slider value, not thumb position
        if (slider.getMaximum() > slider.getMinimum()) {
            double progressRatio = (double) (slider.getValue() - slider.getMinimum()) /
                    (slider.getMaximum() - slider.getMinimum());
            int progressWidth = (int) (trackBounds.width * progressRatio);
            if (progressWidth > 0) {
                g2d.setColor(progressColor);
                g2d.fillRoundRect(trackBounds.x, trackY, progressWidth, trackHeight, trackHeight, trackHeight);
            }
        }

        g2d.dispose();
    }

    @Override
    public void paintThumb(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Rectangle thumbBounds = thumbRect;
        int thumbSize = 16;
        int thumbX = thumbBounds.x + (thumbBounds.width - thumbSize) / 2;
        int thumbY = thumbBounds.y + (thumbBounds.height - thumbSize) / 2;

        // Use different colors and opacity for disabled state
        Color thumbColor;
        Color borderColor;

        if (!slider.isEnabled()) {
            thumbColor = GameButton.COLOUR.darker();
            borderColor = GameButton.COLOUR.darker().darker();
        } else {
            thumbColor = isDragging ? GameButton.COLOUR.brighter() : GameButton.COLOUR;
            borderColor = GameButton.COLOUR.darker();
        }

        // Draw thumb shadow for depth (only if enabled)
        if (slider.isEnabled()) {
            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.fillOval(thumbX + 1, thumbY + 1, thumbSize, thumbSize);
        }

        // Draw thumb
        g2d.setColor(thumbColor);
        g2d.fillOval(thumbX, thumbY, thumbSize, thumbSize);

        // Draw thumb border
        g2d.setColor(borderColor);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(thumbX, thumbY, thumbSize, thumbSize);

        g2d.dispose();
    }

    @Override
    public void paintFocus(Graphics g) {
        // Don't paint focus
    }

    @Override
    protected void calculateThumbLocation() {
        super.calculateThumbLocation();
        // Ensure thumb stays within bounds
        if (thumbRect.x < trackRect.x) {
            thumbRect.x = trackRect.x;
        }
        if (thumbRect.x + thumbRect.width > trackRect.x + trackRect.width) {
            thumbRect.x = trackRect.x + trackRect.width - thumbRect.width;
        }
    }
}