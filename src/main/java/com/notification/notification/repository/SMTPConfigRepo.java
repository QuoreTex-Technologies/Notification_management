package com.notification.notification.repository;

import com.notification.notification.entity.SMTPdetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface SMTPConfigRepo extends JpaRepository<SMTPdetails, String> {
    
    // Option 1: Use the relationship path
    Optional<SMTPdetails> findByApplicationDetails_ApplicationId(int applicationId);
    
    // Option 2: Use @Query for more control
    @Query("SELECT s FROM SMTPdetails s WHERE s.applicationDetails.applicationId = :applicationId")
    Optional<SMTPdetails> findByApplicationId(@Param("applicationId") int applicationId);
    
    // Option 3: Find by ApplicationDetails ID
    Optional<SMTPdetails> findByApplicationDetails_Id(String applicationDetailsId);
}