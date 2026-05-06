import ui.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Global UI defaults for dark theme
        UIManager.put("OptionPane.background",        new java.awt.Color(16, 24, 52));
        UIManager.put("Panel.background",             new java.awt.Color(16, 24, 52));
        UIManager.put("OptionPane.messageForeground", new java.awt.Color(241, 245, 249));
        UIManager.put("Button.background",            new java.awt.Color(99, 102, 241));
        UIManager.put("Button.foreground",            java.awt.Color.WHITE);
        UIManager.put("TextField.background",         new java.awt.Color(15, 23, 42));
        UIManager.put("TextField.foreground",         new java.awt.Color(241, 245, 249));
        UIManager.put("TextField.caretForeground",    new java.awt.Color(99, 102, 241));
        UIManager.put("ComboBox.background",          new java.awt.Color(15, 23, 42));
        UIManager.put("ComboBox.foreground",          new java.awt.Color(241, 245, 249));
        UIManager.put("List.background",              new java.awt.Color(16, 24, 52));
        UIManager.put("List.foreground",              new java.awt.Color(241, 245, 249));
        UIManager.put("ScrollBar.thumb",              new java.awt.Color(51, 65, 85));
        UIManager.put("ScrollBar.track",              new java.awt.Color(15, 23, 42));

        SwingUtilities.invokeLater(LoginFrame::new);
    }
}