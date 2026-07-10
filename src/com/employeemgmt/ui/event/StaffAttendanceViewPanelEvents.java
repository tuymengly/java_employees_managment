package com.employeemgmt.ui.event;

import com.employeemgmt.ui.StaffAttendanceViewPanel;

public final class StaffAttendanceViewPanelEvents {
    private StaffAttendanceViewPanelEvents() {
    }

    public static void attach(StaffAttendanceViewPanel p) {
        attachSearchButton(p);
        attachExportButton(p);
        attachRefreshButton(p);
    }

    private static void attachSearchButton(StaffAttendanceViewPanel panel) {
        panel.searchButton.addActionListener(evt -> panel.searchAttendance());
    }

    private static void attachExportButton(StaffAttendanceViewPanel panel) {
        panel.exportButton.addActionListener(evt -> panel.exportToCSV());
    }

    private static void attachRefreshButton(StaffAttendanceViewPanel panel) {
        panel.refreshButton.addActionListener(evt -> {
            panel.loadStaffList();
            panel.searchAttendance();
        });
    }
}
