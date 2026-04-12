package org.example.resumeemailautomation.app;

import org.example.resumeemailautomation.gui.MainFrame;

import javax.swing.*;

public class AppLauncher {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}