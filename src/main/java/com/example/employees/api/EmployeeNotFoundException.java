package com.example.employees.api;

public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(int employeeId) {
        super("Employee " + employeeId + " not found");
    }
}
