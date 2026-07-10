package com.employeemgmt.ui;

import com.employeemgmt.model.Employee;
import com.employeemgmt.ui.event.EmployeeDetailDialogEvents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class EmployeeDetailDialog extends JDialog {
    private final JPanel detailsContainer = new JPanel();
    public final JButton closeButton;

    public EmployeeDetailDialog(Frame parent, Employee employee) {
        super(parent, "Employee Details", true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BACKGROUND);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(UITheme.CARD);
        header.setBorder(new EmptyBorder(20, 24, 16, 24));

        JLabel nameLabel = new JLabel(employee.getFullName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nameLabel.setForeground(UITheme.TEXT_PRIMARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String positionText = employee.getPosition();
        if (positionText == null || positionText.isBlank()) {
            positionText = employee.getDepartment() != null ? employee.getDepartment() : "No position assigned";
        }
        JLabel positionLabel = new JLabel(positionText);
        positionLabel.setFont(UITheme.SUBTITLE_FONT);
        positionLabel.setForeground(UITheme.TEXT_SECONDARY);
        positionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(nameLabel);
        header.add(Box.createVerticalStrut(4));
        header.add(positionLabel);

        detailsContainer.setLayout(new BoxLayout(detailsContainer, BoxLayout.Y_AXIS));
        detailsContainer.setBackground(UITheme.CARD);
        detailsContainer.setBorder(new EmptyBorder(8, 24, 20, 24));
        populateDetails(employee);

        JScrollPane scrollPane = new JScrollPane(detailsContainer);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(UITheme.CARD);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        buttonPanel.setBackground(UITheme.BACKGROUND);
        buttonPanel.setBorder(new EmptyBorder(4, 16, 12, 16));
        closeButton = new JButton("Close");
        closeButton.setFont(UITheme.BUTTON_FONT);
        closeButton.setForeground(Color.WHITE);
        closeButton.setBackground(UITheme.PRIMARY);
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        buttonPanel.add(closeButton);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UITheme.BACKGROUND);
        content.add(header, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setSize(480, 620);
        setLocationRelativeTo(parent);

        EmployeeDetailDialogEvents.attach(this);
    }

    private void populateDetails(Employee employee) {
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

        detailsContainer.removeAll();
        detailsContainer.add(createSection("Personal Information",
                detailRow("Employee ID", String.valueOf(employee.getId())),
                detailRow("Full Name", employee.getFullName()),
                detailRow("Gender", displayValue(employee.getGender())),
                detailRow("Age", employee.getAge() > 0 ? String.valueOf(employee.getAge()) : "—"),
                detailRow("Phone Number", displayValue(employee.getPhoneNumber())),
                detailRow("Email", displayValue(employee.getEmail())),
                detailRow("Address", displayValue(employee.getAddress())),
                detailRow("Place of Birth", displayValue(employee.getPlaceOfBirth()))
        ));
        detailsContainer.add(Box.createVerticalStrut(16));
        detailsContainer.add(createSection("Employment",
                detailRow("Position", displayValue(employee.getPosition())),
                detailRow("Employee Type", displayValue(employee.getEmployeeType())),
                detailRow("Working Hours", formatHours(employee.getWorkingHours()))
        ));
        detailsContainer.add(Box.createVerticalStrut(16));
        detailsContainer.add(createSection("Compensation",
                detailRow("Basic Salary", currency.format(employee.getBasicSalary())),
                detailRow("Overtime Hours", formatOvertimeHours(employee.getOvertimeHours())),
                detailRow("Bonus", currency.format(employee.getBonus())),
                detailRow("Total Salary", currency.format(employee.getTotalSalary()), true)
        ));
        UILayout.constrainBoxHeight(detailsContainer);
        UILayout.revalidateTree(detailsContainer);
    }

    private JPanel createSection(String title, JPanel... rows) {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBackground(UITheme.CARD);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sectionTitle = new JLabel(title);
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        sectionTitle.setForeground(UITheme.PRIMARY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sectionTitle.setBorder(new EmptyBorder(0, 0, 10, 0));

        section.add(sectionTitle);
        for (JPanel row : rows) {
            section.add(row);
            section.add(Box.createVerticalStrut(8));
        }
        UILayout.constrainBoxHeight(section);
        return section;
    }

    private JPanel detailRow(String label, String value) {
        return detailRow(label, value, false);
    }

    private JPanel detailRow(String label, String value, boolean highlight) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(highlight ? new Color(239, 246, 255) : UITheme.CARD);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, highlight ? 44 : 36));
        if (highlight) {
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(191, 219, 254)),
                    new EmptyBorder(8, 10, 8, 10)
            ));
        }

        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelComponent.setForeground(UITheme.TEXT_SECONDARY);

        JLabel valueComponent = new JLabel("<html>" + escapeHtml(value) + "</html>");
        valueComponent.setFont(new Font("Segoe UI", highlight ? Font.BOLD : Font.PLAIN, highlight ? 14 : 12));
        valueComponent.setForeground(highlight ? UITheme.PRIMARY : UITheme.TEXT_PRIMARY);
        valueComponent.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(labelComponent, BorderLayout.WEST);
        row.add(valueComponent, BorderLayout.EAST);
        return row;
    }

    private String displayValue(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private String formatHours(double hours) {
        if (hours <= 0) {
            return "—";
        }
        return hours == Math.floor(hours)
                ? String.format(Locale.US, "%.0f hrs/week", hours)
                : String.format(Locale.US, "%.1f hrs/week", hours);
    }

    private String formatOvertimeHours(double hours) {
        if (hours <= 0) {
            return "—";
        }
        return hours == Math.floor(hours)
                ? String.format(Locale.US, "%.0f hrs", hours)
                : String.format(Locale.US, "%.1f hrs", hours);
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}