package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;

/**
 * Main class to launch the application.
 *
 * @author Damon Sue, 300666842
 */
class Main {

    /**
     * Main method to start the application.
     *
     * @param args unused arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(AppWindow::new);
    }
}