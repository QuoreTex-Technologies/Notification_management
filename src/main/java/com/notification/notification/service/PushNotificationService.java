package com.notification.notification.service;

import com.notification.notification.entity.PushNotificationDetails;
import com.notification.notification.repository.PushDetailsRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@Service
@Transactional
public class PushNotificationService {

    @Autowired
    private PushDetailsRepo pushRepo;

    //  Get push config by application ID
    public PushNotificationDetails getConfig(int appId) {
        return pushRepo.findByApplicationDetails_ApplicationId(appId)
                .orElseThrow(() -> new RuntimeException("Push config not found for applicationId: " + appId));
    }


    //  Main method called by PushConsumer
    public void sendPush(NotificationMessage msg) {

        //  load Firebase key for the specific project
        PushNotificationDetails config = getConfig(msg.getApplicationId());

        if (!config.isActive()) {
            throw new RuntimeException("Push notifications disabled for app: " + msg.getApplicationId());
        }

        //  Process template variables (if any)
        String processedBody = processTemplate(msg.getBody(), msg.getVariables());
        String processedTitle = processTemplate(msg.getTitle(), msg.getVariables());

        // 3Send push
        String fcmResponse = callFCMApi(
                config.getFcmServerKey(),
                msg.getTo(),
                processedTitle,
                processedBody
        );

        System.out.println("✅ PUSH SENT → " + fcmResponse);
    }


    // Template variable replacement
    private String processTemplate(String content, Map<String, String> vars) {
        if (vars == null || vars.isEmpty()) return content;

        String result = content;
        for (var entry : vars.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }


    // Send HTTP POST request to FCM server
    private String callFCMApi(String serverKey, String to, String title, String body) {

        try {
            HttpClient client = HttpClient.newHttpClient();

            String jsonPayload = """
            {
                "to": "%s",
                "notification": {
                    "title": "%s",
                    "body": "%s"
                },
                "data": {
                    "click_action": "FLUTTER_NOTIFICATION_CLICK"
                }
            }
            """.formatted(to, title, body);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://fcm.googleapis.com/fcm/send"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "key=" + serverKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            return response.body();

        } catch (Exception e) {
            throw new RuntimeException("Failed to send FCM push: " + e.getMessage(), e);
        }
    }
}
