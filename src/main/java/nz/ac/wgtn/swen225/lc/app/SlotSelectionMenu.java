package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.IntStream;

/**
 * A generalised for selecting a save/load/level. There are always 4 slots, which can be empty or filled.
 *
 * @author Damon Sue, 300666842
 */
abstract class SlotSelectionMenu extends JPanel {

    private static final int SLOT_WIDTH = 1000;
    private static final int SLOT_HEIGHT = 100;
    private static final int NUMBER_OF_SLOTS = 4;
    private static final int NUM_PANEL_SIZE = 40;

    /**
     * The width of the thumbnail image in each slot.
     */
    public static final int THUMBNAIL_WIDTH = 140;

    /**
     * The height of the thumbnail image in each slot.
     */
    public static final int THUMBNAIL_HEIGHT = 80;

    private static final int DESCRIPTION_WIDTH = 640;
    private static final int DESCRIPTION_HEIGHT = 80;
    private static final int DELETE_PANEL_WIDTH = 100;
    private static final int DELETE_PANEL_HEIGHT = 80;
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH-mm-ss");


    private final AppWindow window;
    private final String title;
    private final String subtitle;
    private List<SlotData> slotData;
    private final Consumer<SlotData> onSlotClick;

    private final GameButton prevButton;
    private final GameButton mainMenuButton;
    private final GameButton nextButton;
    private int currentPage = 0;
    private int totalPages;
    private final JPanel slotsPanel = new JPanel();
    private final JPanel navigationPanel = new JPanel();

    /**
     * Data for a single slot.
     *
     * @param mainDesc  The main description (e.g. "Level 1 - 8/12 Treasures")
     * @param subDesc   The sub description (e.g. "Saved on 2-10-2025 16:45")
     * @param isEmpty   Whether the slot is empty
     * @param thumbnail A thumbnail image for the slot (can be null)
     * @author Damon Sue
     */
    public record SlotData(String mainDesc, String subDesc, boolean isEmpty, Image thumbnail) {

        /**
         * Create an empty slot data.
         *
         * @return The empty slot data
         */
        public static SlotData empty() {
            return new SlotData("Empty Slot", null, true, null);
        }

        /**
         * Create a slot data with the given data.
         *
         * @param mainDesc  The main description
         * @param subDesc   The sub description (can be null)
         * @param thumbnail A thumbnail image for the slot (can be null)
         * @return The slot data
         */
        public static SlotData withData(String mainDesc, String subDesc, Image thumbnail) {
            return new SlotData(mainDesc, subDesc, false, thumbnail);
        }
    }

    /**
     * Create a new slot selection menu. There are always 4 slots, which can be empty or filled.
     *
     * @param window      The app window
     * @param title       The title of the menu
     * @param subtitle    The subtitle of the menu
     * @param slotData    The data for the 4 slots (can be less than 4, in which case the remaining slots will be empty)
     *                    If more than 4 are provided, only the first 4 will be used.
     * @param onSlotClick Callback when a slot is clicked
     */
    public SlotSelectionMenu(AppWindow window, String title, String subtitle, List<SlotData> slotData, Consumer<SlotData> onSlotClick) {
        this.window = window;
        this.title = title;
        this.subtitle = subtitle;
        this.slotData = sortSlots(slotData);
        this.onSlotClick = onSlotClick;
        this.totalPages = Math.max(1, (int) Math.ceil((double) slotData.size() / NUMBER_OF_SLOTS));
        this.prevButton = new GameButton("Prev", e -> {
            currentPage--;
            refreshSlots();
        }, window, 150, 30, Component.CENTER_ALIGNMENT, SwingConstants.CENTER);
        this.mainMenuButton = new GameButton("Main Menu", w -> w.setScreen(Screen.MAIN_MENU), window, 150, 30, Component.CENTER_ALIGNMENT, SwingConstants.CENTER);
        this.nextButton = new GameButton("Next", e -> {
            currentPage++;
            refreshSlots();
        }, window, 150, 30, Component.CENTER_ALIGNMENT, SwingConstants.CENTER);
        initialise();
        updateNavigationButtons();
    }

    /**
     * Sort slots by timestamp (newest first). Empty slots are always at the end.
     *
     * @param slots The list of slots to sort
     * @return The sorted list of slots
     */
    public List<SlotData> sortSlots(List<SlotData> slots) {
        return slots.stream().sorted(Comparator.comparing(this::timestamp).reversed()).toList();
    }

