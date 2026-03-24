package com.cts.dto;

import java.time.LocalDateTime;

public class NotificationRequest {
    private Long userId;
    private Long appointmentId;
    private Long templateId;
    private String channel;
    private LocalDateTime sentAt;
    private String status;

    // Constructors
    public NotificationRequest() {}

    public NotificationRequest(Long userId, Long appointmentId, Long templateId, String channel, LocalDateTime sentAt, String status) {
        this.userId = userId;
        this.appointmentId = appointmentId;
        this.templateId = templateId;
        this.channel = channel;
        this.sentAt = sentAt;
        this.status = status;
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
