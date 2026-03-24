package com.cts.controller;

import com.cts.entity.NotificationTemplate;
import com.cts.service.NotificationTemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/notification-templates")
@CrossOrigin(origins = "http://localhost:5173")
public class NotificationTemplateController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationTemplateController.class);

    @Autowired
    private NotificationTemplateService templateService;

    /**
     * Create a new notification template (Admin only)
     */
    @PostMapping
    public ResponseEntity<NotificationTemplate> createTemplate(@RequestBody NotificationTemplate template) {
        logger.info("Creating new notification template for channel: {}", template.getChannel());
        NotificationTemplate createdTemplate = templateService.createTemplate(template);
        return new ResponseEntity<>(createdTemplate, HttpStatus.CREATED);
    }

    /**
     * Get all notification templates
     */
    @GetMapping
    public ResponseEntity<List<NotificationTemplate>> getAllTemplates() {
        logger.info("Fetching all notification templates");
        List<NotificationTemplate> templates = templateService.getAllTemplates();
        return ResponseEntity.ok(templates);
    }

    /**
     * Get template by ID
     */
    @GetMapping("/{templateId}")
    public ResponseEntity<NotificationTemplate> getTemplateById(@PathVariable Long templateId) {
        logger.info("Fetching template with ID: {}", templateId);
        Optional<NotificationTemplate> template = templateService.getTemplateById(templateId);
        return template.map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Get templates by channel
     */
    @GetMapping("/channel/{channel}")
    public ResponseEntity<List<NotificationTemplate>> getTemplatesByChannel(@PathVariable String channel) {
        logger.info("Fetching templates for channel: {}", channel);
        List<NotificationTemplate> templates = templateService.getTemplatesByChannel(channel);
        return ResponseEntity.ok(templates);
    }

    /**
     * Get all active templates
     */
    @GetMapping("/active/all")
    public ResponseEntity<List<NotificationTemplate>> getActiveTemplates() {
        logger.info("Fetching all active templates");
        List<NotificationTemplate> templates = templateService.getActiveTemplates();
        return ResponseEntity.ok(templates);
    }

    /**
     * Get active template by channel
     */
    @GetMapping("/active/channel/{channel}")
    public ResponseEntity<NotificationTemplate> getActiveTemplateByChannel(@PathVariable String channel) {
        logger.info("Fetching active template for channel: {}", channel);
        Optional<NotificationTemplate> template = templateService.getActiveTemplateByChannel(channel);
        return template.map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Update a notification template (Admin only)
     */
    @PutMapping("/{templateId}")
    public ResponseEntity<NotificationTemplate> updateTemplate(
            @PathVariable Long templateId,
            @RequestBody NotificationTemplate templateDetails) {
        logger.info("Updating template with ID: {}", templateId);
        NotificationTemplate updatedTemplate = templateService.updateTemplate(templateId, templateDetails);
        return ResponseEntity.ok(updatedTemplate);
    }

    /**
     * Delete a notification template (Admin only)
     */
    @DeleteMapping("/{templateId}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long templateId) {
        logger.info("Deleting template with ID: {}", templateId);
        templateService.deleteTemplate(templateId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
