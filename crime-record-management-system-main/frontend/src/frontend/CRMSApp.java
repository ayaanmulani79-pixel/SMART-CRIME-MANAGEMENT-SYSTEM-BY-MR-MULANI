package frontend;

import javax.swing.*;

/**
 * Main entry point for the Crime Record Management System.
 * Launches splash screen → login screen with dark Look and Feel.
 */
public class CRMSApp {

    public static void main(String[] args) {
        // Set system properties for better rendering
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Set dark theme look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());

            // Override default UI colors for dark theme
            UIManager.put("Panel.background", UIUtils.BG_DARK);
            UIManager.put("OptionPane.background", UIUtils.BG_PANEL);
            UIManager.put("OptionPane.messageForeground", UIUtils.TEXT_PRIMARY);
            UIManager.put("Button.background", UIUtils.ACCENT_BLUE);
            UIManager.put("Button.foreground", java.awt.Color.WHITE);
            UIManager.put("ComboBox.background", UIUtils.BG_INPUT);
            UIManager.put("ComboBox.foreground", UIUtils.TEXT_PRIMARY);
            UIManager.put("ComboBox.selectionBackground", UIUtils.ACCENT_BLUE);
            UIManager.put("ComboBox.selectionForeground", java.awt.Color.WHITE);
            UIManager.put("TextField.background", UIUtils.BG_INPUT);
            UIManager.put("TextField.foreground", UIUtils.TEXT_PRIMARY);
            UIManager.put("TextField.caretForeground", UIUtils.TEXT_PRIMARY);
            UIManager.put("TextArea.background", UIUtils.BG_INPUT);
            UIManager.put("TextArea.foreground", UIUtils.TEXT_PRIMARY);
            UIManager.put("ScrollBar.background", UIUtils.BG_PANEL);
            UIManager.put("ScrollBar.thumb", UIUtils.BG_HOVER);
            UIManager.put("ScrollPane.background", UIUtils.BG_DARK);
            UIManager.put("Table.background", UIUtils.BG_CARD);
            UIManager.put("Table.foreground", UIUtils.TEXT_PRIMARY);
            UIManager.put("Table.selectionBackground", UIUtils.ACCENT_BLUE);
            UIManager.put("Table.selectionForeground", java.awt.Color.WHITE);
            UIManager.put("Table.gridColor", UIUtils.BORDER);
            UIManager.put("TableHeader.background", UIUtils.BG_PANEL);
            UIManager.put("TableHeader.foreground", UIUtils.TEXT_SECONDARY);
            UIManager.put("List.background", UIUtils.BG_INPUT);
            UIManager.put("List.foreground", UIUtils.TEXT_PRIMARY);

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Launch application with Splash Screen
        SwingUtilities.invokeLater(() -> {
            System.out.println("==============================================");
            System.out.println("  CRMS - Crime Record Management System v2.0");
            System.out.println("  Starting Application...");
            System.out.println("==============================================");
            SplashScreen splash = new SplashScreen();
            splash.showSplash();
        });
    }
}
