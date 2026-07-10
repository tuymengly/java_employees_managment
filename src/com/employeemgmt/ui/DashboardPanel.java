package com.employeemgmt.ui;

import com.employeemgmt.database.DatabaseManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private final JLabel totalEmployeesLabel = new JLabel("0");
    private final JLabel avgSalaryLabel = new JLabel("$0");
    private final JLabel departmentCountLabel = new JLabel("0");
    private final JPanel departmentListPanel = new JPanel();

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        JLabel title = new JLabel("Dashboard");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Overview of your employee management system");
        subtitle.setFont(UITheme.SUBTITLE_FONT);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(UITheme.BACKGROUND);
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitle);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        cardsPanel.setBackground(UITheme.BACKGROUND);
        cardsPanel.add(createStatCard("Total Employees", totalEmployeesLabel, UITheme.PRIMARY));
        cardsPanel.add(createStatCard("Average Salary", avgSalaryLabel, UITheme.SUCCESS));
        cardsPanel.add(createStatCard("Departments", departmentCountLabel, UITheme.WARNING));

        departmentListPanel.setLayout(new BoxLayout(departmentListPanel, BoxLayout.Y_AXIS));
        departmentListPanel.setBackground(UITheme.CARD);
        departmentListPanel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel deptTitle = createDepartmentTitle();
        departmentListPanel.add(deptTitle);

        JScrollPane departmentScroll = new JScrollPane(departmentListPanel);
        departmentScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        departmentScroll.getViewport().setBackground(UITheme.CARD);
        departmentScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        departmentScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(UITheme.BACKGROUND);
        centerPanel.add(cardsPanel, BorderLayout.NORTH);
        centerPanel.add(departmentScroll, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(20, 24, 20, 24)
        ));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(4, 60));

        valueLabel.setFont(UITheme.CARD_VALUE_FONT);
        valueLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel labelComp = new JLabel(label);
        labelComp.setFont(UITheme.CARD_LABEL_FONT);
        labelComp.setForeground(UITheme.TEXT_SECONDARY);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.CARD);
        content.add(valueLabel);
        content.add(Box.createVerticalStrut(4));
        content.add(labelComp);

        card.add(accentBar, BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        try {
            DatabaseManager db = DatabaseManager.getInstance();
            NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

            totalEmployeesLabel.setText(String.valueOf(db.getTotalEmployeeCount()));
            avgSalaryLabel.setText(currency.format(db.getAverageSalary()));

            Map<String, Integer> deptCounts = db.getDepartmentCounts();
            departmentCountLabel.setText(String.valueOf(deptCounts.size()));

            departmentListPanel.removeAll();
            departmentListPanel.add(createDepartmentTitle());

            if (deptCounts.isEmpty()) {
                JLabel empty = new JLabel("No employees yet.");
                empty.setFont(UITheme.SUBTITLE_FONT);
                empty.setForeground(UITheme.TEXT_SECONDARY);
                UILayout.constrainBoxWidth(empty);
                departmentListPanel.add(empty);
            } else {
                for (Map.Entry<String, Integer> entry : deptCounts.entrySet()) {
                    departmentListPanel.add(createDepartmentRow(entry.getKey(), entry.getValue()));
                }
            }

            UILayout.constrainBoxHeight(departmentListPanel);
            UILayout.revalidateTree(departmentListPanel);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load dashboard data: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel createDepartmentTitle() {
        JLabel deptTitle = new JLabel("Employees by Department");
        deptTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        deptTitle.setForeground(UITheme.TEXT_PRIMARY);
        deptTitle.setBorder(new EmptyBorder(0, 0, 12, 0));
        UILayout.constrainBoxWidth(deptTitle);
        return deptTitle;
    }

    private JPanel createDepartmentRow(String department, int count) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(UITheme.CARD);
        row.setBorder(new EmptyBorder(6, 0, 6, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel name = new JLabel(department);
        name.setFont(UITheme.SUBTITLE_FONT);
        name.setForeground(UITheme.TEXT_PRIMARY);

        JLabel countLabel = new JLabel(count + " employee" + (count != 1 ? "s" : ""));
        countLabel.setFont(UITheme.SUBTITLE_FONT);
        countLabel.setForeground(UITheme.TEXT_SECONDARY);

        row.add(name, BorderLayout.WEST);
        row.add(countLabel, BorderLayout.EAST);
        return row;
    }
}