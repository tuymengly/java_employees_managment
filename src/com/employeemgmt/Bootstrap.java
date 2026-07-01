package com.employeemgmt;

import com.employeemgmt.database.DatabaseManager;

public final class Bootstrap {
    private Bootstrap() {
    }

    public static void initializeDatabase() {
        DatabaseManager.getInstance();
    }
}