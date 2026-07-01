package com.employeemgmt.ui;

import com.employeemgmt.database.DatabaseManager;
import com.employeemgmt.model.Employee;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class EmployeePanel extends JPanel {
    private final DefaultTableModel tableModel;
    private final JTable employeeTable;
    private final JTextField searchField;
    private Runnable onDataChanged;

    private static final String[] COLUMNS = {
            "ID", "First Name", "Last Name", "Email",
            "Department", "Salary", "Hire Date"
    };

    public EmployeePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        JLabel title = new JLabel("Employee Management");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setBackground(UITheme.BACKGROUND);

        searchField = new JTextField(24);
        searchField.setFont(UITheme.SUBTITLE_FONT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JButton searchBtn = createButton("Search", UITheme.PRIMARY, e -> loadEmployees(searchField.getText().trim()));
        JButton refreshBtn = createButton("Refresh", UITheme.TEXT_SECONDARY, e -> {
            searchField.setText("");
            loadEmployees("");
        });
        JButton addBtn = createButton("+ Add Employee", UITheme.SUCCESS, e -> addEmployee());
        JButton editBtn = createButton("Edit", UITheme.PRIMARY, e -> editEmployee());
        JButton deleteBtn = createButton("Delete", UITheme.DANGER, e -> deleteEmployee());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(UITheme.BACKGROUND);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(refreshBtn);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UITheme.BACKGROUND);
        actionPanel.add(addBtn);
        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(actionPanel, BorderLayout.EAST);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        employeeTable = new JTable(tableModel);
        employeeTable.setFont(UITheme.TABLE_FONT);
        employeeTable.setRowHeight(32);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.setGridColor(UITheme.BORDER);
        employeeTable.setShowVerticalLines(false);

        JTableHeader header = employeeTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(UITheme.BACKGROUND);
        header.setForeground(UITheme.TEXT_PRIMARY);
        header.setReorderingAllowed(false);

        employeeTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        employeeTable.getColumnModel().getColumn(5).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(employeeTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout(0, 16));
        headerPanel.setBackground(UITheme.BACKGROUND);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(toolbar, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        searchField.addActionListener(e -> loadEmployees(searchField.getText().trim()));
    }

    public void setOnDataChanged(Runnable callback) {
        this.onDataChanged = callback;
    }

    public void loadEmployees(String query) {
        try {
            DatabaseManager db = DatabaseManager.getInstance();
            List<Employee> employees = query.isEmpty()
                    ? db.getAllEmployees()
                    : db.searchEmployees(query);

            tableModel.setRowCount(0);
            NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

            for (Employee emp : employees) {
                tableModel.addRow(new Object[]{
                        emp.getId(),
                        emp.getFirstName(),
                        emp.getLastName(),
                        emp.getEmail(),
                        emp.getDepartment(),
                        currency.format(emp.getSalary()),
                        emp.getHireDate()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load employees: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addEmployee() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        EmployeeDialog dialog = new EmployeeDialog(parent, "Add New Employee", null);
        dialog.setVisible(true);

        Employee employee = dialog.getEmployee();
        if (employee != null) {
            try {
                DatabaseManager.getInstance().addEmployee(employee);
                loadEmployees(searchField.getText().trim());
                notifyDataChanged();
                JOptionPane.showMessageDialog(this, "Employee added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                String msg = e.getMessage().contains("UNIQUE")
                        ? "An employee with this email already exists."
                        : "Failed to add employee: " + e.getMessage();
                JOptionPane.showMessageDialog(this, msg, "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editEmployee() {
        int row = employeeTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        try {
            Employee employee = DatabaseManager.getInstance().getEmployeeById(id);
            if (employee == null) return;

            Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
            EmployeeDialog dialog = new EmployeeDialog(parent, "Edit Employee", employee);
            dialog.setVisible(true);

            Employee updated = dialog.getEmployee();
            if (updated != null) {
                updated.setId(id);
                DatabaseManager.getInstance().updateEmployee(updated);
                loadEmployees(searchField.getText().trim());
                notifyDataChanged();
                JOptionPane.showMessageDialog(this, "Employee updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to update employee: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEmployee() {
        int row = employeeTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = tableModel.getValueAt(row, 1) + " " + tableModel.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete " + name + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(row, 0);
            try {
                DatabaseManager.getInstance().deleteEmployee(id);
                loadEmployees(searchField.getText().trim());
                notifyDataChanged();
                JOptionPane.showMessageDialog(this, "Employee deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Failed to delete employee: " + e.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void notifyDataChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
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
        btn.addActionListener(action);
        return btn;
    }
}