package org.example.resumeemailautomation.gui;

import org.example.resumeemailautomation.database.DBHelper;
import org.example.resumeemailautomation.model.UserProfile;
import org.example.resumeemailautomation.nlp.ResumeProfileExtractor;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

public class ResumeUploadPanel extends JPanel {

    private JTextArea extractedArea;
    private UserProfile lastExtracted;

    public ResumeUploadPanel() {

        setLayout(new BorderLayout(10, 10));

        // ---------- Buttons ----------
        JButton uploadBtn = new JButton("Choose Resume (TXT / PDF)");
        JButton saveBtn = new JButton("Save Extracted Profile");

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(uploadBtn);
        topPanel.add(saveBtn);

        // ---------- Text Area ----------
        extractedArea = new JTextArea();
        extractedArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        extractedArea.setEditable(false);
        extractedArea.setLineWrap(true);
        extractedArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(extractedArea);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // ---------- Button Actions ----------
        uploadBtn.addActionListener(e -> uploadResume());
        saveBtn.addActionListener(e -> saveProfile());
    }

    // ================== Upload Resume ==================
    private void uploadResume() {

        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        chooser.setAcceptAllFileFilterUsed(false);
        chooser.addChoosableFileFilter(
                new FileNameExtensionFilter("Resume Files (*.txt, *.pdf)", "txt", "pdf")
        );

        int result = chooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try {
            ResumeProfileExtractor extractor = new ResumeProfileExtractor();
            lastExtracted = extractor.extractProfile(file);


            extractedArea.setText(
                    "EXTRACTED PROFILE\n" +
                            "----------------------------\n\n" +
                            "Name       : " + lastExtracted.getName() + "\n" +
                            "Domain     : " + lastExtracted.getDomain() + "\n" +
                            "Skills     : " + lastExtracted.getSkills() + "\n" +
                            "Education  : " + lastExtracted.getEducation() + "\n"
            );

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Resume extraction failed:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }

    // ================== Save Profile ==================
    private void saveProfile() {

        if (lastExtracted == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please upload a resume first!",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        DBHelper.saveUserProfile(lastExtracted);

        JOptionPane.showMessageDialog(
                this,
                "Profile saved successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
