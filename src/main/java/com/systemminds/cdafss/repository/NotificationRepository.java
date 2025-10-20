package com.systemminds.cdafss.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.systemminds.cdafss.entity.Notification;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
    
    List<Notification> findByUserIdAndIsReadTrueOrderByCreatedAtDesc(Long userId);
    
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.type = :type ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdAndType(@Param("userId") Long userId, @Param("type") Notification.NotificationType type);
    
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.priority = :priority ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdAndPriority(@Param("userId") Long userId, @Param("priority") Notification.NotificationPriority priority);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.isRead = false")
    Long countUnreadByUserId(@Param("userId") Long userId);
    
    @Query("SELECT n FROM Notification n WHERE n.isRead = false ORDER BY n.createdAt DESC")
    List<Notification> findAllUnreadNotifications();
    
    @Query("SELECT n FROM Notification n WHERE n.title ILIKE %:keyword% OR n.content ILIKE %:keyword% ORDER BY n.createdAt DESC")
    List<Notification> findByKeyword(@Param("keyword") String keyword);
    
    Long countByIsReadFalse();
    
    List<Notification> findByType(Notification.NotificationType type);
    
    List<Notification> findByPriority(Notification.NotificationPriority priority);
    
    Long countByType(Notification.NotificationType type);
    
    Long countByPriority(Notification.NotificationPriority priority);
    
    Long countByCreatedAtAfter(LocalDateTime date);
    
    List<Notification> findByCreatedAtBefore(LocalDateTime date);
}
