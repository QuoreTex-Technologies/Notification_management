package com.notification.notification.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.notification.notification.entity.ApplicationDetails;

public interface ApplicationDetailsRepo extends JpaRepository<ApplicationDetails,String>{
    
}
