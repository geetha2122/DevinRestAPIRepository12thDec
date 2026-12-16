package com.example.employees.ui;

import com.example.employees.model.Employee;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Server-rendered web UI to list, add, update and delete employees via the REST API. */
@Controller
@RequestMapping("/ui")
public class UiController {

    private final EmployeeApiClient api;
    private final ObjectMapper mapper;

    public UiController(EmployeeApiClient api, ObjectMapper mapper) {
        this.api = api;
        this.mapper = mapper;
    }

    @GetMapping
    public String index(
            @RequestParam(defaultValue = "list") String tab,
            @RequestParam(required = false) Integer id,
            Model model) {
        List<Employee> employees = List.of();
        try {
            employees = api.list();
        } catch (RuntimeException e) {
            model.addAttribute("error", describe(e));
        }
        Optional<Employee> selected = employees.stream()
                .filter(e -> id == null || e.id() == id)
                .findFirst();
        model.addAttribute("tab", tab);
        model.addAttribute("apiUrl", api.baseUrl());
        model.addAttribute("employees", employees);
        model.addAttribute("selected", selected.orElse(null));
        return "ui";
    }

    @PostMapping("/employees")
    public String add(@ModelAttribute EmployeeForm form, RedirectAttributes redirect) {
        try {
            Employee created = api.create(form.toPayload());
            redirect.addFlashAttribute("success", "Employee added with ID " + created.id());
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", describe(e));
        }
        redirect.addAttribute("tab", "add");
        return "redirect:/ui";
    }

    @PostMapping("/employees/{id}")
    public String update(@PathVariable int id, @ModelAttribute EmployeeForm form, RedirectAttributes redirect) {
        try {
            api.update(id, form.toPayload());
            redirect.addFlashAttribute("success", "Employee updated");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", describe(e));
        }
        redirect.addAttribute("tab", "manage");
        redirect.addAttribute("id", id);
        return "redirect:/ui";
    }

    @PostMapping("/employees/{id}/delete")
    public String delete(
            @PathVariable int id,
            @RequestParam(defaultValue = "false") boolean confirm,
            RedirectAttributes redirect) {
        redirect.addAttribute("tab", "manage");
        if (!confirm) {
            redirect.addFlashAttribute("error", "Confirm deletion of employee " + id + " first");
            redirect.addAttribute("id", id);
            return "redirect:/ui";
        }
        try {
            api.delete(id);
            redirect.addFlashAttribute("success", "Employee deleted");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", describe(e));
        }
        return "redirect:/ui";
    }

    private String describe(RuntimeException e) {
        if (e instanceof RestClientResponseException response) {
            return "API error " + response.getStatusCode().value() + ": " + detail(response);
        }
        if (e instanceof ResourceAccessException) {
            return "Cannot reach API at " + api.baseUrl() + ": " + e.getMessage();
        }
        return "Unexpected error: " + e.getMessage();
    }

    private String detail(RestClientResponseException response) {
        String body = response.getResponseBodyAsString();
        try {
            JsonNode detail = mapper.readTree(body).path("detail");
            if (detail.isTextual()) {
                return detail.asText();
            }
            if (detail.isArray()) {
                StringBuilder message = new StringBuilder();
                for (JsonNode error : detail) {
                    JsonNode loc = error.path("loc");
                    String field = loc.isArray() && !loc.isEmpty() ? loc.get(loc.size() - 1).asText() : "";
                    if (!message.isEmpty()) {
                        message.append("; ");
                    }
                    message.append(field).append(": ").append(error.path("msg").asText());
                }
                return message.toString();
            }
        } catch (JsonProcessingException ignored) {
            // Fall back to the raw response body.
        }
        return body;
    }
}
