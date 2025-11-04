package com.notification.notification.entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "full_application_details") // Changed to snake_case
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FullDetails {

     @Id
    
    private Long id;

    @ManyToOne
    @JoinColumn(name = "application_id") // Add FK relationship
    private ApplicationDetails applicationDetails;
    private String templateType;
    private String templateName;
    private String emailBody;
    private String smsBody;
    private String fromAddress; // Changed from 'from' as it's a reserved keyword
}