    /**
     * Get the timestamp of a slot. If the slot is empty or the timestamp is invalid, return LocalDateTime.MIN.
     *
     * @param slot The slot to get the timestamp of
     * @return The timestamp of the slot
     */
    private LocalDateTime timestamp(SlotData slot) {
        if (slot.isEmpty()) {
            return LocalDateTime.MIN;
        }

        String subDesc = slot.subDesc();
        try {
            return LocalDateTime.parse(subDesc, TIMESTAMP_FORMATTER);
        } catch (DateTimeException e) {
            return LocalDateTime.MIN;
        }
    }

    /**
     * Get the data for the current page of slots.
     *
     * @return The list of slot data for the current page
     */
    private List<SlotData> getCurrentPageData() {
        return IntStream.range(0, NUMBER_OF_SLOTS)
                .map(i -> currentPage * NUMBER_OF_SLOTS + i)
                .mapToObj(i -> i < slotData.size() ? slotData.get(i) : SlotData.empty())
                .toList();
    }

    /**
     * Refresh the slots panel to show the current page of slots.
     */
    private void refreshSlots() {
        slotsPanel.removeAll();
        setSlots(getCurrentPageData());
        slotsPanel.revalidate();
        slotsPanel.repaint();
        updateNavigationButtons();
    }

    /**
     * Enable/disable the navigation buttons based on the current page.
     */
    private void updateNavigationButtons() {
        prevButton.setEnabled(currentPage > 0);
        nextButton.setEnabled(currentPage < totalPages - 1);
    }

    /**
     * Set the slots in the slots panel.
     *
     * @param currentPageData The data for the current page of slots
     */
    private void setSlots(List<SlotData> currentPageData) {
        for (int i = 0; i < currentPageData.size(); i++) {
            SlotData sd = currentPageData.get(i);
            int slotNum = currentPage * NUMBER_OF_SLOTS + i + 1;
            slotsPanel.add(createSlotPanel(sd, slotNum));
            slotsPanel.add(Box.createVerticalStrut(10));
        }
        slotsPanel.add(Box.createVerticalStrut(10));
    }

    /**
     * Update the slot data and refresh the display.
     *
     * @param newSlotData The new slot data to display
     */
    public void updateSlotData(List<SlotData> newSlotData) {
        this.slotData = sortSlots(newSlotData);
        this.totalPages = Math.max(1, (int) Math.ceil((double) this.slotData.size() / NUMBER_OF_SLOTS));

        // Ensure current page is within bounds after deletion
        if (currentPage >= totalPages) {
            currentPage = Math.max(0, totalPages - 1);
        }

        refreshSlots();
        updateNavigationButtons();
    }

