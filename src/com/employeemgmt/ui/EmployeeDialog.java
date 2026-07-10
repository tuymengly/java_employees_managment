package com.employeemgmt.ui;

import com.employeemgmt.model.Employee;
import com.employeemgmt.ui.event.EmployeeDialogEvents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class EmployeeDialog extends JDialog {
    private final JTextField firstNameField = new JTextField(20);
    private final JTextField lastNameField = new JTextField(20);
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField ageField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField addressField = new JTextField(20);
    private final JTextField placeOfBirthField = new JTextField(20);
    private final JTextField positionField = new JTextField(20);
    private final JComboBox<String> employeeTypeCombo = new JComboBox<>(new String[]{
            "Full-time", "Part-time", "Contract", "Intern"
    });
    private final JTextField workingHoursField = new JTextField(20);
    private final JTextField basicSalaryField = new JTextField(20);
    private final JTextField overtimeHoursField = new JTextField(20);
    private final JTextField bonusField = new JTextField(20);
    private final JComboBox<String> departmentCombo = new JComboBox<>(new String[]{
            "Management", "Sales", "Inventory", "Operations", "Customer Service"
    });
    private final JTextField hireDateField = new JTextField(20);
    private Employee result;
    private final boolean editMode;
    public final JButton cancelButton;
    public final JButton saveButton;

    public EmployeeDialog(Frame parent, String title, Employee employee) {
        super(parent, title, true);
        this.editMode = employee != null;
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BACKGROUND);

        departmentCombo.setEditable(true);
        positionField.setEditable(true);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UITheme.CARD);
        formPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        row = addSectionHeader(formPanel, gbc, row, "Personal Information");
        row = addField(formPanel, gbc, row, "First Name *", firstNameField);
        row = addField(formPanel, gbc, row, "Last Name *", lastNameField);
        row = addField(formPanel, gbc, row, "Gender", genderCombo);
        row = addField(formPanel, gbc, row, "Age", ageField);
        row = addField(formPanel, gbc, row, "Phone Number", phoneField);
        row = addField(formPanel, gbc, row, "Email *", emailField);
        row = addField(formPanel, gbc, row, "Address", addressField);
        row = addField(formPanel, gbc, row, "Place of Birth", placeOfBirthField);

        row = addSectionHeader(formPanel, gbc, row, "Employment");
        row = addField(formPanel, gbc, row, "Position", positionField);
        row = addField(formPanel, gbc, row, "Employee Type", employeeTypeCombo);
        row = addField(formPanel, gbc, row, "Department", departmentCombo);
        row = addField(formPanel, gbc, row, "Working Hours (per week)", workingHoursField);
        row = addField(formPanel, gbc, row, "Hire Date (YYYY-MM-DD)", hireDateField);

        row = addSectionHeader(formPanel, gbc, row, "Compensation");
        row = addField(formPanel, gbc, row, "Basic Salary ($)", basicSalaryField);
        row = addField(formPanel, gbc, row, "Overtime Hours", overtimeHoursField);
        addField(formPanel, gbc, row, "Bonus ($)", bonusField);

        if (employee != null) {
            populateFields(employee);
        } else {
            genderCombo.setSelectedItem("Male");
            employeeTypeCombo.setSelectedItem("Full-time");
            workingHoursField.setText("40");
            overtimeHoursField.setText("0");
            bonusField.setText("0");
            hireDateField.setText(LocalDate.now().toString());
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        buttonPanel.setBackground(UITheme.BACKGROUND);

        cancelButton = createButton("Cancel", UITheme.TEXT_SECONDARY, null);
        saveButton = createButton(editMode ? "Update" : "Add Employee", UITheme.PRIMARY, null);

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        formPanel.validate();
        Dimension formSize = formPanel.getPreferredSize();
        formPanel.setPreferredSize(new Dimension(Math.max(formSize.width, 460), formSize.height));

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(UITheme.CARD);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        buttonPanel.setBorder(new EmptyBorder(4, 16, 12, 16));

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setSize(520, 640);
        setMinimumSize(new Dimension(480, 400));
        setLocationRelativeTo(parent);

        EmployeeDialogEvents.attach(this);
    }

    private void populateFields(Employee employee) {
        firstNameField.setText(employee.getFirstName());
        lastNameField.setText(employee.getLastName());
        if (employee.getGender() != null) {
            genderCombo.setSelectedItem(employee.getGender());
        }
        if (employee.getAge() > 0) {
            ageField.setText(String.valueOf(employee.getAge()));
        }
        phoneField.setText(nullToEmpty(employee.getPhoneNumber()));
        emailField.setText(employee.getEmail());
        addressField.setText(nullToEmpty(employee.getAddress()));
        placeOfBirthField.setText(nullToEmpty(employee.getPlaceOfBirth()));
        positionField.setText(nullToEmpty(employee.getPosition()));
        if (employee.getEmployeeType() != null) {
            employeeTypeCombo.setSelectedItem(employee.getEmployeeType());
        }
        departmentCombo.setSelectedItem(employee.getDepartment());
        workingHoursField.setText(String.valueOf(employee.getWorkingHours()));
        basicSalaryField.setText(String.valueOf(employee.getBasicSalary()));
        overtimeHoursField.setText(String.valueOf(employee.getOvertimeHours()));
        bonusField.setText(String.valueOf(employee.getBonus()));
        hireDateField.setText(employee.getHireDate().toString());
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private int addSectionHeader(JPanel panel, GridBagConstraints gbc, int row, String title) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1;

        JLabel header = new JLabel(title);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setForeground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(row == 0 ? 0 : 12, 0, 4, 0));
        panel.add(header, gbc);

        gbc.gridwidth = 1;
        return row + 1;
    }

    private int addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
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
        return row + 1;
    }

    private JButton createButton(String text, Color bg, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.BUTTON_FONT);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (action != null) {
            btn.addActionListener(action);
        }
        return btn;
    }

    public void saveEmployee() {
        if (firstNameField.getText().trim().isEmpty() || lastNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "First and last name are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (emailField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int age = 0;
        String ageText = ageField.getText().trim();
        if (!ageText.isEmpty()) {
            try {
                age = Integer.parseInt(ageText);
                if (age < 0 || age > 120) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid age.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        double basicSalary = parseNonNegativeDouble(basicSalaryField, "basic salary");
        if (basicSalary < 0) return;
        double workingHours = parseNonNegativeDouble(workingHoursField, "working hours");
        if (workingHours < 0) return;
        double overtimeHours = parseNonNegativeDouble(overtimeHoursField, "overtime hours");
        if (overtimeHours < 0) return;
        double bonus = parseNonNegativeDouble(bonusField, "bonus");
        if (bonus < 0) return;

        LocalDate hireDate;
        try {
            hireDate = LocalDate.parse(hireDateField.getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Please enter date as YYYY-MM-DD.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        result = new Employee();
        result.setFirstName(firstNameField.getText().trim());
        result.setLastName(lastNameField.getText().trim());
        result.setGender(genderCombo.getSelectedItem().toString());
        result.setAge(age);
        result.setPhoneNumber(phoneField.getText().trim());
        result.setEmail(emailField.getText().trim());
        result.setAddress(addressField.getText().trim());
        result.setPlaceOfBirth(placeOfBirthField.getText().trim());
        result.setPosition(positionField.getText().trim());
        result.setEmployeeType(employeeTypeCombo.getSelectedItem().toString());
        result.setDepartment(departmentCombo.getEditor().getItem().toString().trim());
        result.setWorkingHours(workingHours);
        result.setBasicSalary(basicSalary);
        result.setOvertimeHours(overtimeHours);
        result.setBonus(bonus);
        result.setHireDate(hireDate);
        dispose();
    }

    private double parseNonNegativeDouble(JTextField field, String label) {
        try {
            double value = field.getText().trim().isEmpty() ? 0 : Double.parseDouble(field.getText().trim());
            if (value < 0) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid " + label + ".", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
    }

    public Employee getEmployee() {
        return result;
    }
}