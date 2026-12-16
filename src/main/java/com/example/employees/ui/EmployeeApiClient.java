package com.example.employees.ui;

import com.example.employees.model.Employee;
import java.util.List;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** HTTP client the web UI uses to talk to the employee REST API. */
@Component
public class EmployeeApiClient {

    private static final ParameterizedTypeReference<List<Employee>> EMPLOYEE_LIST = new ParameterizedTypeReference<>() { };

    private final Environment environment;
    private final RestClient.Builder builder;
    private volatile RestClient client;
    private volatile String baseUrl;

    public EmployeeApiClient(Environment environment, RestClient.Builder builder) {
        this.environment = environment;
        this.builder = builder;
    }

    /** Uses {@code ui.api-url} if set, otherwise this application's own port. */
    public String baseUrl() {
        if (baseUrl == null) {
            String configured = environment.getProperty("ui.api-url", "");
            if (configured.isBlank()) {
                String port = environment.getProperty("local.server.port",
                        environment.getProperty("server.port", "8000"));
                configured = "http://localhost:" + port;
            }
            baseUrl = configured.replaceAll("/+$", "");
        }
        return baseUrl;
    }

    public List<Employee> list() {
        return client().get().uri("/employees").retrieve().body(EMPLOYEE_LIST);
    }

    public Employee create(Map<String, Object> payload) {
        return client().post().uri("/employees").body(payload).retrieve().body(Employee.class);
    }

    public Employee update(int employeeId, Map<String, Object> payload) {
        return client().put().uri("/employees/{id}", employeeId).body(payload).retrieve().body(Employee.class);
    }

    public void delete(int employeeId) {
        client().delete().uri("/employees/{id}", employeeId).retrieve().toBodilessEntity();
    }

    private RestClient client() {
        if (client == null) {
            client = builder.baseUrl(baseUrl()).build();
        }
        return client;
    }
}
