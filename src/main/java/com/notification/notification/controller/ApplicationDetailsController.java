package com.notification.notification.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.notification.notification.entity.ApplicationDetails;
import com.notification.notification.service.ApplicationService;

import java.util.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/applications")
public class ApplicationDetailsController {
    
    private final ApplicationService applicationService;
    
    public ApplicationDetailsController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> saveApplicationDetails(@RequestBody ApplicationDetails details) {
        Map<String, String> response = new HashMap<>();
        try {
            applicationService.saveApplicationDetails(details);
            response.put("message", "Application details saved successfully!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Failed to save application details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDetails(@PathVariable String id) {
        try {
            ApplicationDetails details = applicationService.getDetails(id);
            return ResponseEntity.ok(details);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Failed to fetch application details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateApplicationDetails(@PathVariable String id, @RequestBody ApplicationDetails entity) {
        try {
            ApplicationDetails updatedDetails = applicationService.updateApplicationDetails(id, entity);
            return ResponseEntity.ok(updatedDetails);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Failed to update application details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteApplication(@PathVariable String id) {
        Map<String, String> response = new HashMap<>();
        try {
            applicationService.deleteApplicationDetails(id);
            response.put("message", "Application deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Failed to delete application details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping
    public ResponseEntity<List<ApplicationDetails>> getAllApplicationDetails() {
        try {
            List<ApplicationDetails> applications = applicationService.getAllApplicationDetails();
            return ResponseEntity.ok(applications);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }
}