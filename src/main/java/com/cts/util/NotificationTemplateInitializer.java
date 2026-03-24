package com.cts.util;

import com.cts.entity.NotificationTemplate;
import com.cts.repository.NotificationTemplateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class NotificationTemplateInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(NotificationTemplateInitializer.class);

    @Autowired
    private NotificationTemplateRepository notificationTemplateRepository;

    @Override
    public void run(String... args) throws Exception {
        logger.info("Initializing default notification templates...");

        // Check if appointment confirmation template already exists
        if (notificationTemplateRepository.count() == 0) {
            logger.info("No templates found. Creating default notification templates...");

            // Create Appointment Confirmation Email Template
            NotificationTemplate appointmentConfirmation = new NotificationTemplate();
            appointmentConfirmation.setChannel("EMAIL");
            appointmentConfirmation.setSubject("Appointment Confirmation");
            appointmentConfirmation.setBodyTemplate(
                "Appointment Confirmed!\n\n" +
                "Dear {patientName},\n\n" +
                "Your appointment has been successfully booked.\n\n" +
                "Appointment Details:\n" +
                "ID: {appointmentId}\n" +
                "Date: {appointmentDate}\n" +
                "Time: {appointmentTime}\n" +
                "Status: {status}\n\n" +
                "Please arrive 10 minutes early."
            );
            appointmentConfirmation.setVariablesJson("[\"patientName\", \"appointmentId\", \"appointmentDate\", \"appointmentTime\", \"status\"]");
            appointmentConfirmation.setActive(true);
            appointmentConfirmation.setCreatedAt(LocalDateTime.now());
            appointmentConfirmation.setUpdatedAt(LocalDateTime.now());

            notificationTemplateRepository.save(appointmentConfirmation);
            logger.info("Created default appointment confirmation template (ID: 1)");

            // Create Appointment Reminder SMS Template
            NotificationTemplate appointmentReminder = new NotificationTemplate();
            appointmentReminder.setChannel("SMS");
            appointmentReminder.setSubject("Appointment Reminder");
            appointmentReminder.setBodyTemplate(
                "Hi {patientName}, this is a reminder about your appointment on {appointmentDate} at {appointmentTime}. " +
                "Appointment ID: {appointmentId}. See you soon!"
            );
            appointmentReminder.setVariablesJson("[\"patientName\", \"appointmentDate\", \"appointmentTime\", \"appointmentId\"]");
            appointmentReminder.setActive(true);
            appointmentReminder.setCreatedAt(LocalDateTime.now());
            appointmentReminder.setUpdatedAt(LocalDateTime.now());

            notificationTemplateRepository.save(appointmentReminder);
            logger.info("Created default appointment reminder template (ID: 2)");

            // Create Appointment Cancellation Template
            NotificationTemplate appointmentCancellation = new NotificationTemplate();
            appointmentCancellation.setChannel("EMAIL");
            appointmentCancellation.setSubject("Appointment Cancelled");
            appointmentCancellation.setBodyTemplate(
                "Dear {patientName},\n\n" +
                "Your appointment (ID: {appointmentId}) scheduled for {appointmentDate} at {appointmentTime} has been cancelled.\n\n" +
                "If this was done by mistake or you wish to reschedule, please contact us.\n\n" +
                "Best regards,\n" +
                "ClinicFlow Team"
            );
            appointmentCancellation.setVariablesJson("[\"patientName\", \"appointmentId\", \"appointmentDate\", \"appointmentTime\"]");
            appointmentCancellation.setActive(true);
            appointmentCancellation.setCreatedAt(LocalDateTime.now());
            appointmentCancellation.setUpdatedAt(LocalDateTime.now());

            notificationTemplateRepository.save(appointmentCancellation);
            logger.info("Created default appointment cancellation template (ID: 3)");

            logger.info("Notification template initialization completed!");
        } else {
            logger.info("Notification templates already exist. Skipping initialization.");
        }
    }
}
