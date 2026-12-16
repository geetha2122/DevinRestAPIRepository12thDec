package com.example.employees.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Partial update: fields left {@code null} are not changed. */
public record EmployeeUpdate(
        @Size(min = 1, max = 100) String name,
        @Email(regexp = Employee.EMAIL_PATTERN) String email,
        @Size(min = 1, max = 100) String department,
        @Size(min = 1, max = 100) String role,
        @Positive Double salary) {
}
