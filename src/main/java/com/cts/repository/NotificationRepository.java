package com.cts.repository;

import com.cts.entity.Notification;
import com.cts.entity.User;
import com.cts.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUser(User user);
    List<Notification> findByUserId(Long userId);
    List<Notification> findByAppointment(Appointment appointment);
    List<Notification> findByStatus(String status);
    List<Notification> findByChannel(String channel);
}
