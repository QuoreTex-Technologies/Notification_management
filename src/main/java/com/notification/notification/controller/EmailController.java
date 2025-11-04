package com.notification.notification.controller;

import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import com.notification.notification.entity.EmailDetails;
import com.notification.notification.entity.SendEmailRequest;
import com.notification.notification.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/emails")
public class EmailController {

    private final EmailService emailService;
    private static final Logger logger = LoggerFactory.getLogger(EmailController.class);
    
    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }
    
    @PostMapping
    public ResponseEntity<Map<String, String>> saveEmailDetails(@RequestBody EmailDetails emailDetails) {
        Map<String, String> response = new HashMap<>();
        try {
            emailService.saveEmailDetails(emailDetails);
            response.put("message", "Email details saved successfully!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Failed to save email details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getEmailDetails(@PathVariable String id) {
        try {
            EmailDetails emailDetails = emailService.getEmailDetails(id);
            return ResponseEntity.ok(emailDetails);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Failed to fetch email details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmailDetails(@PathVariable String id, @RequestBody EmailDetails emailDetails) {
        try {
            EmailDetails updatedEmail = emailService.updateEmailDetails(id, emailDetails);
            return ResponseEntity.ok(updatedEmail);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Failed to update email details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteEmailDetails(@PathVariable String id) {
        Map<String, String> response = new HashMap<>();
        try {
            emailService.deleteEmailDetails(id);
            response.put("message", "Email details deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Failed to delete email details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping
    public ResponseEntity<List<EmailDetails>> getAllEmailDetails() {
        try {
            List<EmailDetails> emailDetails = emailService.getAllEmailDetails();
            return ResponseEntity.ok(emailDetails);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }

    @PostMapping("/send-template")
    public ResponseEntity<Map<String, String>> sendEmailWithTemplate(@RequestBody SendEmailRequest request) {
        Map<String, String> response = new HashMap<>();
        logger.info("Email Request received: templateName={}, to={}, variables={}",
                request.getTemplateName(), request.getTo(), request.getVariables());

        try {
            EmailDetails template = emailService.getEmailByTemplateName(request.getTemplateName());

            if (template == null) {
                logger.warn("Template not found: " + request.getTemplateName());
                response.put("message", "Template not found: " + request.getTemplateName());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            logger.info("Template fetched successfully: {}", template.getTemplateName());

            if (template.getApplicationDetails() == null) {
                response.put("message", "Application details not found for template");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            emailService.sendEmailWithTemplate(
                    template.getApplicationDetails(),
                    request.getTo(),
                    template.getTemplateName(),
                    template.getEmailBody(),
                    request.getVariables()
            );

            logger.info("Email sent successfully to {}", request.getTo());
            response.put("message", "Email sent successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error sending email", e);
            response.put("message", "Failed to send email: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}