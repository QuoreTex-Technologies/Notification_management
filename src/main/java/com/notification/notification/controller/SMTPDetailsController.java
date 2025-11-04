package com.notification.notification.controller;

import com.notification.notification.entity.SMTPdetails;
import com.notification.notification.service.SMTPConfigService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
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
@RequestMapping("/api/smtp")
public class SMTPDetailsController {

    private final SMTPConfigService smtpConfigService;

    public SMTPDetailsController(SMTPConfigService smtpConfigService) {
        this.smtpConfigService = smtpConfigService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> saveSMTPConfig(@RequestBody SMTPdetails config) {
        Map<String, String> response = new HashMap<>();
        try {
            smtpConfigService.saveMailConfig(config);
            response.put("message", "SMTP configuration saved successfully!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Failed to save SMTP configuration: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSMTPDetails(@PathVariable String id) {
        try {
            SMTPdetails smtpDetails = smtpConfigService.getDetails(id);
            return ResponseEntity.ok(smtpDetails);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Failed to fetch SMTP details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSMTPDetails(@PathVariable String id, @RequestBody SMTPdetails newConfig) {
        try {
            SMTPdetails updatedConfig = smtpConfigService.updateMailConfig(id, newConfig);
            return ResponseEntity.ok(updatedConfig);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Failed to update SMTP details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteSMTPDetails(@PathVariable String id) {
        Map<String, String> response = new HashMap<>();
        try {
            smtpConfigService.deleteMailConfig(id);
            response.put("message", "SMTP configuration deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Failed to delete SMTP configuration: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping
    public ResponseEntity<List<SMTPdetails>> getAllSMTPDetails() {
        try {
            List<SMTPdetails> smtpDetails = smtpConfigService.getAllSMTPDetails();
            return ResponseEntity.ok(smtpDetails);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }
}