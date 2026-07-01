package com.employeemgmt;

import com.employeemgmt.model.User;
import com.employeemgmt.ui.DashboardFrame;
import com.employeemgmt.ui.LoginFrame;

import javax.swing.*;

public final class AppNavigator {
    private AppNavigator() {
    }

    public static void showLogin() {
        LoginFrame[] loginHolder = new LoginFrame[1];
        loginHolder[0] = new LoginFrame(user -> openDashboard(user, loginHolder[0]));
        loginHolder[0].setVisible(true);
    }

    private static void openDashboard(User user, LoginFrame loginFrame) {
        loginFrame.dispose();
        DashboardFrame[] dashboardHolder = new DashboardFrame[1];
        dashboardHolder[0] = new DashboardFrame(user, () -> {
            dashboardHolder[0].dispose();
            showLogin();
        });
        dashboardHolder[0].setVisible(true);
    }
}