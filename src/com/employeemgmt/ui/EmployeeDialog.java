package com.employeemgmt.ui;

import com.employeemgmt.model.Employee;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class EmployeeDialog extends JDialog {
    private final JTextField firstNameField = new JTextField(20);
    private final JTextField lastNameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JComboBox<String> departmentCombo = new JComboBox<>(new String[]{
            "Engineering", "HR", "Marketing", "Finance", "Sales", "Operations"
    });
    private final JTextField salaryField = new JTextField(20);
    private final JTextField hireDateField = new JTextField(20);
    private Employee result;
    private final boolean editMode;

    public EmployeeDialog(Frame parent, String title, Employee employee) {
        super(parent, title, true);
        this.editMode = employee != null;
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BACKGROUND);

        departmentCombo.setEditable(true);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UITheme.CARD);
        formPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addField(formPanel, gbc, 0, "First Name", firstNameField);
        addField(formPanel, gbc, 1, "Last Name", lastNameField);
        addField(formPanel, gbc, 2, "Email", emailField);
        addField(formPanel, gbc, 3, "Department", departmentCombo);
        addField(formPanel, gbc, 4, "Salary ($)", salaryField);
        addField(formPanel, gbc, 5, "Hire Date (YYYY-MM-DD)", hireDateField);

        if (employee != null) {
            firstNameField.setText(employee.getFirstName());
            lastNameField.setText(employee.getLastName());
            emailField.setText(employee.getEmail());
            departmentCombo.setSelectedItem(employee.getDepartment());
            salaryField.setText(String.valueOf(employee.getSalary()));
            hireDateField.setText(employee.getHireDate().toString());
        } else {
            hireDateField.setText(LocalDate.now().toString());
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        buttonPanel.setBackground(UITheme.BACKGROUND);

        JButton cancelBtn = createButton("Cancel", UITheme.TEXT_SECONDARY, e -> dispose());
        JButton saveBtn = createButton(editMode ? "Update" : "Add Employee", UITheme.PRIMARY, e -> save());

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.SUBTITLE_FONT);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        field.setFont(UITheme.SUBTITLE_FONT);
        panel.add(field, gbc);
    }

    private JButton createButton(String text, Color bg, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.BUTTON_FONT);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        return btn;
    }

    private void save() {
        if (firstNameField.getText().trim().isEmpty() || lastNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "First and last name are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (emailField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double salary;
        try {
            salary = Double.parseDouble(salaryField.getText().trim());
            if (salary < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid salary.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate hireDate;
        try {
            hireDate = LocalDate.parse(hireDateField.getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Please enter date as YYYY-MM-DD.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        result = new Employee(
                0,
                firstNameField.getText().trim(),
                lastNameField.getText().trim(),
                emailField.getText().trim(),
                departmentCombo.getEditor().getItem().toString().trim(),
                salary,
                hireDate
        );
        dispose();
    }

    public Employee getEmployee() {
        return result;
    }
}