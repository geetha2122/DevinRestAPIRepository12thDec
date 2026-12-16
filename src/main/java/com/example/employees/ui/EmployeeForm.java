package com.example.employees.ui;

import java.util.LinkedHashMap;
import java.util.Map;

/** Form backing object for the add/update employee forms. */
public class EmployeeForm {

    private String name;
    private String email;
    private String department;
    private String role;
    private Double salary;

    public Map<String, Object> toPayload() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("email", email);
        payload.put("department", department);
        payload.put("role", role);
        payload.put("salary", salary);
        return payload;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }
}
