package com.example.employee_api;

import com.example.employee_api.model.Employee;
import com.example.employee_api.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class EmployeeApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private EmployeeRepository repository;

    private String baseUrl;

    @BeforeEach
    public void setUp() {
        repository.deleteAll();
        baseUrl = "http://localhost:" + port + "/api/employees";
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, JwtTestHelper.bearer());
        return headers;
    }

    // ✅ Test: Create employee (POST)
    @Test
    public void testCreateEmployee() {
        Employee employee = new Employee(null, "Alice", "HR", 60000.0);
        HttpHeaders headers = authHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<Employee> response = restTemplate.exchange(
                baseUrl, HttpMethod.POST, new HttpEntity<>(employee, headers), Employee.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Alice");
    }

    // ✅ Test: Get all employees (GET)
    @Test
    public void testGetAllEmployees() {
        repository.save(new Employee(null, "Bob", "IT", 70000.0));
        repository.save(new Employee(null, "Eve", "Finance", 80000.0));

        ResponseEntity<Employee[]> response = restTemplate.exchange(
                baseUrl, HttpMethod.GET, new HttpEntity<>(authHeaders()), Employee[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<Employee> employees = Arrays.asList(response.getBody());
        assertThat(employees).hasSize(2);
    }

    // ✅ Test: Get employee by ID (GET /{id})
    @Test
    public void testGetEmployeeById() {
        Employee saved = repository.save(new Employee(null, "Charlie", "Marketing", 90000.0));

        ResponseEntity<Employee> response = restTemplate.exchange(
                baseUrl + "/" + saved.getId(), HttpMethod.GET,
                new HttpEntity<>(authHeaders()), Employee.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Charlie");
    }

    // ✅ Test: Update employee (PUT)
    @Test
    public void testUpdateEmployee() {
        Employee saved = repository.save(new Employee(null, "David", "Sales", 65000.0));

        Employee updated = new Employee(null, "David Smith", "Sales", 70000.0);
        HttpHeaders headers = authHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Employee> request = new HttpEntity<>(updated, headers);

        ResponseEntity<Employee> response =
                restTemplate.exchange(baseUrl + "/" + saved.getId(), HttpMethod.PUT, request, Employee.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getName()).isEqualTo("David Smith");
        assertThat(response.getBody().getSalary()).isEqualTo(70000.0);
    }

    // ✅ Test: Delete employee (DELETE)
    @Test
    public void testDeleteEmployee() {
        Employee saved = repository.save(new Employee(null, "Emma", "Legal", 72000.0));

        restTemplate.exchange(baseUrl + "/" + saved.getId(), HttpMethod.DELETE,
                new HttpEntity<>(authHeaders()), Void.class);

        boolean exists = repository.existsById(saved.getId());
        assertThat(exists).isFalse();
    }

    // ✅ Missing, invalid and expired tokens are rejected with 401
    @Test
    public void shouldRejectRequestWithoutToken() {
        ResponseEntity<String> response = restTemplate.getForEntity(baseUrl, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).contains("Unauthorized");
    }

    @Test
    public void shouldRejectRequestWithInvalidToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt");

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl, HttpMethod.GET, new HttpEntity<>(headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    public void shouldRejectRequestWithExpiredToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + JwtTestHelper.expiredToken());

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl, HttpMethod.GET, new HttpEntity<>(headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    // ✅ Status endpoints stay public
    @Test
    public void shouldAllowHealthAndRootWithoutToken() {
        assertThat(restTemplate.getForEntity("http://localhost:" + port + "/health", String.class)
                .getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(restTemplate.getForEntity("http://localhost:" + port + "/", String.class)
                .getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
