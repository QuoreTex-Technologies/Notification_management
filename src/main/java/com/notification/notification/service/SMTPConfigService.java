package com.notification.notification.service;

import com.notification.notification.entity.SMTPdetails;
import com.notification.notification.repository.SMTPConfigRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SMTPConfigService {
    
    private final SMTPConfigRepo configRepository;

    @Autowired
    public SMTPConfigService(SMTPConfigRepo configRepository) {
        this.configRepository = configRepository;
    }

    public SMTPdetails saveMailConfig(SMTPdetails config) {
        try {
            // Validate that applicationDetails is set
            if (config.getApplicationDetails() == null) {
                throw new RuntimeException("ApplicationDetails must be set for SMTP configuration");
            }
            return configRepository.save(config);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save mail config: " + e.getMessage(), e);
        }
    }

    public SMTPdetails getDetails(String id) {
        try {
            return configRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SMTP config not found with id: " + id));
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch SMTP config: " + e.getMessage(), e);
        }
    }

    public SMTPdetails updateMailConfig(String id, SMTPdetails newConfig) {
        try {
            return configRepository.findById(id).map(email -> {
                email.setApplicationDetails(newConfig.getApplicationDetails());
                email.setHost(newConfig.getHost());
                email.setPort(newConfig.getPort());
                email.setUsername(newConfig.getUsername());
                email.setPassword(newConfig.getPassword());
                email.setSmtpAuth(newConfig.isSmtpAuth());
                email.setStarttlsEnable(newConfig.isStarttlsEnable());
                email.setStarttlsRequired(newConfig.isStarttlsRequired());
                email.setActive(newConfig.isActive());
                return configRepository.save(email);
            }).orElseThrow(() -> new RuntimeException("SMTP config not found with id: " + id));
        } catch (Exception e) {
            throw new RuntimeException("Failed to update SMTP config: " + e.getMessage(), e);
        }
    }

    public void deleteMailConfig(String id) {
        try {
            if (!configRepository.existsById(id)) {
                throw new RuntimeException("SMTP config not found with id: " + id);
            }
            configRepository.deleteById(id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete SMTP config: " + e.getMessage(), e);
        }
    }

    public List<SMTPdetails> getAllSMTPDetails() {
        try {
            return configRepository.findAll();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch all SMTP details: " + e.getMessage(), e);
        }
    }

    public SMTPdetails getSMTPDetailsByApplicationId(int applicationId) {
        try {
            return configRepository.findByApplicationDetails_ApplicationId(applicationId)
                .orElseThrow(() -> new RuntimeException("SMTP config not found for applicationId: " + applicationId));
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch SMTP config by application ID: " + e.getMessage(), e);
        }
    }
}