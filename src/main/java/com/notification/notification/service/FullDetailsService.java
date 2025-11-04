package com.notification.notification.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.notification.notification.entity.ApplicationDetails;
import com.notification.notification.entity.EmailDetails;
import com.notification.notification.entity.FullDetails;
import com.notification.notification.entity.SMTPdetails;
import com.notification.notification.repository.ApplicationDetailsRepo;
import com.notification.notification.repository.EmailDetailsRepo;
import com.notification.notification.repository.SMTPConfigRepo;

@Service
@Transactional
public class FullDetailsService {

    @Autowired
    private ApplicationDetailsRepo applicationRepo;

    @Autowired
    private SMTPConfigRepo smtpRepo;

    @Autowired
    private EmailDetailsRepo emailRepo;

    public List<FullDetails> getAllFullDetails() {
        try {
            List<ApplicationDetails> apps = applicationRepo.findAll();
            List<SMTPdetails> smtps = smtpRepo.findAll();
            List<EmailDetails> emails = emailRepo.findAll();

            List<FullDetails> result = new ArrayList<>();

            for (ApplicationDetails app : apps) {
                FullDetails dto = new FullDetails();
                
                // Set application details
                dto.setApplicationDetails(app);
                
                // Find matching SMTP configuration and set password
                smtps.stream()
                        .filter(smtp -> smtp.getApplicationDetails() != null && 
                                       smtp.getApplicationDetails().getId().equals(app.getId()))
                        .findFirst()
                       ;

                // Find matching email details
                emails.stream()
                        .filter(email -> email.getApplicationDetails() != null && 
                                        email.getApplicationDetails().getId().equals(app.getId()))
                        .findFirst()
                        .ifPresent(email -> {
                            dto.setTemplateType(email.getTemplateType());
                            dto.setTemplateName(email.getTemplateName());
                            dto.setEmailBody(email.getEmailBody());
                            dto.setSmsBody(email.getSmsBody());
                            dto.setFromAddress(email.getFromAddress());
                        });

                result.add(dto);
            }

            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch full details: " + e.getMessage(), e);
        }
    }
}