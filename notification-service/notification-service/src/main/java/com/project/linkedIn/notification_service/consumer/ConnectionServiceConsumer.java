package com.project.linkedIn.notification_service.consumer;


import com.project.linkedIn.connection_service.event.AcceptConnectionRequestEvent;
import com.project.linkedIn.connection_service.event.SendConnectionRequestEvent;
import com.project.linkedIn.notification_service.service.SendNotificationService;
import com.project.linkedIn.posts_service.event.PostCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ConnectionServiceConsumer {

    private final SendNotificationService sendNotificationService;

    public ConnectionServiceConsumer(SendNotificationService sendNotificationService) {
        this.sendNotificationService = sendNotificationService;
    }

    @KafkaListener(topics = "accept-connection-request-topic")
    public void handleAcceptConnectionRequest(AcceptConnectionRequestEvent acceptConnectionRequestEvent) {

        String message="youur connection request has been accepted by "+acceptConnectionRequestEvent.getReceiverId();
        sendNotificationService.sendNotification(acceptConnectionRequestEvent.getSenderId(),message);

    }
    @KafkaListener(topics = "send-connection-request-topic")
    public void handleSendConnectionRequest(SendConnectionRequestEvent sendConnectionRequestEvent) {
 String message="youuu have received connection req from user with userId :%d"+sendConnectionRequestEvent.getSenderId();
 sendNotificationService.sendNotification(sendConnectionRequestEvent.getReceiverId(),message);

    }
}
