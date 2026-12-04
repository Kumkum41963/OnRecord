package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import org.springframework.web.bind.annotation.RequestParam;


@RestController  // this tells spring that this class handles REST API
public class HealthController {
    
    @GetMapping("/api/health") // maps an HTTP req. to a method
    public Map<String, String> healthCheck() {
        // creates key-value pair that spring converts to JSON 
        return Map.of(
            "status", "UP",
            "message", "SplitFair backend is running!"
        );
    }
    
}
