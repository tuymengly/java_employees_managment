package com.employeemgmt.ui;

import com.employeemgmt.database.DatabaseManager;
import com.employeemgmt.database.EmployeeSearchField;
import com.employeemgmt.model.Employee;
import com.employeemgmt.ui.event.EmployeePanelEvents;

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
    public final JTable employeeTable;
    public final JComboBox<String> searchByCombo;
    public final JTextField searchField;
    public final JButton searchButton;
    public final JButton refreshButton;
    public final JButton viewButton;
    public final JButton addButton;
    public final JButton editButton;
    public final JButton deleteButton;
    private Runnable onDataChanged;

    private static final String[] COLUMNS = {
            "ID", "Full Name", "Position", "Email",
            "Employee Type", "Total Salary", "Hire Date"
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

        searchByCombo = new JComboBox<>();
        for (EmployeeSearchField field : EmployeeSearchField.values()) {
            searchByCombo.addItem(field.getLabel());
        }
        searchByCombo.setFont(UITheme.SUBTITLE_FONT);
        searchByCombo.setPreferredSize(new Dimension(140, 36));

        searchField = new JTextField(16);
        searchField.setFont(UITheme.SUBTITLE_FONT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(8, 12, 8, 12)
        ));
        searchField.setToolTipText("Examples: Name=Dara, ID=3, Gender=Male, Salary=400 or 350-500 or >=400");

        searchButton = createButton("Search", UITheme.PRIMARY, null);
        refreshButton = createButton("Refresh", UITheme.TEXT_SECONDARY, null);
        viewButton = createButton("View Details", UITheme.PRIMARY, null);
        addButton = createButton("+ Add Employee", UITheme.SUCCESS, null);
        editButton = createButton("Edit", UITheme.PRIMARY, null);
        deleteButton = createButton("Delete", UITheme.DANGER, null);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.setBackground(UITheme.BACKGROUND);
        searchRow.add(new JLabel("Search by:"));
        searchRow.add(searchByCombo);
        searchRow.add(searchField);
        searchRow.add(searchButton);
        searchRow.add(refreshButton);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionRow.setBackground(UITheme.BACKGROUND);
        actionRow.add(viewButton);
        actionRow.add(addButton);
        actionRow.add(editButton);
        actionRow.add(deleteButton);

        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.Y_AXIS));
        toolbar.add(searchRow);
        toolbar.add(Box.createVerticalStrut(8));
        toolbar.add(actionRow);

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
        employeeTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        employeeTable.getColumnModel().getColumn(5).setPreferredWidth(110);

        JScrollPane scrollPane = new JScrollPane(employeeTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout(0, 16));
        headerPanel.setBackground(UITheme.BACKGROUND);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(toolbar, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        EmployeePanelEvents.attach(this);
    }

    public void revalidatePanel() {
        UILayout.revalidateTree(this);
    }

    public void setOnDataChanged(Runnable callback) {
        this.onDataChanged = callback;
    }

    public void loadEmployees(String query) {
        try {
            DatabaseManager db = DatabaseManager.getInstance();
            EmployeeSearchField searchBy = EmployeeSearchField.fromLabel(
                    (String) searchByCombo.getSelectedItem());
            List<Employee> employees = query.isEmpty()
                    ? db.getAllEmployees()
                    : db.searchEmployees(searchBy, query);

            tableModel.setRowCount(0);
            NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

            for (Employee emp : employees) {
                String position = emp.getPosition();
                if (position == null || position.isBlank()) {
                    position = emp.getDepartment();
                }
                tableModel.addRow(new Object[]{
                        emp.getId(),
                        emp.getFullName(),
                        position != null ? position : "—",
                        emp.getEmail(),
                        emp.getEmployeeType() != null ? emp.getEmployeeType() : "—",
                        currency.format(emp.getTotalSalary()),
                        emp.getHireDate()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load employees: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void addEmployee() {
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

    public void editEmployee() {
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

    public void deleteEmployee() {
        int row = employeeTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = String.valueOf(tableModel.getValueAt(row, 1));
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

    public void viewEmployeeDetails() {
        int row = employeeTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee to view.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        try {
            Employee employee = DatabaseManager.getInstance().getEmployeeById(id);
            if (employee == null) {
                return;
            }
            Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
            EmployeeDetailDialog dialog = new EmployeeDetailDialog(parent, employee);
            dialog.setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load employee details: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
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
        if (action != null) {
            btn.addActionListener(action);
        }
        return btn;
    }
}