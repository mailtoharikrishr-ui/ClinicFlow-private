package com.cts.service;

import com.cts.entity.Notification;
import com.cts.entity.User;
import com.cts.entity.Appointment;
import com.cts.entity.NotificationTemplate;
import com.cts.repository.NotificationRepository;
import com.cts.repository.UserRepository;
import com.cts.repository.AppointmentRepository;
import com.cts.repository.NotificationTemplateRepository;
import com.cts.dto.NotificationRequest;
import com.cts.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private NotificationTemplateRepository notificationTemplateRepository;

    @Override
    public Notification createNotification(NotificationRequest notificationRequest) {
        logger.info("Creating new notification for user: {}", notificationRequest.getUserId());

        // Fetch user from database
        User user = userRepository.findById(notificationRequest.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + notificationRequest.getUserId()));

        // Fetch appointment if appointmentId is provided (optional)
        Appointment appointment = null;
        if (notificationRequest.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(notificationRequest.getAppointmentId())
                    .orElse(null);
            if (appointment == null) {
                logger.warn("Appointment not found with ID: {}, creating notification without appointment", notificationRequest.getAppointmentId());
            }
        }

        // Fetch notification template if templateId is provided (optional)
        NotificationTemplate template = null;
        if (notificationRequest.getTemplateId() != null) {
            template = notificationTemplateRepository.findById(notificationRequest.getTemplateId())
                    .orElse(null);
            if (template != null) {
                logger.info("Using notification template ID: {}, Subject: {}", notificationRequest.getTemplateId(), template.getSubject());
            } else {
                logger.warn("Notification template not found with ID: {}", notificationRequest.getTemplateId());
            }
        }

        // Create notification entity
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setAppointment(appointment);
        notification.setTemplate(template);
        notification.setChannel(notificationRequest.getChannel());
        notification.setSentAt(notificationRequest.getSentAt());
        notification.setStatus(notificationRequest.getStatus());

        // Set subject and render message from template
        if (template != null) {
            logger.info("Using template: ID={}, Subject={}", template.getTemplateId(), template.getSubject());
            notification.setSubject(template.getSubject());
            
            // Render template body with appointment variables
            String messageBody = template.getBodyTemplate();
            logger.info("Original template body: {}", messageBody);
            
            if (messageBody != null) {
                logger.info("Appointment object present: {}", appointment != null);
                
                // Replace variables if appointment exists
                if (appointment != null) {
                    logger.info("Appointment ID: {}, Start Time: {}, Status: {}", 
                        appointment.getAppointmentId(), 
                        appointment.getStartTime(),
                        appointment.getStatus());
                    
                    String appointmentId = String.valueOf(appointment.getAppointmentId());
                    String appointmentDate = appointment.getStartTime() != null ? appointment.getStartTime().toLocalDate().toString() : "N/A";
                    String appointmentTime = appointment.getStartTime() != null ? appointment.getStartTime().toLocalTime().toString() : "N/A";
                    String status = appointment.getStatus() != null ? appointment.getStatus().toString() : "N/A";
                    
                    logger.info("Replacing: appointmentId={}, appointmentDate={}, appointmentTime={}, status={}", 
                        appointmentId, appointmentDate, appointmentTime, status);
                    
                    messageBody = messageBody
                            .replace("{appointmentId}", appointmentId)
                            .replace("{appointmentDate}", appointmentDate)
                            .replace("{appointmentTime}", appointmentTime)
                            .replace("{status}", status);
                    logger.info("After appointment replacement: {}", messageBody);
                }
                
                // Replace user variables (always available)
                String patientName = user.getName() != null ? user.getName() : "Patient";
                String userEmail = user.getEmail() != null ? user.getEmail() : "";
                logger.info("Replacing: patientName={}, userEmail={}", patientName, userEmail);
                
                messageBody = messageBody
                        .replace("{patientName}", patientName)
                        .replace("{userName}", patientName)
                        .replace("{userEmail}", userEmail);
                logger.info("Final message body: {}", messageBody);
            }
            
            notification.setMessage(messageBody);
            logger.info("Notification set with subject={}, message={}", notification.getSubject(), notification.getMessage());
        } else {
            // Fallback message if no template
            notification.setSubject("Notification");
            notification.setMessage("You have a new notification.");
            logger.warn("No template found, using fallback message");
        }

        logger.info("Notification created with ID: {}, User: {}, Status: {}, Channel: {}", 
            notification.getNotificationId(), user.getEmail(), notificationRequest.getStatus(), notificationRequest.getChannel());

        return notificationRepository.save(notification);
    }

    @Override
    public Optional<Notification> getNotificationById(Long notificationId) {
        logger.info("Fetching notification with ID: {}", notificationId);
        return notificationRepository.findById(notificationId);
    }

    @Override
    public List<Notification> getNotificationsByUserId(Long userId) {
        logger.info("Fetching notifications for user ID: {}", userId);
        return notificationRepository.findByUserId(userId);
    }



    @Override
    public List<Notification> getNotificationsByStatus(String status) {
        logger.info("Fetching notifications with status: {}", status);
        return notificationRepository.findByStatus(status);
    }

    @Override
    public List<Notification> getNotificationsByChannel(String channel) {
        logger.info("Fetching notifications by channel: {}", channel);
        return notificationRepository.findByChannel(channel);
    }

    @Override
    public List<Notification> getAllNotifications() {
        logger.info("Fetching all notifications");
        return notificationRepository.findAll();
    }

    @Override
    public Notification updateNotification(Long notificationId, Notification notificationDetails) {
        logger.info("Updating notification with ID: {}", notificationId);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + notificationId));

        if (notificationDetails.getChannel() != null) {
            notification.setChannel(notificationDetails.getChannel());
        }
        if (notificationDetails.getStatus() != null) {
            notification.setStatus(notificationDetails.getStatus());
        }
        if (notificationDetails.getSentAt() != null) {
            notification.setSentAt(notificationDetails.getSentAt());
        }

        return notificationRepository.save(notification);
    }

    @Override
    public void deleteNotification(Long notificationId) {
        logger.info("Deleting notification with ID: {}", notificationId);
        if (!notificationRepository.existsById(notificationId)) {
            throw new ResourceNotFoundException("Notification not found with ID: " + notificationId);
        }
        notificationRepository.deleteById(notificationId);
    }
}
