package com.employeemgmt.ui;

import com.employeemgmt.database.DatabaseManager;
import com.employeemgmt.model.Attendance;
import com.employeemgmt.ui.event.AttendancePanelEvents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AttendancePanel extends JPanel {
    public static final String[] STATUSES = {
            "Present", "Absent", "Late", "Leave", "Half-day"
    };

    private static final String[] COLUMNS = {
            "Staff ID", "Staff Name", "Position", "Status", "Check In", "Check Out", "Notes"
    };

    private final DefaultTableModel tableModel;
    private final JTable attendanceTable;
    public final JTextField dateField;
    public final JButton todayButton;
    public final JButton prevButton;
    public final JButton nextButton;
    public final JButton loadButton;
    public final JButton saveButton;
    public final JButton presentButton;
    private final JLabel summaryLabel;
    public final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public AttendancePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        JLabel title = new JLabel("Staff Attendance");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Mark daily attendance for every staff member");
        subtitle.setFont(UITheme.SUBTITLE_FONT);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);

        dateField = new JTextField(LocalDate.now().format(dateFormatter), 12);
        dateField.setFont(UITheme.SUBTITLE_FONT);
        dateField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(8, 12, 8, 12)
        ));

        todayButton = createButton("Today", UITheme.TEXT_SECONDARY, null);
        prevButton = createButton("Previous", UITheme.TEXT_SECONDARY, null);
        nextButton = createButton("Next", UITheme.TEXT_SECONDARY, null);
        loadButton = createButton("Load", UITheme.PRIMARY, null);
        saveButton = createButton("Save All", UITheme.SUCCESS, null);
        presentButton = createButton("Mark All Present", UITheme.PRIMARY, null);

        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        dateRow.setBackground(UITheme.BACKGROUND);
        dateRow.add(new JLabel("Date:"));
        dateRow.add(dateField);
        dateRow.add(prevButton);
        dateRow.add(todayButton);
        dateRow.add(nextButton);
        dateRow.add(loadButton);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionRow.setBackground(UITheme.BACKGROUND);
        actionRow.add(presentButton);
        actionRow.add(saveButton);

        JPanel toolbar = new JPanel();
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.Y_AXIS));
        toolbar.setBackground(UITheme.BACKGROUND);
        toolbar.add(dateRow);
        toolbar.add(Box.createVerticalStrut(8));
        toolbar.add(actionRow);

        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(UITheme.SUBTITLE_FONT);
        summaryLabel.setForeground(UITheme.TEXT_SECONDARY);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 3;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return String.class;
            }
        };

        attendanceTable = new JTable(tableModel);
        attendanceTable.setFont(UITheme.TABLE_FONT);
        attendanceTable.setRowHeight(32);
        attendanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        attendanceTable.setGridColor(UITheme.BORDER);
        attendanceTable.setShowVerticalLines(false);

        JComboBox<String> statusCombo = new JComboBox<>(STATUSES);
        attendanceTable.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(statusCombo));

        JTableHeader header = attendanceTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(UITheme.BACKGROUND);
        header.setForeground(UITheme.TEXT_PRIMARY);
        header.setReorderingAllowed(false);

        TableColumn idColumn = attendanceTable.getColumnModel().getColumn(0);
        idColumn.setMinWidth(0);
        idColumn.setMaxWidth(0);
        idColumn.setPreferredWidth(0);

        attendanceTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        attendanceTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        attendanceTable.getColumnModel().getColumn(3).setPreferredWidth(100);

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

        AttendancePanelEvents.attach(this);
    }

    public void loadAttendance() {
        LocalDate date = parseDateField();
        if (date == null) {
            return;
        }

        try {
            List<Attendance> records = DatabaseManager.getInstance().getAttendanceForDate(date);
            tableModel.setRowCount(0);

            int present = 0;
            int absent = 0;
            int late = 0;

            for (Attendance record : records) {
                String status = record.getStatus() != null ? record.getStatus() : "Present";
                tableModel.addRow(new Object[]{
                        record.getStaffId(),
                        record.getStaffName(),
                        displayValue(record.getPosition()),
                        status,
                        formatTime(record.getCheckIn()),
                        formatTime(record.getCheckOut()),
                        record.getNotes() != null ? record.getNotes() : ""
                });

                switch (status) {
                    case "Present", "Half-day" -> present++;
                    case "Absent", "Leave" -> absent++;
                    case "Late" -> late++;
                    default -> {
                    }
                }
            }

            summaryLabel.setText(String.format(
                    "%d staff | Present: %d | Absent/Leave: %d | Late: %d",
                    records.size(), present, absent, late
            ));
            UILayout.revalidateTree(this);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load attendance: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void saveAttendance() {
        LocalDate date = parseDateField();
        if (date == null) {
            return;
        }

        try {
            for (int row = 0; row < tableModel.getRowCount(); row++) {
                Attendance attendance = new Attendance();
                attendance.setStaffId((Integer) tableModel.getValueAt(row, 0));
                attendance.setDate(date);
                attendance.setStatus(String.valueOf(tableModel.getValueAt(row, 3)));
                attendance.setCheckIn(parseTimeCell(tableModel.getValueAt(row, 4)));
                attendance.setCheckOut(parseTimeCell(tableModel.getValueAt(row, 5)));
                attendance.setNotes(String.valueOf(tableModel.getValueAt(row, 6)).trim());

                DatabaseManager.getInstance().saveAttendance(attendance);
            }

            loadAttendance();
            JOptionPane.showMessageDialog(this, "Attendance saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to save attendance: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void markAllPresent() {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            tableModel.setValueAt("Present", row, 3);
            if (isBlank(tableModel.getValueAt(row, 4))) {
                tableModel.setValueAt("08:00", row, 4);
            }
            if (isBlank(tableModel.getValueAt(row, 5))) {
                tableModel.setValueAt("17:00", row, 5);
            }
        }
    }

    public void shiftDate(int days) {
        LocalDate date = parseDateField();
        if (date == null) {
            return;
        }
        dateField.setText(date.plusDays(days).format(dateFormatter));
        loadAttendance();
    }

    private LocalDate parseDateField() {
        try {
            return LocalDate.parse(dateField.getText().trim(), dateFormatter);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Please enter date as YYYY-MM-DD.", "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private LocalTime parseTimeCell(Object value) {
        if (value == null || String.valueOf(value).trim().isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(String.valueOf(value).trim(), timeFormatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String formatTime(LocalTime time) {
        return time != null ? time.format(timeFormatter) : "";
    }

    private String displayValue(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private boolean isBlank(Object value) {
        return value == null || String.valueOf(value).trim().isEmpty();
    }

    private JButton createButton(String text, Color bg, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.BUTTON_FONT);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        if (action != null) {
            btn.addActionListener(action);
        }
        return btn;
    }
}