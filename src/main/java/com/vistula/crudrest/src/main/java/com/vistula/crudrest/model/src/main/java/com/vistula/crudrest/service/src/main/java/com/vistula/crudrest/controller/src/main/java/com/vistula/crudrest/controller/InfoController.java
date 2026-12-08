package com.vistula.crudrest.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class InfoController {

    @GetMapping("/api/info")
    public Map<String, String> info() {
        return Map.of(
                "studentId", "79833",
                "applicationName", "First Java CRUD REST API",
                "version", "1.0.0"
        );
    }
}
