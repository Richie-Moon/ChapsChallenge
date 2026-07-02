package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.renderer.ImageUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * A slot selection menu that generates its slots based on files in a specified directory.
 *
 * @author Damon Sue, 300666842
 */
public class FileBasedSlotSelectionMenu extends SlotSelectionMenu {
    private final File directory;

    /**
     * Construct a new file-based slot selection menu.
     *
     * @param window      the application window
     * @param title       the title of the menu
     * @param subtitle    the subtitle of the menu
     * @param onSlotClick the action to perform when a slot is clicked
     * @param directory   the directory to load files from
     */
    public FileBasedSlotSelectionMenu(AppWindow window, String title, String subtitle,
                                      Consumer<SlotData> onSlotClick, File directory) {
        super(window, title, subtitle, generateSlots(directory), onSlotClick);
        this.directory = directory;
    }

    /**
     * Refresh the slots by reloading the files from the directory.
     */
    public void refreshSlots() {
        updateSlotData(generateSlots(directory));
    }

    /**
     * Generate a filename based on the main and sub descriptions.
     *
     * @param mainDesc the main description
     * @param subDesc  the sub description
     * @return the generated filename
     */
    public static String filename(String mainDesc, String subDesc) {
        return mainDesc + "_" + subDesc.replace(" ", "_") + ".json";
    }

    /**
     * Generate slot data from files in the specified directory.
     *
     * @param dir the directory to load files from
     * @return a list of slot data
     */
    public static List<SlotData> generateSlots(File dir) {
        List<SlotData> slots = new ArrayList<>();
        for (File file : Objects.requireNonNull(dir.listFiles())) {
            if (file.getName().contains("test")) continue;
            String[] parts = file.getName().split("_");

            // get the main and sub descriptions from the filename
            slots.add(SlotData.withData(
                    parts[0],
                    parts[1] + " " + parts[2].replace(".json", ""),
                    ImageUtils.icon("background", SlotSelectionMenu.THUMBNAIL_WIDTH, SlotSelectionMenu.THUMBNAIL_HEIGHT).getImage()
            ));
        }
        return slots;
    }

    /**
     * Get the current slots sorted by time.
     *
     * @return the sorted list of slot data
     */
    public List<SlotData> getSortedSlots() {
        return sortSlots(getCurrentSlotData());
    }

    @Override
    protected void deleteSlot(SlotData slotData) {
        if (slotData.isEmpty()) return;

        File fileToDelete = new File(directory, filename(slotData.mainDesc(), slotData.subDesc()));

        if (fileToDelete.exists()) {
            boolean deleted = fileToDelete.delete();
            if (!deleted) {
                System.err.println("Failed to delete file: " + fileToDelete.getName());
            }
        }
    }

    @Override
    protected List<SlotData> getCurrentSlotData() {
        return generateSlots(directory);
    }
}
