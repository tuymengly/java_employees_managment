package com.employeemgmt.ui;

import com.employeemgmt.model.User;
import com.employeemgmt.ui.event.DashboardFrameEvents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardFrame extends JFrame {
    private final User loggedInUser;
    private final Runnable onLogout;
    public JButton logoutButton;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final EmployeePanel employeePanel = new EmployeePanel();
    private final AttendancePanel attendancePanel = new AttendancePanel();
    private final StaffAttendanceViewPanel staffAttendanceViewPanel = new StaffAttendanceViewPanel();
    public JButton dashboardNavButton;
    public JButton employeesNavButton;
    public JButton attendanceNavButton;
    public JButton attendanceViewNavButton;
    public JButton activeNavButton;

    public DashboardFrame(User loggedInUser, Runnable onLogout) {
        this.loggedInUser = loggedInUser;
        this.onLogout = onLogout;
        setTitle("Employee Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(createSidebar(), BorderLayout.WEST);
        mainPanel.add(createContentArea(), BorderLayout.CENTER);

        add(mainPanel);

        employeePanel.setOnDataChanged(dashboardPanel::refreshData);
        DashboardFrameEvents.attach(this);
        showDashboard();
    }

    public void performLogout() {
        onLogout.run();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        JLabel logo = new JLabel("EMS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Employee Management");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tagline.setForeground(new Color(148, 163, 184));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(tagline);
        sidebar.add(Box.createVerticalStrut(32));

        dashboardNavButton = createNavButton("Dashboard", true);
        employeesNavButton = createNavButton("Employees", false);
        attendanceNavButton = createNavButton("Attendance", false);
        attendanceViewNavButton = createNavButton("Total Attendance", false);

        sidebar.add(dashboardNavButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(employeesNavButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(attendanceNavButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(attendanceViewNavButton);
        sidebar.add(Box.createVerticalGlue());

        JLabel userLabel = new JLabel(loggedInUser.getFullName());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(new Color(148, 163, 184));
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel usernameLabel = new JLabel("@" + loggedInUser.getUsername());
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        usernameLabel.setForeground(new Color(100, 116, 139));
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(UITheme.DANGER);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        sidebar.add(userLabel);
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(usernameLabel);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(logoutButton);
        sidebar.add(Box.createVerticalStrut(12));

        JLabel version = new JLabel("v1.0");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(new Color(100, 116, 139));
        version.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(version);

        return sidebar;
    }

    private JButton createNavButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));

        setNavButtonStyle(btn, active);
        if (active) activeNavButton = btn;

        return btn;
    }

    public void setNavButtonStyle(JButton btn, boolean active) {
        btn.setBackground(active ? UITheme.PRIMARY : UITheme.SIDEBAR);
        btn.setOpaque(true);
    }

    private JPanel createContentArea() {
        contentPanel.setBackground(UITheme.BACKGROUND);
        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(employeePanel, "employees");
        contentPanel.add(attendancePanel, "attendance");
        contentPanel.add(staffAttendanceViewPanel, "attendanceView");

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        wrapper.add(contentPanel, BorderLayout.CENTER);
        return wrapper;
    }

    public void showDashboard() {
        cardLayout.show(contentPanel, "dashboard");
        dashboardPanel.refreshData();
        updateActiveNav(dashboardNavButton);
    }

    public void showEmployees() {
        cardLayout.show(contentPanel, "employees");
        employeePanel.loadEmployees("");
        updateActiveNav(employeesNavButton);
    }

    public void showAttendance() {
        cardLayout.show(contentPanel, "attendance");
        attendancePanel.loadAttendance();
        updateActiveNav(attendanceNavButton);
    }

    public void showAttendanceView() {
        cardLayout.show(contentPanel, "attendanceView");
        staffAttendanceViewPanel.loadAttendanceRecords();
        updateActiveNav(attendanceViewNavButton);
    }

    private void updateActiveNav(JButton newActive) {
        if (activeNavButton != null) {
            setNavButtonStyle(activeNavButton, false);
        }
        activeNavButton = newActive;
        setNavButtonStyle(activeNavButton, true);
    }
}
