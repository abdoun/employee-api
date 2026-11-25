package com.example.employee_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ApiInfoController {

    // Root URL now returns a clear response instead of the Whitelabel 404 page.
    @GetMapping({"/", "/health"})
    public Map<String, String> info() {
        return Map.of(
                "status", "UP",
                "message", "Employee API is running well",
                "api", "/api/employees"
        );
    }
}
