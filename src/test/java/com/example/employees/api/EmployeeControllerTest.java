package com.example.employees.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.employees.store.EmployeeStore;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerTest {

    private static final Map<String, Object> VALID_EMPLOYEE = Map.of(
            "name", "Alice Smith",
            "email", "alice@example.com",
            "department", "Engineering",
            "role", "Software Engineer",
            "salary", 95000.0);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EmployeeStore store;

    @Autowired
    private ObjectMapper mapper;

    @BeforeEach
    void resetStore() {
        // Give each test a fresh store so results don't depend on test order.
        store.clear();
    }

    private Map<String, Object> employee(Map<String, Object> overrides) {
        Map<String, Object> payload = new LinkedHashMap<>(VALID_EMPLOYEE);
        payload.putAll(overrides);
        return payload;
    }

    private Map<?, ?> createEmployee(Map<String, Object> overrides) throws Exception {
        String body = mvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(employee(overrides))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readValue(body, Map.class);
    }

    @Test
    void root() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.docs").value("/docs"));
    }

    @Test
    void createEmployee() throws Exception {
        Map<?, ?> employee = createEmployee(Map.of());
        assertThat(employee.get("id")).isEqualTo(1);
        assertThat(employee.get("name")).isEqualTo("Alice Smith");
        assertThat(employee.get("email")).isEqualTo("alice@example.com");
    }

    @Test
    void listEmployees() throws Exception {
        createEmployee(Map.of());
        createEmployee(Map.of("name", "Bob Jones", "email", "bob@example.com"));

        mvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Alice Smith"))
                .andExpect(jsonPath("$[1].name").value("Bob Jones"));
    }

    @Test
    void getEmployee() throws Exception {
        Map<?, ?> created = createEmployee(Map.of());
        mvc.perform(get("/employees/{id}", created.get("id")))
                .andExpect(status().isOk())
                .andExpect(content().json(mapper.writeValueAsString(created), true));
    }

    @Test
    void getEmployeeNotFound() throws Exception {
        mvc.perform(get("/employees/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail", containsString("not found")));
    }

    @Test
    void getEmployeeInvalidId() throws Exception {
        mvc.perform(get("/employees/abc"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void updateEmployee() throws Exception {
        Map<?, ?> created = createEmployee(Map.of());
        mvc.perform(put("/employees/{id}", created.get("id"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\": \"Senior Engineer\", \"salary\": 120000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("Senior Engineer"))
                .andExpect(jsonPath("$.salary").value(120000.0))
                .andExpect(jsonPath("$.name").value(created.get("name")));
    }

    @Test
    void updateEmployeeValidation() throws Exception {
        Map<?, ?> created = createEmployee(Map.of());
        mvc.perform(put("/employees/{id}", created.get("id"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salary\": -1}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail[*].loc[-1]", hasItem("salary")));
    }

    @Test
    void updateEmployeeNotFound() throws Exception {
        mvc.perform(put("/employees/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Nobody\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteEmployee() throws Exception {
        Map<?, ?> created = createEmployee(Map.of());
        mvc.perform(delete("/employees/{id}", created.get("id")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/employees/{id}", created.get("id")))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteEmployeeNotFound() throws Exception {
        mvc.perform(delete("/employees/999"))
                .andExpect(status().isNotFound());
    }

    static Stream<Arguments> invalidPayloads() {
        return Stream.of(
                Arguments.of(Map.of("email", "not-an-email"), "email"),
                Arguments.of(Map.of("email", "user@localhost"), "email"),
                Arguments.of(Map.of("salary", 0), "salary"),
                Arguments.of(Map.of("salary", -500), "salary"),
                Arguments.of(Map.of("name", ""), "name"),
                Arguments.of(Map.of("name", "x".repeat(101)), "name"),
                Arguments.of(Map.of("department", ""), "department"));
    }

    @ParameterizedTest
    @MethodSource("invalidPayloads")
    void createEmployeeValidation(Map<String, Object> overrides, String expectedField) throws Exception {
        mvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(employee(overrides))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail[*].loc[1]", hasItem(expectedField)));
    }

    @Test
    void createEmployeeMissingField() throws Exception {
        Map<String, Object> payload = employee(Map.of());
        payload.remove("email");
        mvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(payload)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail[*].loc[1]", hasItem("email")));
    }

    @ParameterizedTest
    @MethodSource("nonTextValues")
    void createEmployeeRejectsNonTextStrings(Object value) throws Exception {
        mvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(employee(Map.of("name", value)))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail[0].loc[1]").value("name"));
    }

    static Stream<Object> nonTextValues() {
        return Stream.of(123, 1.5, true);
    }

    @Test
    void createEmployeeMalformedJson() throws Exception {
        mvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void openApiDocumentationGenerated() throws Exception {
        mvc.perform(get("/openapi.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Employee Management API"))
                .andExpect(jsonPath("$.paths", hasKey("/employees")))
                .andExpect(jsonPath("$.paths", hasKey("/employees/{employee_id}")));
        String swaggerUi = mvc.perform(get("/docs"))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        mvc.perform(get(swaggerUi))
                .andExpect(status().isOk());
    }
}
