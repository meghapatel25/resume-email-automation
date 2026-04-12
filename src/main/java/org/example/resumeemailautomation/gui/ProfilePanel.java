package org.example.resumeemailautomation.gui;

import org.example.resumeemailautomation.database.DBHelper;
import org.example.resumeemailautomation.model.UserProfile;

import javax.swing.*;
import java.awt.*;

public class ProfilePanel extends JPanel {

    private JTextField nameField, emailField, phoneField, domainField, skillsField, eduField;

    public ProfilePanel() {

        setLayout(new BorderLayout());

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        domainField = new JTextField();
        skillsField = new JTextField();
        eduField = new JTextField();

        JButton saveBtn = new JButton("Save Profile");
        JButton loadBtn = new JButton("Load Saved Profile");

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        form.add(new JLabel("Your Name:"));
        form.add(nameField);

        form.add(new JLabel("Email:"));
        form.add(emailField);

        form.add(new JLabel("Phone:"));
        form.add(phoneField);

        form.add(new JLabel("Your Domain:"));
        form.add(domainField);

        form.add(new JLabel("Your Skills (comma separated):"));
        form.add(skillsField);

        form.add(new JLabel("Education:"));
        form.add(eduField);

        form.add(saveBtn);
        form.add(loadBtn);

        add(form, BorderLayout.CENTER);

        saveBtn.addActionListener(e -> saveProfile());
        loadBtn.addActionListener(e -> loadProfile());

        // ✅ Auto-save old data (if any) & clear fields
        autoSaveIfNeeded();
    }

    // ---------------- CORE LOGIC ----------------

    private void saveProfile() {

        UserProfile profile = new UserProfile(
                nameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim(),
                domainField.getText().trim(),
                skillsField.getText().trim(),
                eduField.getText().trim()
        );

        DBHelper.saveUserProfile(profile);
        JOptionPane.showMessageDialog(this, "Profile saved successfully!");
    }

    private void loadProfile() {

        UserProfile profile = DBHelper.getUserProfile();
        if (profile == null) {
            JOptionPane.showMessageDialog(this, "No saved profile found.");
            return;
        }

        nameField.setText(profile.getName());
        emailField.setText(profile.getEmail());
        phoneField.setText(profile.getPhone());
        domainField.setText(profile.getDomain());
        skillsField.setText(profile.getSkills());
        eduField.setText(profile.getEducation());
    }

    // ---------------- HELPER METHODS ----------------

    private void autoSaveIfNeeded() {

        if (!nameField.getText().trim().isEmpty()
                || !emailField.getText().trim().isEmpty()
                || !phoneField.getText().trim().isEmpty()
                || !domainField.getText().trim().isEmpty()
                || !skillsField.getText().trim().isEmpty()
                || !eduField.getText().trim().isEmpty()) {

            UserProfile profile = new UserProfile(
                    nameField.getText().trim(),
                    emailField.getText().trim(),
                    phoneField.getText().trim(),
                    domainField.getText().trim(),
                    skillsField.getText().trim(),
                    eduField.getText().trim()
            );

            DBHelper.saveUserProfile(profile);
        }

        clearFields();
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        domainField.setText("");
        skillsField.setText("");
        eduField.setText("");
    }
}
