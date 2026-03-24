package com.cts.repository;

import com.cts.entity.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {
    List<NotificationTemplate> findByChannel(String channel);
    List<NotificationTemplate> findByActive(Boolean active);
    Optional<NotificationTemplate> findByChannelAndActive(String channel, Boolean active);
}
