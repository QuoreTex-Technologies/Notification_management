package com.notification.notification.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.notification.notification.entity.FullDetails;
import com.notification.notification.service.FullDetailsService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.ArrayList;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class FullDetailsController {

    private final FullDetailsService fullDetailsService;

    public FullDetailsController(FullDetailsService fullDetailsService) {
        this.fullDetailsService = fullDetailsService;
    }

    @GetMapping("/full-details")
    public ResponseEntity<List<FullDetails>> getAllDetails() {
        try {
            List<FullDetails> fullDetails = fullDetailsService.getAllFullDetails();
            return ResponseEntity.ok(fullDetails);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }
}