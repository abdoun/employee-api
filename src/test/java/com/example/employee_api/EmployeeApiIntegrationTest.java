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

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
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

    // ✅ Test: Create employee (POST)
    @Test
    public void testCreateEmployee() {
        Employee employee = new Employee(null, "Alice", "HR", 60000.0);
        ResponseEntity<Employee> response =
                restTemplate.postForEntity(baseUrl, employee, Employee.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Alice");
    }

    // ✅ Test: Get all employees (GET)
    @Test
    public void testGetAllEmployees() {
        repository.save(new Employee(null, "Bob", "IT", 70000.0));
        repository.save(new Employee(null, "Eve", "Finance", 80000.0));

        ResponseEntity<Employee[]> response =
                restTemplate.getForEntity(baseUrl, Employee[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<Employee> employees = Arrays.asList(response.getBody());
        assertThat(employees).hasSize(2);
    }

    // ✅ Test: Get employee by ID (GET /{id})
    @Test
    public void testGetEmployeeById() {
        Employee saved = repository.save(new Employee(null, "Charlie", "Marketing", 90000.0));

        ResponseEntity<Employee> response =
                restTemplate.getForEntity(baseUrl + "/" + saved.getId(), Employee.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Charlie");
    }

    // ✅ Test: Update employee (PUT)
    @Test
    public void testUpdateEmployee() {
        Employee saved = repository.save(new Employee(null, "David", "Sales", 65000.0));

        Employee updated = new Employee(null, "David Smith", "Sales", 70000.0);
        HttpHeaders headers = new HttpHeaders();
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

        restTemplate.delete(baseUrl + "/" + saved.getId());

        boolean exists = repository.existsById(saved.getId());
        assertThat(exists).isFalse();
    }
}
