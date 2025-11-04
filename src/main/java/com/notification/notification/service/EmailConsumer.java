package com.notification.notification.service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.notification.notification.config.RabbitMQConfig;
import com.notification.notification.entity.EmailDetails;
import com.notification.notification.entity.SendEmailRequest;

@Service
public class EmailConsumer {

    @Autowired
    private EmailService emailService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consumeMessage(SendEmailRequest request) {

        System.out.println("Consumed from Queue : " + request);

        EmailDetails template = emailService.getEmailByTemplateName(request.getTemplateName());

        if (template == null) {
            System.out.println("Template not found for name: " + request.getTemplateName());
            return;
        }

        emailService.sendEmailWithTemplate(
                template.getApplicationDetails(),
                request.getTo(),
                template.getTemplateName(),
                template.getEmailBody(),
                request.getVariables()
        );

        System.out.println("Email send triggered from Consumer...");
    }
}
