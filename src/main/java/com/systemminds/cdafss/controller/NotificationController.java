package com.systemminds.cdafss.controller;

import com.systemminds.cdafss.dto.ApiResponse;
import com.systemminds.cdafss.entity.Notification;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.service.AuthService;
import com.systemminds.cdafss.service.NotificationService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class NotificationController {
    
    private final NotificationService notificationService;
    private final AuthService authService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Notification>>> getMyNotifications() {
        User user = authService.getCurrentUser();
        List<Notification> notifications = notificationService.getNotificationsByUserId(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved successfully", notifications));
    }
    
    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<Notification>>> getUnreadNotifications() {
        User user = authService.getCurrentUser();
        List<Notification> notifications = notificationService.getUnreadNotificationsByUserId(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Unread notifications", notifications));
    }
    
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        User user = authService.getCurrentUser();
        Long count = notificationService.getUnreadNotificationCount(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Unread count", count));
    }
    
    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Notification>> markAsRead(@PathVariable Long id) {
        try {
            Notification notification = notificationService.markAsRead(id);
            return ResponseEntity.ok(ApiResponse.success("Notification marked as read", notification));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to mark notification as read: " + e.getMessage()));
        }
    }
    
    @PostMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead() {
        try {
            User user = authService.getCurrentUser();
            notificationService.markAllAsRead(user.getId());
            return ResponseEntity.ok(ApiResponse.success("All notifications marked as read", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to mark all notifications as read: " + e.getMessage()));
        }
    }
    
    // Admin endpoints for notification management
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<Notification>>> getAllNotifications() {
        try {
            List<Notification> notifications = notificationService.getAllNotifications();
            return ResponseEntity.ok(ApiResponse.success("All notifications retrieved successfully", notifications));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get all notifications: " + e.getMessage()));
        }
    }
    
    @GetMapping("/admin/type/{type}")
    public ResponseEntity<ApiResponse<List<Notification>>> getNotificationsByType(
            @PathVariable Notification.NotificationType type) {
        try {
            List<Notification> notifications = notificationService.getNotificationsByType(type);
            return ResponseEntity.ok(ApiResponse.success("Notifications by type retrieved successfully", notifications));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get notifications by type: " + e.getMessage()));
        }
    }
    
    @GetMapping("/admin/priority/{priority}")
    public ResponseEntity<ApiResponse<List<Notification>>> getNotificationsByPriority(
            @PathVariable Notification.NotificationPriority priority) {
        try {
            List<Notification> notifications = notificationService.getNotificationsByPriority(priority);
            return ResponseEntity.ok(ApiResponse.success("Notifications by priority retrieved successfully", notifications));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get notifications by priority: " + e.getMessage()));
        }
    }
    
    @PostMapping("/admin/create")
    public ResponseEntity<ApiResponse<Notification>> createNotification(
            @RequestBody Map<String, Object> notificationData) {
        try {
            Notification notification = notificationService.createNotification(notificationData);
            return ResponseEntity.ok(ApiResponse.success("Notification created successfully", notification));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create notification: " + e.getMessage()));
        }
    }
    
    @PostMapping("/admin/bulk-send")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendBulkNotifications(
            @RequestBody Map<String, Object> bulkData) {
        try {
            Map<String, Object> result = notificationService.sendBulkNotifications(bulkData);
            return ResponseEntity.ok(ApiResponse.success("Bulk notifications sent successfully", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to send bulk notifications: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(@PathVariable Long id) {
        try {
            notificationService.deleteNotification(id);
            return ResponseEntity.ok(ApiResponse.success("Notification deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to delete notification: " + e.getMessage()));
        }
    }
    
    @PostMapping("/admin/bulk-delete")
    public ResponseEntity<ApiResponse<Map<String, Object>>> bulkDeleteNotifications(
            @RequestBody Map<String, Object> deleteData) {
        try {
            Map<String, Object> result = notificationService.bulkDeleteNotifications(deleteData);
            return ResponseEntity.ok(ApiResponse.success("Bulk delete completed successfully", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to bulk delete notifications: " + e.getMessage()));
        }
    }
    
    @GetMapping("/admin/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNotificationStats() {
        try {
            Map<String, Object> stats = notificationService.getNotificationStats();
            return ResponseEntity.ok(ApiResponse.success("Notification statistics retrieved successfully", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get notification statistics: " + e.getMessage()));
        }
    }
}
