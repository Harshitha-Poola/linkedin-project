package com.project.linkedIn.notification_service.consumer;


import com.project.linkedIn.notification_service.clients.ConnectionClient;
import com.project.linkedIn.notification_service.dto.PersonDto;
import com.project.linkedIn.notification_service.entity.Notification;
import com.project.linkedIn.notification_service.repository.NotificationRepository;
import com.project.linkedIn.notification_service.service.SendNotificationService;
import com.project.linkedIn.posts_service.event.PostCreatedEvent;
import com.project.linkedIn.posts_service.event.PostLikedEvent;
import jakarta.persistence.Entity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;


@Slf4j
@Service
public class PostsServiceConsumer {

    private final ConnectionClient connectionClient;
    private final NotificationRepository notificationRepository;
    private final SendNotificationService sendNotificationService;

    public PostsServiceConsumer(ConnectionClient connectionClient, NotificationRepository notificationRepository, SendNotificationService sendNotificationService) {
        this.connectionClient = connectionClient;
        this.notificationRepository = notificationRepository;
        this.sendNotificationService = sendNotificationService;
    }

    @KafkaListener(topics = "post-created-topic")
    public void handlePostCreated(PostCreatedEvent postCreatedEvent) {
        List<PersonDto> personDtos = connectionClient.getFirstDegree(postCreatedEvent.getCreatorId());

        for (PersonDto connection : personDtos) {
            sendNotificationService.sendNotification(connection.getUserId(), "your connection" + postCreatedEvent.getCreatorId() + "has poosted please check it out");


        }
    }

    @KafkaListener(topics = "post-liked-topic")
    public void handlePostLiked(PostLikedEvent postLikedEvent){

        String message=
                String.format("your post with id "+postLikedEvent.getPostId() +"is liked by"+postLikedEvent.getLikedByUserId());
                sendNotificationService.sendNotification(postLikedEvent.getCreatorId(),message);
    }






    }

