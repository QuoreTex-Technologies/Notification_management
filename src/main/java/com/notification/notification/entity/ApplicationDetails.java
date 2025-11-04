package com.notification.notification.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "application_details")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApplicationDetails {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, length = 36)
    private String id;

    private int applicationId;
    private String applicationName;
    private boolean isActive;
    
    @OneToMany(mappedBy = "applicationDetails", cascade = CascadeType.ALL)
    private List<EmailDetails> emailDetailsList;
    
    @OneToMany(mappedBy = "applicationDetails", cascade = CascadeType.ALL)
    private List<SMTPdetails> smtpDetailsList;
}