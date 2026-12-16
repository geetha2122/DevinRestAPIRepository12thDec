package com.example.employees.store;

import com.example.employees.model.Employee;
import com.example.employees.model.EmployeeCreate;
import com.example.employees.model.EmployeeUpdate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Thread-safe in-memory store for employees, preserving insertion order. */
@Component
public class EmployeeStore {

    private final Map<Integer, Employee> employees = new LinkedHashMap<>();
    private int nextId = 1;

    public synchronized List<Employee> list() {
        return new ArrayList<>(employees.values());
    }

    public synchronized Optional<Employee> get(int employeeId) {
        return Optional.ofNullable(employees.get(employeeId));
    }

    public synchronized Employee create(EmployeeCreate data) {
        Employee employee = Employee.from(nextId++, data);
        employees.put(employee.id(), employee);
        return employee;
    }

    public synchronized Optional<Employee> update(int employeeId, EmployeeUpdate data) {
        Employee employee = employees.get(employeeId);
        if (employee == null) {
            return Optional.empty();
        }
        Employee updated = employee.withUpdates(data);
        employees.put(employeeId, updated);
        return Optional.of(updated);
    }

    public synchronized boolean delete(int employeeId) {
        return employees.remove(employeeId) != null;
    }

    /** Removes all employees and restarts id generation at 1. */
    public synchronized void clear() {
        employees.clear();
        nextId = 1;
    }
}
