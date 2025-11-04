package com.notification.notification.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Entity

@Table(name = "push_details")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PushNotificationDetails {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    private String id;

    @ManyToOne
    @JoinColumn(name = "application_id")
    private ApplicationDetails applicationDetails;

    private String fcmServerKey;   // FCM key per project
    private boolean active;
}
