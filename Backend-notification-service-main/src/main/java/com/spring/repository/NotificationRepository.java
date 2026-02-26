package com.spring.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.spring.model.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdAndReadFalse(String userId);
  
    // Fetch all notifications for a user (ordered by creation date descending)
    List<Notification> findByUserIdOrderByCreatedAtDesc(String userId);
    
    // Count unread notifications
    long countByUserIdAndReadFalse(String userId);
}
