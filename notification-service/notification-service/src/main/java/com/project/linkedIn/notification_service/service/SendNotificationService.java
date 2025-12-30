package com.project.linkedIn.notification_service.service;


import com.project.linkedIn.notification_service.entity.Notification;
import com.project.linkedIn.notification_service.repository.NotificationRepository;
import org.springframework.stereotype.Service;

@Service
public class SendNotificationService {

    private final NotificationRepository notificationRepository;

    public SendNotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void sendNotification(Long userId,String message){
        Notification notification=new Notification();
        notification.setUserId(userId);
        notification.setMessage(message);
        notificationRepository.save(notification);

    }
}
