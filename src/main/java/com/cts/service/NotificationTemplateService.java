package com.cts.service;

import com.cts.entity.NotificationTemplate;
import java.util.List;
import java.util.Optional;

public interface NotificationTemplateService {
    NotificationTemplate createTemplate(NotificationTemplate template);
    Optional<NotificationTemplate> getTemplateById(Long templateId);
    List<NotificationTemplate> getAllTemplates();
    List<NotificationTemplate> getTemplatesByChannel(String channel);
    List<NotificationTemplate> getActiveTemplates();
    Optional<NotificationTemplate> getActiveTemplateByChannel(String channel);
    NotificationTemplate updateTemplate(Long templateId, NotificationTemplate templateDetails);
    void deleteTemplate(Long templateId);
}
