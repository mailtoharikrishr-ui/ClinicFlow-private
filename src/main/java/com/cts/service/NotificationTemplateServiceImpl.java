package com.cts.service;

import com.cts.entity.NotificationTemplate;
import com.cts.repository.NotificationTemplateRepository;
import com.cts.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationTemplateServiceImpl implements NotificationTemplateService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationTemplateServiceImpl.class);

    @Autowired
    private NotificationTemplateRepository templateRepository;

    @Override
    public NotificationTemplate createTemplate(NotificationTemplate template) {
        logger.info("Creating new notification template for channel: {}", template.getChannel());
        template.setCreatedAt(LocalDateTime.now());
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }

    @Override
    public Optional<NotificationTemplate> getTemplateById(Long templateId) {
        logger.info("Fetching template with ID: {}", templateId);
        return templateRepository.findById(templateId);
    }

    @Override
    public List<NotificationTemplate> getAllTemplates() {
        logger.info("Fetching all notification templates");
        return templateRepository.findAll();
    }

    @Override
    public List<NotificationTemplate> getTemplatesByChannel(String channel) {
        logger.info("Fetching templates for channel: {}", channel);
        return templateRepository.findByChannel(channel);
    }

    @Override
    public List<NotificationTemplate> getActiveTemplates() {
        logger.info("Fetching all active templates");
        return templateRepository.findByActive(true);
    }

    @Override
    public Optional<NotificationTemplate> getActiveTemplateByChannel(String channel) {
        logger.info("Fetching active template for channel: {}", channel);
        return templateRepository.findByChannelAndActive(channel, true);
    }

    @Override
    public NotificationTemplate updateTemplate(Long templateId, NotificationTemplate templateDetails) {
        logger.info("Updating template with ID: {}", templateId);
        NotificationTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with ID: " + templateId));

        if (templateDetails.getChannel() != null) {
            template.setChannel(templateDetails.getChannel());
        }
        if (templateDetails.getSubject() != null) {
            template.setSubject(templateDetails.getSubject());
        }
        if (templateDetails.getBodyTemplate() != null) {
            template.setBodyTemplate(templateDetails.getBodyTemplate());
        }
        if (templateDetails.getVariablesJson() != null) {
            template.setVariablesJson(templateDetails.getVariablesJson());
        }
        if (templateDetails.getActive() != null) {
            template.setActive(templateDetails.getActive());
        }
        
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }

    @Override
    public void deleteTemplate(Long templateId) {
        logger.info("Deleting template with ID: {}", templateId);
        if (!templateRepository.existsById(templateId)) {
            throw new ResourceNotFoundException("Template not found with ID: " + templateId);
        }
        templateRepository.deleteById(templateId);
    }
}
