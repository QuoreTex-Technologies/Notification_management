package com.notification.notification.service;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.notification.notification.entity.ApplicationDetails;
import com.notification.notification.entity.EmailDetails;
import com.notification.notification.entity.SMTPdetails;
import com.notification.notification.repository.EmailDetailsRepo;

@Service
@Transactional
public class EmailService {
    
    private final EmailDetailsRepo emailDetailsRepo;
    private final SMTPConfigService smtpService;

    @Autowired
    public EmailService(EmailDetailsRepo emailDetailsRepo, SMTPConfigService smtpService) {
        this.emailDetailsRepo = emailDetailsRepo;
        this.smtpService = smtpService;
    }

    public EmailDetails saveEmailDetails(EmailDetails emailDetails) {
        try {
            // Validate that applicationDetails is set
            if (emailDetails.getApplicationDetails() == null) {
                throw new RuntimeException("ApplicationDetails must be set for EmailDetails");
            }
            return emailDetailsRepo.save(emailDetails);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save email details: " + e.getMessage(), e);
        }
    }

    public EmailDetails getEmailDetails(String id) {
        try {
            return emailDetailsRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Email details not found with id: " + id));
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch email details: " + e.getMessage(), e);
        }
    }

    public EmailDetails updateEmailDetails(String id, EmailDetails emailDetails) {
        try {
            return emailDetailsRepo.findById(id).map(email -> {
                email.setApplicationDetails(emailDetails.getApplicationDetails());
                email.setTemplateType(emailDetails.getTemplateType());
                email.setTemplateName(emailDetails.getTemplateName());
                email.setEmailBody(emailDetails.getEmailBody());
                email.setSmsBody(emailDetails.getSmsBody());
                email.setActive(emailDetails.isActive());
                email.setFromAddress(emailDetails.getFromAddress());
                return emailDetailsRepo.save(email);
            }).orElseThrow(() -> new RuntimeException("Email details not found with id: " + id));
        } catch (Exception e) {
            throw new RuntimeException("Failed to update email details: " + e.getMessage(), e);
        }
    }

    public void deleteEmailDetails(String id) {
        try {
            if (!emailDetailsRepo.existsById(id)) {
                throw new RuntimeException("Email details not found with id: " + id);
            }
            emailDetailsRepo.deleteById(id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete email details: " + e.getMessage(), e);
        }
    }

    public List<EmailDetails> getAllEmailDetails() {
        try {
            return emailDetailsRepo.findAll();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch all email details: " + e.getMessage(), e);
        }
    }

   public EmailDetails getEmailByTemplateName(String templateName) {
    try {
        // If repository returns Optional
        Optional<EmailDetails> templateOptional = emailDetailsRepo.findByTemplateName(templateName);
        if (templateOptional.isPresent()) {
            return templateOptional.get();
        } else {
            throw new RuntimeException("Email template not found: " + templateName);
        }
    } catch (Exception e) {
        throw new RuntimeException("Failed to fetch email by template name: " + e.getMessage(), e);
    }
}

    private JavaMailSender createMailSender(SMTPdetails smtp) {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(smtp.getHost());
        mailSender.setPort(smtp.getPort());
        mailSender.setUsername(smtp.getUsername());
        mailSender.setPassword(smtp.getPassword());

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", String.valueOf(smtp.isSmtpAuth()));
        props.put("mail.smtp.starttls.enable", String.valueOf(smtp.isStarttlsEnable()));
        props.put("mail.smtp.starttls.required", String.valueOf(smtp.isStarttlsRequired()));
        props.put("mail.debug", "true");

        return mailSender;
    }

    public void sendEmailWithTemplate(ApplicationDetails applicationDetails, String to, String subject, String templateBody, Map<String, String> variables) {
        try {
            int applicationId = applicationDetails.getApplicationId();

            // 1️⃣ Get SMTP details using applicationId
            SMTPdetails smtp = smtpService.getSMTPDetailsByApplicationId(applicationId);

            // 2️⃣ Fill template with variables
            String finalBody = processTemplate(templateBody, variables);

            // 3️⃣ Create JavaMailSender dynamically
            JavaMailSender mailSender = createMailSender(smtp);

            // 4️⃣ Prepare and send email
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(smtp.getUsername()); // Set from address
            message.setTo(to);
            message.setSubject(subject);
            message.setText(finalBody);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }

    // Template processor
    public String processTemplate(String template, Map<String, String> variables) {
        String result = template;
        if (variables != null) {
            for (Map.Entry<String, String> entry : variables.entrySet()) {
                result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
            }
        }
        return result;
    }
}