package com.employeemgmt.ui.event;

import com.employeemgmt.ui.DashboardFrame;
import com.employeemgmt.ui.UITheme;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class DashboardFrameEvents {
    private DashboardFrameEvents() {
    }

    public static void attach(DashboardFrame frame) {
        frame.dashboardNavButton.addActionListener(showDashboard(frame));
        frame.employeesNavButton.addActionListener(showEmployees(frame));
        frame.attendanceNavButton.addActionListener(showAttendance(frame));
        frame.attendanceViewNavButton.addActionListener(showAttendanceView(frame));
        frame.logoutButton.addActionListener(logout(frame));

        frame.dashboardNavButton.addMouseListener(navHover(frame, frame.dashboardNavButton));
        frame.employeesNavButton.addMouseListener(navHover(frame, frame.employeesNavButton));
        frame.attendanceNavButton.addMouseListener(navHover(frame, frame.attendanceNavButton));
        frame.attendanceViewNavButton.addMouseListener(navHover(frame, frame.attendanceViewNavButton));
    }

    private static ActionListener showDashboard(DashboardFrame frame) {
        return e -> frame.showDashboard();
    }

    private static ActionListener showEmployees(DashboardFrame frame) {
        return e -> frame.showEmployees();
    }

    private static ActionListener showAttendance(DashboardFrame frame) {
        return e -> frame.showAttendance();
    }

    private static ActionListener showAttendanceView(DashboardFrame frame) {
        return e -> frame.showAttendanceView();
    }

    private static ActionListener logout(DashboardFrame frame) {
        return e -> {
            int confirm = JOptionPane.showConfirmDialog(frame,
                    "Are you sure you want to logout?",
                    "Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                frame.performLogout();
            }
        };
    }

    private static MouseAdapter navHover(DashboardFrame frame, JButton button) {
        return new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button != frame.activeNavButton) {
                    button.setBackground(UITheme.SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button != frame.activeNavButton) {
                    button.setBackground(UITheme.SIDEBAR);
                }
            }
        };
    }
}
