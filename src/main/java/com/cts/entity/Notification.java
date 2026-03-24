package com.cts.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long notificationId;

    // Many notifications can be sent to one user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Many notifications can be linked to one appointment (nullable — some are general)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    // Many notifications are generated from one template
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private NotificationTemplate template;

    @NotBlank(message = "Channel is required")
    @Pattern(regexp = "SMS|EMAIL|IN_APP",
             message = "Channel must be SMS, EMAIL, or IN_APP")
    @Column(name = "channel", length = 50)
    private String channel;

    @Column(name = "subject", length = 255)
    private String subject;

    @Column(name = "message", columnDefinition = "LONGTEXT")
    private String message;

    @PastOrPresent(message = "Sent at cannot be in the future")
    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "PENDING|SENT|FAILED|CANCELLED",
             message = "Status must be PENDING, SENT, FAILED, or CANCELLED")
    @Column(name = "status", length = 50)
    private String status;

    // Constructors
    public Notification() {}

    public Notification(User user, Appointment appointment, NotificationTemplate template,
                        String channel, String subject, String message,
                        LocalDateTime sentAt, String status) {
        this.user = user;
        this.appointment = appointment;
        this.template = template;
        this.channel = channel;
        this.subject = subject;
        this.message = message;
        this.sentAt = sentAt;
        this.status = status;
    }

    // Getters and Setters
    public Long getNotificationId() { return notificationId; }
    public void setNotificationId(Long notificationId) { this.notificationId = notificationId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }

    public NotificationTemplate getTemplate() { return template; }
    public void setTemplate(NotificationTemplate template) { this.template = template; }

    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Excluded relationship objects from toString to prevent lazy-load triggers
    @Override
    public String toString() {
        return "Notification{" +
                "notificationId=" + notificationId +
                ", channel='" + channel + '\'' +
                ", subject='" + subject + '\'' +
                ", sentAt=" + sentAt +
                ", status='" + status + '\'' +
                '}';
    }
}