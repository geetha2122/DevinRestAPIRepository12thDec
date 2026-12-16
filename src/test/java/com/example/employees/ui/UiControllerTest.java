package com.example.employees.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.employees.model.EmployeeCreate;
import com.example.employees.store.EmployeeStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UiControllerTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private EmployeeStore store;

    @BeforeEach
    void resetStore() {
        store.clear();
    }

    private ResponseEntity<String> postForm(String path, MultiValueMap<String, String> form) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        return rest.postForEntity(path, new HttpEntity<>(form, headers), String.class);
    }

    private MultiValueMap<String, String> employeeForm(String email, String salary) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("name", "Alice Smith");
        form.add("email", email);
        form.add("department", "Engineering");
        form.add("role", "Engineer");
        form.add("salary", salary);
        return form;
    }

    @Test
    void listShowsEmptyState() {
        String page = rest.getForObject("/ui", String.class);
        assertThat(page).contains("No employees yet");
    }

    @Test
    void listShowsEmployees() {
        store.create(new EmployeeCreate("Alice Smith", "alice@example.com", "Engineering", "Engineer", 95000.0));
        String page = rest.getForObject("/ui", String.class);
        assertThat(page).contains("Alice Smith").contains("95,000.00").contains("1 employee(s)");
    }

    @Test
    void addEmployeeThroughUi() {
        ResponseEntity<String> response = postForm("/ui/employees", employeeForm("alice@example.com", "95000"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Employee added with ID 1");
        assertThat(store.list()).hasSize(1);
        assertThat(store.list().get(0).email()).isEqualTo("alice@example.com");
    }

    @Test
    void addEmployeeShowsApiValidationError() {
        ResponseEntity<String> response = postForm("/ui/employees", employeeForm("not-an-email", "95000"));

        assertThat(response.getBody()).contains("API error 422").contains("email:");
        assertThat(store.list()).isEmpty();
    }

    @Test
    void updateAndDeleteEmployeeThroughUi() {
        int id = store.create(
                new EmployeeCreate("Alice Smith", "alice@example.com", "Engineering", "Engineer", 95000.0)).id();

        postForm("/ui/employees/" + id, employeeForm("alice@corp.example.com", "100000"));
        assertThat(store.get(id)).hasValueSatisfying(e -> {
            assertThat(e.email()).isEqualTo("alice@corp.example.com");
            assertThat(e.salary()).isEqualTo(100000.0);
        });

        String page = postForm("/ui/employees/" + id + "/delete", new LinkedMultiValueMap<>()).getBody();
        assertThat(page).contains("Confirm deletion of employee " + id + " first");
        assertThat(store.get(id)).as("delete requires confirmation").isPresent();

        MultiValueMap<String, String> confirm = new LinkedMultiValueMap<>();
        confirm.add("confirm", "true");
        assertThat(postForm("/ui/employees/" + id + "/delete", confirm).getBody()).contains("Employee deleted");
        assertThat(store.get(id)).isEmpty();
    }

    @Test
    void managePageShowsSelectedEmployee() {
        store.create(new EmployeeCreate("Alice Smith", "alice@example.com", "Engineering", "Engineer", 95000.0));
        int bob = store.create(
                new EmployeeCreate("Bob Jones", "bob@example.com", "Sales", "Manager", 80000.0)).id();

        String page = rest.getForObject("/ui?tab=manage&id=" + bob, String.class);
        assertThat(page).contains("Delete employee " + bob).contains("value=\"bob@example.com\"");
    }
}
