package com.example.employees.model;

public record Employee(
        int id,
        String name,
        String email,
        String department,
        String role,
        double salary) {

    /** Requires a dot in the domain part, e.g. rejects {@code user@localhost}. */
    public static final String EMAIL_PATTERN = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    public static Employee from(int id, EmployeeCreate data) {
        return new Employee(id, data.name(), data.email(), data.department(), data.role(), data.salary());
    }

    public Employee withUpdates(EmployeeUpdate data) {
        return new Employee(
                id,
                data.name() != null ? data.name() : name,
                data.email() != null ? data.email() : email,
                data.department() != null ? data.department() : department,
                data.role() != null ? data.role() : role,
                data.salary() != null ? data.salary() : salary);
    }
}
