package com.employeemgmt.ui.event;

import com.employeemgmt.ui.EmployeeDetailDialog;

import java.awt.event.ActionListener;

public final class EmployeeDetailDialogEvents {
    private EmployeeDetailDialogEvents() {
    }

    public static void attach(EmployeeDetailDialog dialog) {
        dialog.closeButton.addActionListener(close(dialog));
    }

    private static ActionListener close(EmployeeDetailDialog dialog) {
        return e -> dialog.dispose();
    }
}