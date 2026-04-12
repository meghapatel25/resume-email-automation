package org.example.resumeemailautomation.gui;

import javax.swing.*;
import java.awt.*;

public class HomePanel extends JPanel {

    public HomePanel() {
        setLayout(new BorderLayout());
        JLabel title = new JLabel("Resume & Cold Email Automation", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));

        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setFont(new Font("Arial", Font.PLAIN, 16));
        info.setText("""
Welcome 👋

Use the menu on the left:

1) Profile (Manual) → Enter your details
2) Upload Resume → Extract details automatically
3) Companies → Add / Update / Delete companies
4) Compose & Send → Preview and send bulk emails
""");

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(info), BorderLayout.CENTER);
    }
}