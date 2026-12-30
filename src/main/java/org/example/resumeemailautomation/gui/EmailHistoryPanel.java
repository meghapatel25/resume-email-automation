package org.example.resumeemailautomation.gui;

import org.example.resumeemailautomation.database.DBHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EmailHistoryPanel extends JPanel {

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel statusLabel;

    public EmailHistoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Email History & Sent Logs");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton refreshBtn = new JButton("Refresh Logs");
        refreshBtn.addActionListener(e -> loadLogs());

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(refreshBtn, BorderLayout.EAST);

        String[] columns = { "ID", "Recipient Email", "Status", "Error Message", "Timestamp" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        statusLabel = new JLabel("Ready");

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        loadLogs();
    }

    public void loadLogs() {
        tableModel.setRowCount(0);
        List<String[]> logs = DBHelper.getEmailLogs();
        for (String[] row : logs) {
            tableModel.addRow(row);
        }
        statusLabel.setText("Total logged emails: " + logs.size());
    }
}
