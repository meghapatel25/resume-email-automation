package org.example.resumeemailautomation.gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private EmailHistoryPanel historyPanel;

    public MainFrame() {
        setTitle("Resume & Cold Email Automation");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        historyPanel = new EmailHistoryPanel();

        // Layout
        setLayout(new BorderLayout());

        // Left menu
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new GridLayout(7, 1, 10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JButton homeBtn = new JButton("Home");
        JButton profileBtn = new JButton("Profile (Manual)");
        JButton uploadBtn = new JButton("Upload Resume");
        JButton companyBtn = new JButton("Companies");
        JButton emailBtn = new JButton("Compose & Send");
        JButton historyBtn = new JButton("Email History");
        JButton exitBtn = new JButton("Exit");

        menuPanel.add(homeBtn);
        menuPanel.add(profileBtn);
        menuPanel.add(uploadBtn);
        menuPanel.add(companyBtn);
        menuPanel.add(emailBtn);
        menuPanel.add(historyBtn);
        menuPanel.add(exitBtn);

        // Main content panel
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        // Screens
        HomePanel homePanel = new HomePanel();
        ProfilePanel profilePanel = new ProfilePanel();
        ResumeUploadPanel resumeUploadPanel = new ResumeUploadPanel();
        CompanyPanel companyPanel = new CompanyPanel();
        EmailComposerPanel emailComposerPanel = new EmailComposerPanel();

        contentPanel.add(homePanel, "HOME");
        contentPanel.add(profilePanel, "PROFILE");
        contentPanel.add(resumeUploadPanel, "UPLOAD");
        contentPanel.add(companyPanel, "COMPANY");
        contentPanel.add(emailComposerPanel, "EMAIL");
        contentPanel.add(historyPanel, "HISTORY");

        // Add to frame
        add(menuPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Button actions
        homeBtn.addActionListener(e -> cardLayout.show(contentPanel, "HOME"));
        profileBtn.addActionListener(e -> cardLayout.show(contentPanel, "PROFILE"));
        uploadBtn.addActionListener(e -> cardLayout.show(contentPanel, "UPLOAD"));
        companyBtn.addActionListener(e -> {
            companyPanel.refreshCompanies(); // reload every time
            cardLayout.show(contentPanel, "COMPANY");
        });
        emailBtn.addActionListener(e -> {
            emailComposerPanel.refreshData(); // reload profile + companies
            cardLayout.show(contentPanel, "EMAIL");
        });
        historyBtn.addActionListener(e -> {
            historyPanel.loadLogs(); // reload logs from MySQL
            cardLayout.show(contentPanel, "HISTORY");
        });

        exitBtn.addActionListener(e -> System.exit(0));

        // Default
        cardLayout.show(contentPanel, "HOME");
    }
}