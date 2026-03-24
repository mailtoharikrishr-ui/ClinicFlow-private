package com.cts.service;

import com.cts.entity.Notification;
import com.cts.dto.NotificationRequest;
import java.util.List;
import java.util.Optional;

public interface NotificationService {
    Notification createNotification(NotificationRequest notificationRequest);
    Optional<Notification> getNotificationById(Long notificationId);
    List<Notification> getNotificationsByUserId(Long userId);
    List<Notification> getNotificationsByStatus(String status);
    List<Notification> getNotificationsByChannel(String channel);
    List<Notification> getAllNotifications();
    Notification updateNotification(Long notificationId, Notification notification);
    void deleteNotification(Long notificationId);
}
