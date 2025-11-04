package com.notification.notification.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.notification.notification.entity.FullDetails;


public interface FullDetailsRepo extends JpaRepository<FullDetails, Long> {

    
}