package com.employeemgmt.ui;

import com.employeemgmt.database.DatabaseManager;
import com.employeemgmt.model.Attendance;
import com.employeemgmt.ui.event.StaffAttendanceViewPanelEvents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class StaffAttendanceViewPanel extends JPanel {
    private static final String[] COLUMNS = {
            "Date", "Staff ID", "Staff Name", "Position", "Status", "Check In", "Check Out", "Notes"
    };

    private final DefaultTableModel tableModel;
    private final JTable attendanceTable;
    public final JComboBox<String> staffCombo;
    public final JTextField startDateField;
    public final JTextField endDateField;
    public final JButton searchButton;
    public final JButton exportButton;
    public final JButton refreshButton;
    private final JLabel summaryLabel;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public StaffAttendanceViewPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        JLabel title = new JLabel("Total Staff Attendance");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("View attendance totals and history for all staff");
        subtitle.setFont(UITheme.SUBTITLE_FONT);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);

        staffCombo = new JComboBox<>();
        staffCombo.addItem("All Staff");
        staffCombo.setFont(UITheme.SUBTITLE_FONT);
        staffCombo.setPreferredSize(new Dimension(180, 36));

        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysAgo = today.minusDays(30);

        startDateField = new JTextField(thirtyDaysAgo.format(dateFormatter), 12);
        startDateField.setFont(UITheme.SUBTITLE_FONT);
        startDateField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(8, 12, 8, 12)
        ));
        startDateField.setToolTipText("Start date (YYYY-MM-DD)");

        endDateField = new JTextField(today.format(dateFormatter), 12);
        endDateField.setFont(UITheme.SUBTITLE_FONT);
        endDateField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(8, 12, 8, 12)
        ));
        endDateField.setToolTipText("End date (YYYY-MM-DD)");

        searchButton = createButton("Search", UITheme.PRIMARY);
        exportButton = createButton("Export CSV", UITheme.SUCCESS);
        refreshButton = createButton("Refresh", UITheme.TEXT_SECONDARY);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setBackground(UITheme.BACKGROUND);
        filterRow.add(new JLabel("Staff:"));
        filterRow.add(staffCombo);
        filterRow.add(new JLabel("From:"));
        filterRow.add(startDateField);
        filterRow.add(new JLabel("To:"));
        filterRow.add(endDateField);
        filterRow.add(searchButton);
        filterRow.add(refreshButton);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionRow.setBackground(UITheme.BACKGROUND);
        actionRow.add(exportButton);

        JPanel toolbar = new JPanel();
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.Y_AXIS));
        toolbar.setBackground(UITheme.BACKGROUND);
        toolbar.add(filterRow);
        toolbar.add(Box.createVerticalStrut(8));
        toolbar.add(actionRow);

        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(UITheme.SUBTITLE_FONT);
        summaryLabel.setForeground(UITheme.TEXT_SECONDARY);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        attendanceTable = new JTable(tableModel);
        attendanceTable.setFont(UITheme.TABLE_FONT);
        attendanceTable.setRowHeight(32);
        attendanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        attendanceTable.setGridColor(UITheme.BORDER);
        attendanceTable.setShowVerticalLines(false);

        JTableHeader header = attendanceTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(UITheme.BACKGROUND);
        header.setForeground(UITheme.TEXT_PRIMARY);
        header.setReorderingAllowed(false);

        attendanceTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        attendanceTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        attendanceTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        attendanceTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        attendanceTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        attendanceTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        attendanceTable.getColumnModel().getColumn(6).setPreferredWidth(90);

        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(UITheme.BACKGROUND);
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitle);
        headerPanel.add(Box.createVerticalStrut(16));
        headerPanel.add(toolbar);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(summaryLabel);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadStaffList();
        StaffAttendanceViewPanelEvents.attach(this);
    }

    public void loadAttendanceRecords() {
        loadStaffList();
        searchAttendance();
    }

    public void loadStaffList() {
        try {
            DatabaseManager db = DatabaseManager.getInstance();
            staffCombo.removeAllItems();
            staffCombo.addItem("All Staff");

            List<String> staffNames = db.getAllStaffNames();
            for (String name : staffNames) {
                staffCombo.addItem(name);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load staff list: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void searchAttendance() {
        LocalDate startDate = parseDate(startDateField.getText());
        LocalDate endDate = parseDate(endDateField.getText());

        if (startDate == null || endDate == null) {
            JOptionPane.showMessageDialog(this, "Please enter valid dates (YYYY-MM-DD).", "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (startDate.isAfter(endDate)) {
            JOptionPane.showMessageDialog(this, "Start date must be before end date.", "Invalid Date Range", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            DatabaseManager db = DatabaseManager.getInstance();
            String selectedStaff = (String) staffCombo.getSelectedItem();
            List<Attendance> records = db.getAttendanceRecords(selectedStaff, startDate, endDate);

            tableModel.setRowCount(0);

            int present = 0;
            int absent = 0;
            int late = 0;
            int leave = 0;
            int halfDay = 0;

            for (Attendance record : records) {
                String status = record.getStatus() != null ? record.getStatus() : "Present";
                tableModel.addRow(new Object[]{
                        record.getDate(),
                        record.getStaffId(),
                        record.getStaffName(),
                        displayValue(record.getPosition()),
                        status,
                        formatTime(record.getCheckIn()),
                        formatTime(record.getCheckOut()),
                        displayValue(record.getNotes())
                });

                switch (status) {
                    case "Present" -> present++;
                    case "Absent" -> absent++;
                    case "Late" -> late++;
                    case "Leave" -> leave++;
                    case "Half-day" -> halfDay++;
                }
            }

            summaryLabel.setText(String.format(
                    "Total: %d | Present: %d | Absent: %d | Late: %d | Leave: %d | Half-day: %d",
                    records.size(), present, absent, late, leave, halfDay
            ));
            UILayout.revalidateTree(this);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to search attendance: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void exportToCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to export.", "Empty Table", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV files", "csv"));
        fileChooser.setSelectedFile(new java.io.File("attendance_" + LocalDate.now() + ".csv"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                StringBuilder csv = new StringBuilder();
                for (String col : COLUMNS) {
                    csv.append("\"").append(col).append("\",");
                }
                csv.setLength(csv.length() - 1);
                csv.append("\n");

                for (int row = 0; row < tableModel.getRowCount(); row++) {
                    for (int col = 0; col < tableModel.getColumnCount(); col++) {
                        Object value = tableModel.getValueAt(row, col);
                        csv.append("\"").append(value != null ? value : "").append("\",");
                    }
                    csv.setLength(csv.length() - 1);
                    csv.append("\n");
                }

                java.nio.file.Files.write(
                        fileChooser.getSelectedFile().toPath(),
                        csv.toString().getBytes()
                );

                JOptionPane.showMessageDialog(this, "Attendance exported successfully.", "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Failed to export: " + e.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr.trim(), dateFormatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String formatTime(java.time.LocalTime time) {
        return time != null ? time.format(timeFormatter) : "";
    }

    private String displayValue(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.BUTTON_FONT);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }
}
