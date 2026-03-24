package com.cts.controller;

import com.cts.entity.Notification;
import com.cts.service.NotificationService;
import com.cts.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:5173")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private NotificationService notificationService;

    /**
     * Create a new notification
     */
    @PostMapping
    public ResponseEntity<Notification> createNotification(@RequestBody NotificationRequest notificationRequest) {
        logger.info("Creating new notification");
        Notification createdNotification = notificationService.createNotification(notificationRequest);
        return new ResponseEntity<>(createdNotification, HttpStatus.CREATED);
    }

    /**
     * Get notification by ID
     */
    @GetMapping("/{notificationId}")
    public ResponseEntity<Notification> getNotificationById(@PathVariable Long notificationId) {
        logger.info("Fetching notification with ID: {}", notificationId);
        Optional<Notification> notification = notificationService.getNotificationById(notificationId);
        return notification.map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Get all notifications for a specific user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getNotificationsByUserId(@PathVariable Long userId) {
        logger.info("Fetching notifications for user ID: {}", userId);
        List<Notification> notifications = notificationService.getNotificationsByUserId(userId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Get notifications by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Notification>> getNotificationsByStatus(@PathVariable String status) {
        logger.info("Fetching notifications with status: {}", status);
        List<Notification> notifications = notificationService.getNotificationsByStatus(status);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Get notifications by channel
     */
    @GetMapping("/channel/{channel}")
    public ResponseEntity<List<Notification>> getNotificationsByChannel(@PathVariable String channel) {
        logger.info("Fetching notifications by channel: {}", channel);
        List<Notification> notifications = notificationService.getNotificationsByChannel(channel);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Get all notifications
     */
    @GetMapping
    public ResponseEntity<List<Notification>> getAllNotifications() {
        logger.info("Fetching all notifications");
        List<Notification> notifications = notificationService.getAllNotifications();
        return ResponseEntity.ok(notifications);
    }

    /**
     * Update a notification
     */
    @PutMapping("/{notificationId}")
    public ResponseEntity<Notification> updateNotification(
            @PathVariable Long notificationId,
            @RequestBody Notification notificationDetails) {
        logger.info("Updating notification with ID: {}", notificationId);
        Notification updatedNotification = notificationService.updateNotification(notificationId, notificationDetails);
        return ResponseEntity.ok(updatedNotification);
    }

    /**
     * Delete a notification
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long notificationId) {
        logger.info("Deleting notification with ID: {}", notificationId);
        notificationService.deleteNotification(notificationId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Debug endpoint to check notification details
     */
    @GetMapping("/debug/{notificationId}")
    public ResponseEntity<Notification> debugNotification(@PathVariable Long notificationId) {
        logger.info("Debug: Fetching notification with ID: {}", notificationId);
        Optional<Notification> notification = notificationService.getNotificationById(notificationId);
        if (notification.isPresent()) {
            Notification n = notification.get();
            logger.info("Debug - Notification found:");
            logger.info("  ID: {}", n.getNotificationId());
            logger.info("  Subject: {}", n.getSubject());
            logger.info("  Message: {}", n.getMessage());
            logger.info("  Status: {}", n.getStatus());
            logger.info("  Sent At: {}", n.getSentAt());
            if (n.getTemplate() != null) {
                logger.info("  Template ID: {}", n.getTemplate().getTemplateId());
                logger.info("  Template Subject: {}", n.getTemplate().getSubject());
            }
            return ResponseEntity.ok(n);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
