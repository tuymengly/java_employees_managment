package com.employeemgmt.ui.event;

import com.employeemgmt.ui.EmployeeDialog;

import java.awt.event.ActionListener;

public final class EmployeeDialogEvents {
    private EmployeeDialogEvents() {
    }

    public static void attach(EmployeeDialog dialog) {
        dialog.cancelButton.addActionListener(cancel(dialog));
        dialog.saveButton.addActionListener(save(dialog));
    }

    private static ActionListener cancel(EmployeeDialog dialog) {
        return e -> dialog.dispose();
    }

    private static ActionListener save(EmployeeDialog dialog) {
        return e -> dialog.saveEmployee();
    }
}