package com.example.employees.api;

import com.example.employees.model.Employee;
import com.example.employees.model.EmployeeCreate;
import com.example.employees.model.EmployeeUpdate;
import com.example.employees.store.EmployeeStore;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmployeeController {

    private final EmployeeStore store;

    public EmployeeController(EmployeeStore store) {
        this.store = store;
    }

    @GetMapping("/")
    public Map<String, String> root() {
        return Map.of("message", "Employee Management API", "docs", "/docs");
    }

    @GetMapping("/employees")
    public List<Employee> listEmployees() {
        return store.list();
    }

    @PostMapping("/employees")
    @ResponseStatus(HttpStatus.CREATED)
    public Employee createEmployee(@Valid @RequestBody EmployeeCreate employee) {
        return store.create(employee);
    }

    @GetMapping("/employees/{employee_id}")
    public Employee getEmployee(@PathVariable("employee_id") int employeeId) {
        return store.get(employeeId).orElseThrow(() -> new EmployeeNotFoundException(employeeId));
    }

    @PutMapping("/employees/{employee_id}")
    public Employee updateEmployee(
            @PathVariable("employee_id") int employeeId, @Valid @RequestBody EmployeeUpdate data) {
        return store.update(employeeId, data).orElseThrow(() -> new EmployeeNotFoundException(employeeId));
    }

    @DeleteMapping("/employees/{employee_id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable("employee_id") int employeeId) {
        if (!store.delete(employeeId)) {
            throw new EmployeeNotFoundException(employeeId);
        }
    }
}
