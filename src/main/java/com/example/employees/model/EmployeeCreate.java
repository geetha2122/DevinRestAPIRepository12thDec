package com.example.employees.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EmployeeCreate(
        @NotNull @Size(min = 1, max = 100) String name,
        @NotNull @Email(regexp = Employee.EMAIL_PATTERN) String email,
        @NotNull @Size(min = 1, max = 100) String department,
        @NotNull @Size(min = 1, max = 100) String role,
        @NotNull @Positive Double salary) {
}
