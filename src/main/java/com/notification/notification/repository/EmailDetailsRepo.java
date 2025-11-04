package com.notification.notification.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.notification.notification.entity.EmailDetails;

public interface EmailDetailsRepo extends JpaRepository<EmailDetails, String>{
    Optional<EmailDetails> findByTemplateName(String templateName);
}
