package org.example.resumeemailautomation.gui;

import org.example.resumeemailautomation.database.DBHelper;
import org.example.resumeemailautomation.email.BulkCompanyListener;
import org.example.resumeemailautomation.email.CompanyBulkEmailService;
import org.example.resumeemailautomation.model.Company;
import org.example.resumeemailautomation.model.UserProfile;
import org.example.resumeemailautomation.nlp.EmailPolisherService;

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

    // Attachment
    private File selectedResumeFile;
    private JLabel attachmentLabel;
    private JButton attachBtn;

    public EmailComposerPanel() {

        setLayout(new BorderLayout());

        subjectField = new JTextField("Interested in the {Role} role - {YourName}");

        JButton polishBtn = new JButton("Polish with AI");

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        top.add(new JLabel("Subject:"), BorderLayout.WEST);
        top.add(subjectField, BorderLayout.CENTER);
        top.add(polishBtn, BorderLayout.EAST);

        polishBtn.addActionListener(e -> {
            String[] tones = { "Concise & Friendly", "Formal & Professional", "Polite Follow-up" };
            String choice = (String) JOptionPane.showInputDialog(
                    this,
                    "Choose email tone:",
                    "Polish with AI",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    tones,
                    tones[0]);
            if (choice == null)
                return;

            String currentText = bodyArea.getText();
            polishBtn.setEnabled(false);
            polishBtn.setText("Polishing...");

            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() throws Exception {
                    return new EmailPolisherService().polishEmail(currentText, choice);
                }

                @Override
                protected void done() {
                    polishBtn.setEnabled(true);
                    polishBtn.setText("Polish with AI");
                    try {
                        bodyArea.setText(get());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(EmailComposerPanel.this,
                                "AI polish failed: " + ex.getMessage());
                    }
                }
            }.execute();
        });

        Font emailFont = new Font("Segoe UI", Font.PLAIN, 14);

        bodyArea = new JTextArea(getDefaultTemplate());
        bodyArea.setFont(emailFont);
        bodyArea.setLineWrap(true);
        bodyArea.setWrapStyleWord(true);
        bodyArea.setMargin(new Insets(10, 12, 10, 12));

        previewArea = new JTextArea();
        previewArea.setEditable(false);
        previewArea.setFont(emailFont);
        previewArea.setLineWrap(true);
        previewArea.setWrapStyleWord(true);
        previewArea.setMargin(new Insets(10, 12, 10, 12));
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

        // Attachment button + label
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
        attachBtn.addActionListener(e -> chooseResumeFile());
    }

    // Called from MainFrame when user opens Email screen
    public void refreshData() {
        logArea.setText("");
        previewArea.setText("Click 'Preview First Company' to see final email...");
    }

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
                        selectedResumeFile,
                        new BulkCompanyListener() {

                            @Override
                            public void onSuccess(Company c, int sent, int total) {
                                publish("[SENT] " + c.getEmail() + " (" + sent + "/" + total + ")");
                            }

                            @Override
                            public void onFailure(Company c, Exception ex, int sent, int total) {
                                publish("[FAILED] " + c.getEmail() + " | " + ex.getMessage());
                            }

                            @Override
                            public void onCompleted(int sent, int total) {
                                publish("\n[DONE] Completed. Sent: " + sent + "/" + total);
                            }
                        });

                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String msg : chunks)
                    logArea.append(msg + "\n");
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
                Hi {HRName},

                I hope your week is going well. I'm reaching out to express my interest in the {Role} opportunity at {CompanyName}.

                I'm {YourName}, currently focused on {YourDomain}, with hands-on skills in {YourSkills}. I'd love the chance to bring this background to your team and contribute where it's needed most.

                I've attached my resume for your review. Would you be open to a quick chat sometime this week?

                Best regards,
                {YourName}
                """;
    }
}