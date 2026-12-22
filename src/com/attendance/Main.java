package com.attendance;

import com.attendance.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Use default Swing look and feel if system look and feel is unavailable
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
