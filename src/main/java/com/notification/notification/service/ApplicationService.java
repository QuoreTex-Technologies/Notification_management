package com.notification.notification.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.notification.notification.entity.ApplicationDetails;
import com.notification.notification.repository.ApplicationDetailsRepo;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationDetailsRepo applicationDetailsRepository;

   
    public ApplicationService(ApplicationDetailsRepo applicationDetailsRepository) {
        this.applicationDetailsRepository = applicationDetailsRepository;
    }

    public ApplicationDetails saveApplicationDetails(ApplicationDetails config) {
        try {
            return applicationDetailsRepository.save(config);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save application details: " + e.getMessage(), e);
        }
    }

    public ApplicationDetails getDetails(String id) {
        try {
            return applicationDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application details not found with id: " + id));
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch application details: " + e.getMessage(), e);
        }
    }

    public ApplicationDetails updateApplicationDetails(String id, ApplicationDetails config) {
        try {
            return applicationDetailsRepository.findById(id).map(existingConfig -> {
                existingConfig.setApplicationId(config.getApplicationId());
                existingConfig.setApplicationName(config.getApplicationName());
                existingConfig.setActive(config.isActive());
                return applicationDetailsRepository.save(existingConfig);
            }).orElseThrow(() -> new RuntimeException("Application details not found with id: " + id));
        } catch (Exception e) {
            throw new RuntimeException("Failed to update application details: " + e.getMessage(), e);
        }
    }

    public void deleteApplicationDetails(String id) {
        try {
            if (!applicationDetailsRepository.existsById(id)) {
                throw new RuntimeException("Application details not found with id: " + id);
            }
            applicationDetailsRepository.deleteById(id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete application details: " + e.getMessage(), e);
        }
    }

    public List<ApplicationDetails> getAllApplicationDetails() {
        try {
            return applicationDetailsRepository.findAll();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch all application details: " + e.getMessage(), e);
        }
    }
}