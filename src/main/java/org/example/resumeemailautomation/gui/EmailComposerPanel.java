package org.example.resumeemailautomation.gui;

import org.example.resumeemailautomation.database.DBHelper;
import org.example.resumeemailautomation.email.BulkCompanyListener;
import org.example.resumeemailautomation.email.CompanyBulkEmailService;
import org.example.resumeemailautomation.model.Company;
import org.example.resumeemailautomation.model.UserProfile;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;

public class EmailComposerPanel extends JPanel {

    private JTextField subjectField;
    private JTextArea bodyArea;
    private JTextArea logArea;
    private JButton sendBtn;

    private JTextArea previewArea;
    private JButton previewBtn;

    // ✅ NEW: attachment
    private File selectedResumeFile;
    private JLabel attachmentLabel;
    private JButton attachBtn;

    public EmailComposerPanel() {

        setLayout(new BorderLayout());

        subjectField = new JTextField("Application for {Role} - {YourName}");

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        top.add(new JLabel("Subject:"), BorderLayout.WEST);
        top.add(subjectField, BorderLayout.CENTER);

        bodyArea = new JTextArea(getDefaultTemplate());
        bodyArea.setFont(new Font("Consolas", Font.PLAIN, 14));

        previewArea = new JTextArea();
        previewArea.setEditable(false);
        previewArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        previewArea.setText("Click 'Preview First Company' to see final email...");

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(bodyArea),
                new JScrollPane(previewArea));
        split.setDividerLocation(550);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 13));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setPreferredSize(new Dimension(100, 180));

        previewBtn = new JButton("Preview First Company");
        sendBtn = new JButton("Send Bulk Cold Emails");

        // ✅ NEW: attachment button + label
        attachBtn = new JButton("Attach Resume");
        attachmentLabel = new JLabel("No resume attached");

        // Bottom panel
        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        bottom.add(previewBtn, BorderLayout.WEST);
        bottom.add(sendBtn, BorderLayout.CENTER);
        bottom.add(attachBtn, BorderLayout.EAST);
        bottom.add(attachmentLabel, BorderLayout.NORTH);

        add(top, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(split, BorderLayout.CENTER);
        centerPanel.add(logScroll, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        sendBtn.addActionListener(e -> sendBulk());
        previewBtn.addActionListener(e -> previewFirstCompany());

        // ✅ NEW: attach action
        attachBtn.addActionListener(e -> chooseResumeFile());
    }

    // Called from MainFrame when user opens Email screen
    public void refreshData() {
        logArea.setText("");
        previewArea.setText("Click 'Preview First Company' to see final email...");
    }

    // ✅ NEW: choose file method
    private void chooseResumeFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            selectedResumeFile = chooser.getSelectedFile();
            attachmentLabel.setText("Attached: " + selectedResumeFile.getName());
        }
    }

    private void previewFirstCompany() {
        UserProfile profile = DBHelper.getUserProfile();
        if (profile == null) {
            JOptionPane.showMessageDialog(this, "Create or extract your profile first!");
            return;
        }

        List<Company> companies = DBHelper.getAllCompanies();
        if (companies.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No companies found!");
            return;
        }

        Company c = companies.get(0);

        String subjectTemplate = subjectField.getText();
        String bodyTemplate = bodyArea.getText();

        String subject = applyTemplate(subjectTemplate, c, profile);
        String body = applyTemplate(bodyTemplate, c, profile);

        previewArea.setText("SUBJECT:\n" + subject + "\n\nBODY:\n" + body);
    }

    private String applyTemplate(String template, Company c, UserProfile profile) {
        return template
                .replace("{CompanyName}", safe(c.getCompanyName()))
                .replace("{HRName}", safe(c.getHrName()))
                .replace("{Role}", safe(c.getRole()))
                .replace("{YourName}", safe(profile.getName()))
                .replace("{YourDomain}", safe(profile.getDomain()))
                .replace("{YourSkills}", safe(profile.getSkills()))
                .replace("{YourEducation}", safe(profile.getEducation()));
    }

    private String safe(String s) {
        return (s == null || s.isBlank()) ? "" : s.trim();
    }

    private void sendBulk() {
        UserProfile profile = DBHelper.getUserProfile();
        if (profile == null) {
            JOptionPane.showMessageDialog(this, "Create or extract your profile first!");
            return;
        }

        List<Company> companies = DBHelper.getAllCompanies();
        if (companies.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No companies found! Add companies first.");
            return;
        }

        // ✅ Optional but recommended: require resume file
        if (selectedResumeFile == null) {
            JOptionPane.showMessageDialog(this, "Please attach your resume before sending!");
            return;
        }

        String subjectTemplate = subjectField.getText();
        String bodyTemplate = bodyArea.getText();

        logArea.setText("");
        sendBtn.setEnabled(false);
        previewBtn.setEnabled(false);
        attachBtn.setEnabled(false);

        CompanyBulkEmailService service = new CompanyBulkEmailService();

        SwingWorker<Void, String> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {

                service.sendToCompanies(
                        companies,
                        profile,
                        subjectTemplate,
                        bodyTemplate,
                        selectedResumeFile,   // ✅ PASS FILE HERE
                        new BulkCompanyListener() {

                            @Override
                            public void onSuccess(Company c, int sent, int total) {
                                publish("✅ Sent to: " + c.getEmail() + " (" + sent + "/" + total + ")");
                            }

                            @Override
                            public void onFailure(Company c, Exception ex, int sent, int total) {
                                publish("❌ Failed: " + c.getEmail() + " | " + ex.getMessage());
                            }

                            @Override
                            public void onCompleted(int sent, int total) {
                                publish("\n🎉 Completed. Sent: " + sent + "/" + total);
                            }
                        });

                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String msg : chunks) logArea.append(msg + "\n");
            }

            @Override
            protected void done() {
                sendBtn.setEnabled(true);
                previewBtn.setEnabled(true);
                attachBtn.setEnabled(true);
            }
        };

        worker.execute();
    }

    private String getDefaultTemplate() {
        return """
                Dear {HRName},
                
                          I hope you are doing well.
                
                          My name is {YourName}, and I am a {YourDomain} with experience in {YourSkills}.
                          I am writing to express my interest in the {Role} position at {CompanyName}.
                
                          I have a strong interest in contributing to your team and would welcome the
                          opportunity to discuss how my skills align with your requirements.
                
                          Please find my resume attached for your reference.
                
                          Thank you for your time and consideration.
                
                          Kind regards,
                          {YourName}
                
                """;
    }
}