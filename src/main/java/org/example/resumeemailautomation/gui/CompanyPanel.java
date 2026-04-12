package org.example.resumeemailautomation.gui;

import org.example.resumeemailautomation.database.DBHelper;
import org.example.resumeemailautomation.model.Company;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CompanyPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private JTextField companyField;
    private JTextField hrField;
    private JTextField emailField;
    private JTextField roleField;

    public CompanyPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ================= TABLE =================
        model = new DefaultTableModel(
                new String[]{"ID", "DB_ID", "Company", "HR", "Email", "Role"}, 0
        ) {
            @Override
            public Object getValueAt(int row, int column) {
                if (column == 0) return row + 1;
                return super.getValueAt(row, column);
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        // Hide DB_ID
        table.getColumnModel().getColumn(1).setMinWidth(0);
        table.getColumnModel().getColumn(1).setMaxWidth(0);
        table.getColumnModel().getColumn(1).setWidth(0);

        // Populate fields on row select
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromSelection());

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ================= FORM =================
        JPanel form = new JPanel(new GridLayout(2, 6, 10, 5));

        companyField = new JTextField();
        hrField = new JTextField();
        emailField = new JTextField();
        roleField = new JTextField();

        JButton addBtn = new JButton("Add Company");
        addBtn.addActionListener(e -> addCompany());

        JButton updateBtn = new JButton("Update Selected");
        updateBtn.addActionListener(e -> updateSelected());

        form.add(new JLabel("Company"));
        form.add(new JLabel("HR"));
        form.add(new JLabel("Email"));
        form.add(new JLabel("Role"));
        form.add(new JLabel(""));
        form.add(new JLabel(""));

        form.add(companyField);
        form.add(hrField);
        form.add(emailField);
        form.add(roleField);
        form.add(addBtn);
        form.add(updateBtn);

        // ================= DELETE =================
        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> deleteSelected());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(deleteBtn, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);

        refreshCompanies();
    }

    // ================= METHODS =================

    public void refreshCompanies() {
        model.setRowCount(0);

        List<Company> companies = DBHelper.getAllCompanies();
        for (Company c : companies) {
            model.addRow(new Object[]{
                    null,
                    c.getId(),
                    c.getCompanyName(),
                    c.getHrName(),
                    c.getEmail(),
                    c.getRole()
            });
        }
    }

    private void addCompany() {
        if (companyField.getText().isEmpty() || emailField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Company & Email required");
            return;
        }

        DBHelper.insertCompany(
                companyField.getText(),
                hrField.getText(),
                emailField.getText(),
                roleField.getText()
        );

        clearForm();
        refreshCompanies();
    }

    private void updateSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to update");
            return;
        }

        if (companyField.getText().isEmpty() || emailField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Company & Email required");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int dbId = (int) model.getValueAt(modelRow, 1);

        DBHelper.updateCompany(
                dbId,
                companyField.getText(),
                hrField.getText(),
                emailField.getText(),
                roleField.getText()
        );

        refreshCompanies();
    }


    private void deleteSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete selected company?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int modelRow = table.convertRowIndexToModel(viewRow);
            int dbId = (int) model.getValueAt(modelRow, 1);
            DBHelper.deleteCompany(dbId);
            refreshCompanies();
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int modelRow = table.convertRowIndexToModel(row);

        companyField.setText((String) model.getValueAt(modelRow, 2));
        hrField.setText((String) model.getValueAt(modelRow, 3));
        emailField.setText((String) model.getValueAt(modelRow, 4));
        roleField.setText((String) model.getValueAt(modelRow, 5));
    }

    private void clearForm() {
        companyField.setText("");
        hrField.setText("");
        emailField.setText("");
        roleField.setText("");
    }
}