    /**
     * Initialise the menu components.
     */
    private void initialise() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80));
        setOpaque(false);

        add(createHeader(), BorderLayout.NORTH);
        add(createSlotsPanel(), BorderLayout.CENTER);
        add(createNavigationPanel(), BorderLayout.SOUTH);
    }

    /**
     * Create the header panel with title and subtitle.
     *
     * @return The header panel
     */
    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Futura.SIZE_32.bold());
        titleLabel.setForeground(GameButton.COLOUR);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Futura.SIZE_16.font());
        subtitleLabel.setForeground(GameButton.COLOUR);

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(10));
        header.add(subtitleLabel);
        header.add(Box.createVerticalStrut(20));

        return header;
    }

    /**
     * Create the panel containing the 4 slots.
     *
     * @return The slots panel
     */
    private JPanel createSlotsPanel() {
        slotsPanel.setLayout(new BoxLayout(slotsPanel, BoxLayout.Y_AXIS));
        slotsPanel.setOpaque(false);

        setSlots(getCurrentPageData());
        return slotsPanel;
    }

    /**
     * Create a single slot panel.
     *
     * @param slotData The data for the slot
     * @param slotNum  The slot number (1-4)
     * @return The slot panel
     */
    private JPanel createSlotPanel(SlotData slotData, int slotNum) {
        JPanel slotPanel = new JPanel();
        slotPanel.setLayout(new BoxLayout(slotPanel, BoxLayout.X_AXIS));
        slotPanel.add(Box.createHorizontalStrut(50));
        slotPanel.setPreferredSize(new Dimension(SLOT_WIDTH, SLOT_HEIGHT));
        slotPanel.setOpaque(false);

        // Use a layered pane to allow overlapping components
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(SLOT_WIDTH, SLOT_HEIGHT));

        // Add a numbered circle
        JPanel slotNumPanel = createSlotNumber(slotNum);
        slotNumPanel.setBounds(10, (SLOT_HEIGHT - NUM_PANEL_SIZE) / 2, NUM_PANEL_SIZE, NUM_PANEL_SIZE);
        layeredPane.add(slotNumPanel, JLayeredPane.MODAL_LAYER);

        // Add a thumbnail
        JPanel thumbnailPanel = createThumbnailPanel(slotData);
        thumbnailPanel.setBounds(80, (SLOT_HEIGHT - THUMBNAIL_HEIGHT) / 2, THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT);
        layeredPane.add(thumbnailPanel, JLayeredPane.MODAL_LAYER);

        // Add a main and sub description
        JPanel descriptionPanel = createDescriptionPanel(slotData);
        descriptionPanel.setBounds(240, SLOT_HEIGHT - DESCRIPTION_HEIGHT, DESCRIPTION_WIDTH, DESCRIPTION_HEIGHT);
        layeredPane.add(descriptionPanel, JLayeredPane.MODAL_LAYER);

        // Add a button that covers the entire slot (for clicking)
        GameButton slotButton = new GameButton("",
                e -> onSlotClick.accept(slotData), 800, SLOT_HEIGHT, Component.LEFT_ALIGNMENT, SwingConstants.LEFT);

        if (slotData.isEmpty()) {
            slotButton.setEnabled(false);
        }
        slotButton.setShowBorderAlways(false);

        slotButton.setBounds(0, 0, 900, SLOT_HEIGHT);
        layeredPane.add(slotButton, JLayeredPane.DEFAULT_LAYER);

        // Add a delete button that appears on hover
        JPanel deletePanel = createDeletePanel();
        deletePanel.setBounds(900, (SLOT_HEIGHT - DELETE_PANEL_HEIGHT) / 2, DELETE_PANEL_WIDTH, DELETE_PANEL_HEIGHT);
        deletePanel.setVisible(false);
        layeredPane.add(deletePanel, JLayeredPane.PALETTE_LAYER);

        // Show delete panel on hover if slot is not empty
        slotButton.addMouseListener(new HoverAdapter(deletePanel, slotButton, slotData));
        // Also allow clicking the delete panel itself
        deletePanel.addMouseListener(new HoverAdapter(deletePanel, slotButton, slotData) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!slotData.isEmpty()) {
                    deleteSlot(slotData);
                    // Refresh the current page after deletion
                    updateSlotData(getCurrentSlotData());
                }
            }
        });

        slotPanel.add(layeredPane);

        return slotPanel;
    }

    /**
     * Create a panel with a numbered circle.
     *
     * @param slotNum The slot number (1-4)
     * @return The slot number panel
     */
    private JPanel createSlotNumber(int slotNum) {
        JPanel slotNumPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(GameButton.COLOUR);
                g2d.setFont(Futura.SIZE_16.bold());
                g2d.setStroke(new BasicStroke(2));

                int pad = 2;

                // Draw the numbered circle
                g2d.drawOval(pad, pad, getWidth() - 2 * pad - 1, getHeight() - 2 * pad - 1);

                // Center text using FontMetrics
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth("" + slotNum);
                int textHeight = fm.getAscent();

                int textX = (getWidth() - textWidth) / 2;
                int textY = (getHeight() - textHeight) / 2 + 17 * fm.getAscent() / 20;
                g2d.drawString("" + slotNum, textX, textY);

                g2d.dispose();
            }
        };
        slotNumPanel.setOpaque(false);
        return slotNumPanel;
    }

    /**
     * Create a panel with a thumbnail image.
     *
     * @param slotData The slot data (to get the thumbnail image)
     * @return The thumbnail panel
     */
    private JPanel createThumbnailPanel(SlotData slotData) {
        JPanel thumbnailPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(GameButton.COLOUR);
                g2d.setStroke(new BasicStroke(2));

                int pad = 2;

                // Draw the thumbnail image if it exists
                if (slotData.thumbnail() != null) {
                    g2d.drawImage(slotData.thumbnail(), pad, pad, getWidth() - pad * 2, getHeight() - pad * 2, null);
                }

                // Draw a border around the thumbnail
                g2d.drawRect(pad, pad, getWidth() - pad * 2, getHeight() - pad * 2);

                g2d.dispose();
            }
        };
        thumbnailPanel.setOpaque(false);
        return thumbnailPanel;
    }

    /**
     * Create a panel with the main and sub description.
     *
     * @param slotData The slot data (to get the descriptions)
     * @return The description panel
     */
    private JPanel createDescriptionPanel(SlotData slotData) {
        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setLayout(new BoxLayout(descriptionPanel, BoxLayout.Y_AXIS));
        descriptionPanel.setOpaque(false);

        // Main description
        JLabel mainDescLabel = new JLabel(slotData.mainDesc());
        mainDescLabel.setFont(Futura.SIZE_24.bold());
        mainDescLabel.setForeground(Color.WHITE);

        descriptionPanel.add(mainDescLabel);

        if (slotData.subDesc() != null) {
            JLabel subDescLabel = new JLabel(slotData.subDesc());
            subDescLabel.setFont(Futura.SIZE_12.font());
            subDescLabel.setForeground(GameButton.COLOUR);
            descriptionPanel.add(subDescLabel);
        } else {
            // Add some padding if no sub description
            descriptionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        }

        return descriptionPanel;
    }

    /**
     * Create a delete panel with a cross icon and "DELETE" text.
     *
     * @return The delete panel
     */
    public JPanel createDeletePanel() {
        JPanel deletePanel = new JPanel();
        deletePanel.setLayout(new BoxLayout(deletePanel, BoxLayout.Y_AXIS));
        deletePanel.setOpaque(false);

        // Custom dashed border
        deletePanel.setBorder(new Border() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(GameButton.COLOUR_HOVER);

                // Dashed stroke
                g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[]{5, 5}, 0));

                // Top line
                g2d.drawLine(x, y, x + width, y);

                // Bottom line
                g2d.drawLine(x, y + height - 1, x + width, y + height - 1);
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(5, 0, 0, 0);
            }

            @Override
            public boolean isBorderOpaque() {
                return false;
            }
        });

        // Cross icon
        JLabel deleteLabel = new JLabel("✖");
        deleteLabel.setFont(Futura.SIZE_32.bold());
        deleteLabel.setForeground(GameButton.COLOUR_HOVER);
        deleteLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // DELETE text
        JLabel deleteTextLabel = new JLabel("DELETE");
        deleteTextLabel.setFont(Futura.SIZE_14.bold());
        deleteTextLabel.setForeground(GameButton.COLOUR_HOVER);
        deleteTextLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        deletePanel.add(deleteLabel);
        deletePanel.add(deleteTextLabel);
        return deletePanel;
    }

    private JPanel createNavigationPanel() {
        navigationPanel.setLayout(new BoxLayout(navigationPanel, BoxLayout.X_AXIS));
        navigationPanel.setOpaque(false);

        navigationPanel.add(prevButton);
        navigationPanel.add(Box.createHorizontalStrut(30));
        navigationPanel.add(mainMenuButton);
        navigationPanel.add(Box.createHorizontalGlue());
        navigationPanel.add(nextButton);

        return navigationPanel;
    }

    /**
     * Abstract method for deleting a slot. Subclasses must implement this to handle
     * the actual file deletion based on their specific file storage structure.
     *
     * @param slotData The slot data to delete
     */
    protected abstract void deleteSlot(SlotData slotData);

    /**
     * Abstract method to get current slot data from the subclass.
     * This allows refreshing after deletion without knowing the specific implementation.
     *
     * @return The current list of slot data
     */
    protected abstract List<SlotData> getCurrentSlotData();
}

/**
 * A mouse adapter to show/hide the delete panel on hover.
 *
 * @author Damon Sue, 300666842
 */
class HoverAdapter extends MouseAdapter {
    private final JPanel deletePanel;
    private final GameButton slotButton;
    private final SlotSelectionMenu.SlotData slotData;

    /**
     * Create a new hover adapter.
     *
     * @param deletePanel The delete panel to show/hide
     * @param slotButton  The slot button to set rollover state
     * @param slotData    The slot data (to check if empty)
     */
    public HoverAdapter(JPanel deletePanel, GameButton slotButton, SlotSelectionMenu.SlotData slotData) {
        this.deletePanel = deletePanel;
        this.slotButton = slotButton;
        this.slotData = slotData;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        if (!slotData.isEmpty()) {
            deletePanel.setVisible(true);
            slotButton.getModel().setRollover(true);
        }
    }

    @Override
    public void mouseExited(MouseEvent e) {
        deletePanel.setVisible(false);
        slotButton.getModel().setRollover(false);
    }
}
