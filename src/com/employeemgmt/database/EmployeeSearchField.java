package com.employeemgmt.database;

public enum EmployeeSearchField {
    ALL("All Fields"),
    ID("ID"),
    NAME("Name"),
    GENDER("Gender"),
    DEPARTMENT("Department"),
    POSITION("Position"),
    EMPLOYEE_TYPE("Employee Type"),
    SALARY("Salary"),
    EMAIL("Email"),
    PHONE("Phone"),
    AGE("Age");

    private final String label;

    EmployeeSearchField(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static EmployeeSearchField fromLabel(String label) {
        if (label == null || label.isBlank()) {
            return ALL;
        }
        for (EmployeeSearchField field : values()) {
            if (field.label.equalsIgnoreCase(label.trim())) {
                return field;
            }
        }
        return ALL;
    }
}