package com.notification.notification.service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PushNotificationConsumer {

    @Autowired
    private PushNotificationService pushService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consume(NotificationMessage msg) {

        if (!msg.getChannel().equalsIgnoreCase("PUSH")) {
            return; // skip if not push
        }

        System.out.println("📥 Received PUSH: " + msg);

        pushService.sendPush(msg);

        System.out.println("✅ Push sent to " + msg.getTo());
    }
}
