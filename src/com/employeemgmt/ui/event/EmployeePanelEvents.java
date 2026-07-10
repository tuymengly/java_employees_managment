package com.employeemgmt.ui.event;

import com.employeemgmt.ui.EmployeePanel;

import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class EmployeePanelEvents {
    private EmployeePanelEvents() {
    }

    public static void attach(EmployeePanel panel) {
        panel.searchButton.addActionListener(search(panel));
        panel.refreshButton.addActionListener(refresh(panel));
        panel.viewButton.addActionListener(view(panel));
        panel.addButton.addActionListener(add(panel));
        panel.editButton.addActionListener(edit(panel));
        panel.deleteButton.addActionListener(delete(panel));
        panel.searchField.addActionListener(search(panel));
        panel.employeeTable.addMouseListener(tableDoubleClick(panel));
    }

    private static ActionListener search(EmployeePanel panel) {
        return e -> panel.loadEmployees(panel.searchField.getText().trim());
    }

    private static ActionListener refresh(EmployeePanel panel) {
        return e -> {
            panel.searchField.setText("");
            panel.searchByCombo.setSelectedIndex(0);
            panel.loadEmployees("");
            panel.revalidatePanel();
        };
    }

    private static ActionListener view(EmployeePanel panel) {
        return e -> panel.viewEmployeeDetails();
    }

    private static ActionListener add(EmployeePanel panel) {
        return e -> panel.addEmployee();
    }

    private static ActionListener edit(EmployeePanel panel) {
        return e -> panel.editEmployee();
    }

    private static ActionListener delete(EmployeePanel panel) {
        return e -> panel.deleteEmployee();
    }

    private static MouseAdapter tableDoubleClick(EmployeePanel panel) {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && panel.employeeTable.getSelectedRow() >= 0) {
                    panel.viewEmployeeDetails();
                }
            }
        };
    }
}