package com.employeemgmt.ui.event;

import com.employeemgmt.ui.AttendancePanel;

import java.awt.event.ActionListener;
import java.time.LocalDate;

public final class AttendancePanelEvents {
    private AttendancePanelEvents() {
    }

    public static void attach(AttendancePanel panel) {
        panel.todayButton.addActionListener(today(panel));
        panel.prevButton.addActionListener(previousDay(panel));
        panel.nextButton.addActionListener(nextDay(panel));
        panel.loadButton.addActionListener(load(panel));
        panel.saveButton.addActionListener(save(panel));
        panel.presentButton.addActionListener(markAllPresent(panel));
        panel.dateField.addActionListener(load(panel));
    }

    private static ActionListener today(AttendancePanel panel) {
        return e -> {
            panel.dateField.setText(LocalDate.now().format(panel.dateFormatter));
            panel.loadAttendance();
        };
    }

    private static ActionListener previousDay(AttendancePanel panel) {
        return e -> panel.shiftDate(-1);
    }

    private static ActionListener nextDay(AttendancePanel panel) {
        return e -> panel.shiftDate(1);
    }

    private static ActionListener load(AttendancePanel panel) {
        return e -> panel.loadAttendance();
    }

    private static ActionListener save(AttendancePanel panel) {
        return e -> panel.saveAttendance();
    }

    private static ActionListener markAllPresent(AttendancePanel panel) {
        return e -> panel.markAllPresent();
    }
}