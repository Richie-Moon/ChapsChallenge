package nz.ac.wgtn.swen225.lc.recorder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * Test class for the CustomSliderUI.
 */
public class CustomSliderUITest {

    private JSlider slider;
    private CustomSliderUI customUI;
    private Graphics2D graphics;

    @BeforeEach
    void setUp() {
        slider = new JSlider(0, 100, 50);
        customUI = new CustomSliderUI(slider);
        slider.setUI(customUI);

        // Create a test image and graphics context for painting tests
        BufferedImage testImage = new BufferedImage(200, 50, BufferedImage.TYPE_INT_ARGB);
        graphics = testImage.createGraphics();

        slider.setSize(200, 50);
        slider.setBounds(0, 0, 200, 50);
    }

    @Test
    @DisplayName("Test CustomSliderUI initialization")
    public void testInitialization() {
        assertNotNull(customUI, "CustomSliderUI should be initialized");
        assertEquals(customUI, slider.getUI(), "Slider should use custom UI");
    }

    @Test
    @DisplayName("Test painting methods")
    public void testPaintingMethods() {
        slider.doLayout();
        assertDoesNotThrow(() -> customUI.paintTrack(graphics), "paintTrack should not throw");
        assertDoesNotThrow(() -> customUI.paintThumb(graphics), "paintThumb should not throw");
        assertDoesNotThrow(() -> customUI.paintFocus(graphics), "paintFocus should not throw");
    }

    @Test
    @DisplayName("Test painting with disabled slider")
    public void testPaintingWithDisabledSlider() {
        slider.setEnabled(false);
        slider.doLayout();

        assertDoesNotThrow(() -> customUI.paintTrack(graphics), "Should paint disabled slider");
        assertDoesNotThrow(() -> customUI.paintThumb(graphics), "Should paint disabled thumb");
    }

    @Test
    @DisplayName("Test track listener creation")
    public void testCreateTrackListener() {
        assertNotNull(customUI.createTrackListener(slider), "Should create track listener");
    }

    @Test
    @DisplayName("Test basic mouse events")
    public void testBasicMouseEvents() {
        var trackListener = customUI.createTrackListener(slider);
        slider.doLayout();

        MouseEvent clickEvent = new MouseEvent(slider, MouseEvent.MOUSE_PRESSED,
            System.currentTimeMillis(), 0, 100, 25, 1, false);

        assertDoesNotThrow(() -> trackListener.mousePressed(clickEvent), "Should handle mouse press");
        assertDoesNotThrow(() -> trackListener.mouseReleased(clickEvent), "Should handle mouse release");
    }
}
