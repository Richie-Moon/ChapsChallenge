package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

/**
 * Utility class for building menus using the builder pattern.
 *
 * @author Damon Sue, 300666842
 */
class Menu {

    /**
     * Create a new MenuBarBuilder instance.
     *
     * @return a new MenuBarBuilder instance
     */
    public static MenuBarBuilder create() {
        return new MenuBarBuilder();
    }

    /**
     * Builder class for creating a JMenuBar with menus and menu items.
     *
     * @author Damon Sue, 300666842
     */
    public static class MenuBarBuilder {
        private final JMenuBar menuBar = new JMenuBar();

        /**
         * Add a menu to the menu bar.
         *
         * @param title    the title of the menu
         * @param consumer a consumer that accepts a MenuBuilder to add items to the menu
         * @return the MenuBarBuilder instance for chaining
         */
        public MenuBarBuilder withMenu(String title, Consumer<MenuBuilder> consumer) {
            MenuBuilder builder = new MenuBuilder(title);
            consumer.accept(builder);
            menuBar.add(builder.build());
            return this;
        }

        /**
         * Build and return the JMenuBar.
         *
         * @return the constructed JMenuBar
         */
        public JMenuBar build() {
            return menuBar;
        }
    }

    /**
     * Builder class for creating a JMenu with menu items.
     *
     * @author Damon Sue, 300666842
     */
    public static class MenuBuilder {
        private final JMenu menu;


        /**
         * Private constructor to initialize the menu with a title.
         *
         * @param title the title of the menu
         */
        private MenuBuilder(String title) {
            menu = new JMenu(title);
        }

        /**
         * Add a menu item to the menu.
         *
         * @param text           the text of the menu item
         * @param actionListener the action listener for the menu item
         * @return the MenuBuilder instance for chaining
         */
        public MenuBuilder addItem(String text, ActionListener actionListener) {
            JMenuItem item = new JMenuItem(text);
            item.addActionListener(actionListener);
            menu.add(item);
            return this;
        }

        /**
         * Add a menu item with a keyboard shortcut to the menu.
         *
         * @param text           the text of the menu item
         * @param actionListener the action listener for the menu item
         * @param kb             the keyboard shortcut for the menu item
         * @return the MenuBuilder instance for chaining
         */
        public MenuBuilder addItem(String text, ActionListener actionListener, KeyBind kb) {
            JMenuItem item = new JMenuItem(text);
            item.addActionListener(actionListener);
            item.setAccelerator(kb.get());

            menu.add(item);
            return this;
        }

        /**
         * Build and return the JMenu.
         *
         * @return the constructed JMenu
         */
        private JMenu build() {
            return menu;
        }
    }
}




