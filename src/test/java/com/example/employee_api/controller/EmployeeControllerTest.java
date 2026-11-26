package com.example.employee_api.controller;

import com.example.employee_api.JwtTestHelper;
import com.example.employee_api.model.Employee;
import com.example.employee_api.repository.EmployeeRepository;
import com.example.employee_api.security.JwtAuthenticationFilter;
import com.example.employee_api.security.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@ActiveProfiles("test")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    // ✅ Test GET all employees
    @Test
    void shouldReturnAllEmployees() throws Exception {
        when(repository.findAll()).thenReturn(List.of(
                new Employee(1L, "Alice", "HR", 50000),
                new Employee(2L, "Bob", "IT", 60000)
        ));

        mockMvc.perform(get("/api/employees")
                        .header(HttpHeaders.AUTHORIZATION, JwtTestHelper.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Alice"));
    }

    // ✅ Test GET by ID
    @Test
    void shouldReturnEmployeeById() throws Exception {
        Employee employee = new Employee(1L, "Charlie", "Marketing", 80000);
        when(repository.findById(1L)).thenReturn(Optional.of(employee));

        mockMvc.perform(get("/api/employees/1")
                        .header(HttpHeaders.AUTHORIZATION, JwtTestHelper.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Charlie"))
                .andExpect(jsonPath("$.department").value("Marketing"));
    }

    // ✅ Test GET by ID - Not Found
    @Test
    void shouldReturnNotFoundWhenEmployeeDoesNotExist() throws Exception {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/employees/99")
                        .header(HttpHeaders.AUTHORIZATION, JwtTestHelper.bearer()))
                .andExpect(status().isNotFound());
    }

    // ✅ Test POST - Create employee
    @Test
    void shouldCreateEmployee() throws Exception {
        Employee employee = new Employee(null, "Eve", "Finance", 70000);
        Employee saved = new Employee(1L, "Eve", "Finance", 70000);
        when(repository.save(any(Employee.class))).thenReturn(saved);

        mockMvc.perform(post("/api/employees")
                        .header(HttpHeaders.AUTHORIZATION, JwtTestHelper.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Eve"))
                .andExpect(jsonPath("$.department").value("Finance"));
    }

    // ✅ Test PUT - Update employee
    @Test
    void shouldUpdateEmployee() throws Exception {
        Employee existing = new Employee(1L, "David", "Sales", 65000);
        Employee updated = new Employee(1L, "David Smith", "Sales", 70000);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Employee.class))).thenReturn(updated);

        mockMvc.perform(put("/api/employees/1")
                        .header(HttpHeaders.AUTHORIZATION, JwtTestHelper.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("David Smith"))
                .andExpect(jsonPath("$.salary").value(70000.0));
    }

    // ✅ Test DELETE
    @Test
    void shouldDeleteEmployee() throws Exception {
        Employee employee = new Employee(1L, "Emma", "Legal", 72000);
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        doNothing().when(repository).delete(employee);

        mockMvc.perform(delete("/api/employees/1")
                        .header(HttpHeaders.AUTHORIZATION, JwtTestHelper.bearer()))
                .andExpect(status().isNoContent());
    }

    // ✅ Test DELETE - Not Found
    @Test
    void shouldReturnNotFoundWhenDeletingNonexistentEmployee() throws Exception {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/employees/99")
                        .header(HttpHeaders.AUTHORIZATION, JwtTestHelper.bearer()))
                .andExpect(status().isNotFound());
    }

    // ✅ Unauthenticated requests are rejected with JSON 401
    @Test
    void shouldRejectRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void shouldRejectRequestWithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/employees")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectRequestWithExpiredToken() throws Exception {
        mockMvc.perform(get("/api/employees")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + JwtTestHelper.expiredToken()))
                .andExpect(status().isUnauthorized());
    }
}
