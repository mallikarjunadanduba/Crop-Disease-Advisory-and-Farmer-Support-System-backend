package com.systemminds.cdafss.service;

import com.systemminds.cdafss.entity.*;
import com.systemminds.cdafss.repository.NotificationRepository;
import com.systemminds.cdafss.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    
    public List<Notification> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    public List<Notification> getUnreadNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }
    
    public Long getUnreadNotificationCount(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }
    
    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setIsRead(true);
        notification.setReadAt(java.time.LocalDateTime.now());
        return notificationRepository.save(notification);
    }
    
    public void markAllAsRead(Long userId) {
        List<Notification> unreadNotifications = notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        for (Notification notification : unreadNotifications) {
            notification.setIsRead(true);
            notification.setReadAt(java.time.LocalDateTime.now());
        }
        notificationRepository.saveAll(unreadNotifications);
    }
    
    public void notifyExpertsAboutNewQuery(Query query) {
        List<User> experts = userRepository.findActiveUsersByRole(User.UserRole.EXPERT);
        
        for (User expert : experts) {
            Notification notification = new Notification();
            notification.setTitle("New Query from Farmer");
            notification.setContent("A new query has been posted: " + query.getTitle());
            notification.setType(Notification.NotificationType.QUERY_RESPONSE);
            notification.setPriority(Notification.NotificationPriority.MEDIUM);
            notification.setUser(expert);
            notificationRepository.save(notification);
            
            // Send email notification
            emailService.sendQueryNotificationEmail(expert.getEmail(), query);
        }
    }
    
    public void notifyFarmerAboutResponse(Query query, QueryResponse response) {
        Notification notification = new Notification();
        notification.setTitle("Expert Response to Your Query");
        notification.setContent("You have received a response to your query: " + query.getTitle());
        notification.setType(Notification.NotificationType.QUERY_RESPONSE);
        notification.setPriority(Notification.NotificationPriority.MEDIUM);
        notification.setUser(query.getFarmer());
        notificationRepository.save(notification);
        
        // Send email notification
        emailService.sendResponseNotificationEmail(query.getFarmer().getEmail(), query, response);
    }
    
    public void notifyFarmerAboutSolution(Query query, QueryResponse solution) {
        Notification notification = new Notification();
        notification.setTitle("Solution Provided for Your Query");
        notification.setContent("A solution has been provided for your query: " + query.getTitle());
        notification.setType(Notification.NotificationType.QUERY_RESPONSE);
        notification.setPriority(Notification.NotificationPriority.HIGH);
        notification.setUser(query.getFarmer());
        notificationRepository.save(notification);
        
        // Send email notification
        emailService.sendSolutionNotificationEmail(query.getFarmer().getEmail(), query, solution);
    }
    
    public void notifyFarmersAboutNewScheme(GovernmentScheme scheme) {
        List<User> farmers = userRepository.findActiveUsersByRole(User.UserRole.FARMER);
        
        for (User farmer : farmers) {
            Notification notification = new Notification();
            notification.setTitle("New Government Scheme Available");
            notification.setContent("A new government scheme is now available: " + scheme.getName());
            notification.setType(Notification.NotificationType.SCHEME_UPDATE);
            notification.setPriority(Notification.NotificationPriority.MEDIUM);
            notification.setUser(farmer);
            notificationRepository.save(notification);
            
            // Send email notification
            emailService.sendSchemeNotificationEmail(farmer.getEmail(), scheme);
        }
    }
    
    public void sendDiseaseAlert(String diseaseName, String affectedArea, List<User> farmers) {
        for (User farmer : farmers) {
            Notification notification = new Notification();
            notification.setTitle("Disease Alert");
            notification.setContent("Disease alert: " + diseaseName + " detected in " + affectedArea);
            notification.setType(Notification.NotificationType.DISEASE_ALERT);
            notification.setPriority(Notification.NotificationPriority.HIGH);
            notification.setUser(farmer);
            notificationRepository.save(notification);
            
            // Send email notification
            emailService.sendDiseaseAlertEmail(farmer.getEmail(), diseaseName, affectedArea);
        }
    }
    
    public void sendWeatherAlert(String weatherCondition, String affectedArea, List<User> farmers) {
        for (User farmer : farmers) {
            Notification notification = new Notification();
            notification.setTitle("Weather Alert");
            notification.setContent("Weather alert: " + weatherCondition + " expected in " + affectedArea);
            notification.setType(Notification.NotificationType.WEATHER_ALERT);
            notification.setPriority(Notification.NotificationPriority.HIGH);
            notification.setUser(farmer);
            notificationRepository.save(notification);
            
            // Send email notification
            emailService.sendWeatherAlertEmail(farmer.getEmail(), weatherCondition, affectedArea);
        }
    }
    
    // Admin notification management methods
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }
    
    public List<Notification> getNotificationsByType(Notification.NotificationType type) {
        return notificationRepository.findByType(type);
    }
    
    public List<Notification> getNotificationsByPriority(Notification.NotificationPriority priority) {
        return notificationRepository.findByPriority(priority);
    }
    
    public Notification createNotification(Map<String, Object> notificationData) {
        Notification notification = new Notification();
        notification.setTitle((String) notificationData.get("title"));
        notification.setContent((String) notificationData.get("content"));
        notification.setType(Notification.NotificationType.valueOf((String) notificationData.get("type")));
        notification.setPriority(Notification.NotificationPriority.valueOf((String) notificationData.get("priority")));
        
        // Handle user assignment
        if (notificationData.containsKey("userId")) {
            Long userId = Long.valueOf(notificationData.get("userId").toString());
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            notification.setUser(user);
        } else if (notificationData.containsKey("role")) {
            // Send to all users of a specific role
            User.UserRole role = User.UserRole.valueOf((String) notificationData.get("role"));
            List<User> users = userRepository.findActiveUsersByRole(role);
            // For now, create notification for the first user (in real implementation, you might want to create multiple notifications)
            if (!users.isEmpty()) {
                notification.setUser(users.get(0));
            }
        }
        
        return notificationRepository.save(notification);
    }
    
    public Map<String, Object> sendBulkNotifications(Map<String, Object> bulkData) {
        Map<String, Object> result = new HashMap<>();
        int totalSent = 0;
        int totalFailed = 0;
        
        String title = (String) bulkData.get("title");
        String content = (String) bulkData.get("content");
        Notification.NotificationType type = Notification.NotificationType.valueOf((String) bulkData.get("type"));
        Notification.NotificationPriority priority = Notification.NotificationPriority.valueOf((String) bulkData.get("priority"));
        
        List<User> targetUsers = new ArrayList<>();
        
        // Determine target users
        if (bulkData.containsKey("userIds")) {
            List<Long> userIds = (List<Long>) bulkData.get("userIds");
            targetUsers = userRepository.findAllById(userIds);
        } else if (bulkData.containsKey("role")) {
            User.UserRole role = User.UserRole.valueOf((String) bulkData.get("role"));
            targetUsers = userRepository.findActiveUsersByRole(role);
        } else if (bulkData.containsKey("allUsers") && (Boolean) bulkData.get("allUsers")) {
            targetUsers = userRepository.findAll();
        }
        
        // Create notifications for each target user
        for (User user : targetUsers) {
            try {
                Notification notification = new Notification();
                notification.setTitle(title);
                notification.setContent(content);
                notification.setType(type);
                notification.setPriority(priority);
                notification.setUser(user);
                notificationRepository.save(notification);
                totalSent++;
            } catch (Exception e) {
                totalFailed++;
            }
        }
        
        result.put("totalSent", totalSent);
        result.put("totalFailed", totalFailed);
        result.put("totalTargets", targetUsers.size());
        
        return result;
    }
    
    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }
    
    public Map<String, Object> bulkDeleteNotifications(Map<String, Object> deleteData) {
        Map<String, Object> result = new HashMap<>();
        int deletedCount = 0;
        
        if (deleteData.containsKey("ids")) {
            List<Long> ids = (List<Long>) deleteData.get("ids");
            for (Long id : ids) {
                try {
                    notificationRepository.deleteById(id);
                    deletedCount++;
                } catch (Exception e) {
                    // Log error but continue
                }
            }
        } else if (deleteData.containsKey("type")) {
            Notification.NotificationType type = Notification.NotificationType.valueOf((String) deleteData.get("type"));
            List<Notification> notifications = notificationRepository.findByType(type);
            for (Notification notification : notifications) {
                try {
                    notificationRepository.delete(notification);
                    deletedCount++;
                } catch (Exception e) {
                    // Log error but continue
                }
            }
        } else if (deleteData.containsKey("olderThanDays")) {
            int days = (Integer) deleteData.get("olderThanDays");
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
            List<Notification> oldNotifications = notificationRepository.findByCreatedAtBefore(cutoffDate);
            for (Notification notification : oldNotifications) {
                try {
                    notificationRepository.delete(notification);
                    deletedCount++;
                } catch (Exception e) {
                    // Log error but continue
                }
            }
        }
        
        result.put("deletedCount", deletedCount);
        return result;
    }
    
    public Map<String, Object> getNotificationStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalNotifications = notificationRepository.count();
        long unreadNotifications = notificationRepository.countByIsReadFalse();
        long readNotifications = totalNotifications - unreadNotifications;
        
        // Count by type
        Map<String, Long> typeStats = new HashMap<>();
        for (Notification.NotificationType type : Notification.NotificationType.values()) {
            long count = notificationRepository.countByType(type);
            typeStats.put(type.name(), count);
        }
        
        // Count by priority
        Map<String, Long> priorityStats = new HashMap<>();
        for (Notification.NotificationPriority priority : Notification.NotificationPriority.values()) {
            long count = notificationRepository.countByPriority(priority);
            priorityStats.put(priority.name(), count);
        }
        
        // Recent notifications (last 7 days)
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        long recentNotifications = notificationRepository.countByCreatedAtAfter(sevenDaysAgo);
        
        stats.put("totalNotifications", totalNotifications);
        stats.put("unreadNotifications", unreadNotifications);
        stats.put("readNotifications", readNotifications);
        stats.put("typeStats", typeStats);
        stats.put("priorityStats", priorityStats);
        stats.put("recentNotifications", recentNotifications);
        
        return stats;
    }
}
