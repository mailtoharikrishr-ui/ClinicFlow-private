package com.cts.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "notification_template")
public class NotificationTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long templateId;

    @NotBlank(message = "Channel is required")
    @Pattern(regexp = "SMS|EMAIL|IN_APP", message = "Channel must be SMS, EMAIL, or IN_APP")
    @Column(name = "channel", length = 50, nullable = false)
    private String channel;

    @NotBlank(message = "Subject is required")
    @Column(name = "subject", length = 255, nullable = false)
    private String subject;

    @NotBlank(message = "Body template is required")
    @Column(name = "body_template", columnDefinition = "LONGTEXT", nullable = false)
    private String bodyTemplate;

    @Column(name = "variables_json", columnDefinition = "JSON")
    private String variablesJson;

    @NotNull(message = "Active flag is required")
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // One template can be used to send many notifications
    // mappedBy = "template" refers to the 'template' field in Notification.java
    @OneToMany(mappedBy = "template", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Notification> notifications = new ArrayList<>();

    // Constructors
    public NotificationTemplate() {}

    public NotificationTemplate(String channel, String subject, String bodyTemplate,
                                 String variablesJson, Boolean active) {
        this.channel = channel;
        this.subject = subject;
        this.bodyTemplate = bodyTemplate;
        this.variablesJson = variablesJson;
        this.active = active;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }

    // Getters and Setters
    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long templateId) { this.templateId = templateId; }

    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBodyTemplate() { return bodyTemplate; }
    public void setBodyTemplate(String bodyTemplate) { this.bodyTemplate = bodyTemplate; }

    public String getVariablesJson() { return variablesJson; }
    public void setVariablesJson(String variablesJson) { this.variablesJson = variablesJson; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Notification> getNotifications() { return notifications; }
    public void setNotifications(List<Notification> notifications) { this.notifications = notifications; }

    @Override
    public String toString() {
        return "NotificationTemplate{" +
                "templateId=" + templateId +
                ", channel='" + channel + '\'' +
                ", subject='" + subject + '\'' +
                ", active=" + active +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}