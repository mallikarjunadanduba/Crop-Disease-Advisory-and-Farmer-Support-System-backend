package com.systemminds.cdafss.controller;

import com.systemminds.cdafss.dto.ApiResponse;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.service.AdminService;
import com.systemminds.cdafss.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AdminController {
    
    private final UserService userService;
    private final AdminService adminService;
    
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
    }
    
    @GetMapping("/users/role/{role}")
    public ResponseEntity<ApiResponse<List<User>>> getUsersByRole(@PathVariable User.UserRole role) {
        List<User> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(ApiResponse.success("Users by role", users));
    }
    
    @GetMapping("/users/pending-approval")
    public ResponseEntity<ApiResponse<List<User>>> getPendingApprovalUsers() {
        List<User> users = userService.getPendingApprovalUsers();
        return ResponseEntity.ok(ApiResponse.success("Pending approval users", users));
    }
    
    @GetMapping("/users/farmers/state/{state}")
    public ResponseEntity<ApiResponse<List<User>>> getFarmersByState(@PathVariable String state) {
        List<User> farmers = userService.getFarmersByState(state);
        return ResponseEntity.ok(ApiResponse.success("Farmers by state", farmers));
    }
    
    @GetMapping("/users/farmers/district/{district}")
    public ResponseEntity<ApiResponse<List<User>>> getFarmersByDistrict(@PathVariable String district) {
        List<User> farmers = userService.getFarmersByDistrict(district);
        return ResponseEntity.ok(ApiResponse.success("Farmers by district", farmers));
    }
    
    @GetMapping("/users/farmers/pincode/{pincode}")
    public ResponseEntity<ApiResponse<List<User>>> getFarmersByPincode(@PathVariable String pincode) {
        List<User> farmers = userService.getFarmersByPincode(pincode);
        return ResponseEntity.ok(ApiResponse.success("Farmers by pincode", farmers));
    }
    
    @GetMapping("/users/experts/specialization/{specialization}")
    public ResponseEntity<ApiResponse<List<User>>> getExpertsBySpecialization(@PathVariable String specialization) {
        List<User> experts = userService.getExpertsBySpecialization(specialization);
        return ResponseEntity.ok(ApiResponse.success("Experts by specialization", experts));
    }
    
    @GetMapping("/users/experts/available")
    public ResponseEntity<ApiResponse<List<User>>> getAvailableExperts() {
        List<User> experts = userService.getAvailableExperts();
        return ResponseEntity.ok(ApiResponse.success("Available experts", experts));
    }
    
    @GetMapping("/users/experts/busy")
    public ResponseEntity<ApiResponse<List<User>>> getBusyExperts() {
        List<User> experts = userService.getBusyExperts();
        return ResponseEntity.ok(ApiResponse.success("Busy experts", experts));
    }
    
    @GetMapping("/users/experts/rating/{minRating}")
    public ResponseEntity<ApiResponse<List<User>>> getExpertsByMinRating(@PathVariable double minRating) {
        List<User> experts = userService.getExpertsByMinRating(minRating);
        return ResponseEntity.ok(ApiResponse.success("Experts by minimum rating", experts));
    }
    
    @GetMapping("/dashboard/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        try {
            Map<String, Object> stats = adminService.getDashboardStats();
            return ResponseEntity.ok(ApiResponse.success("Dashboard statistics retrieved successfully", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get dashboard statistics: " + e.getMessage()));
        }
    }
    
    @GetMapping("/analytics/queries")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getQueryAnalytics() {
        try {
            Map<String, Object> analytics = adminService.getQueryAnalytics();
            return ResponseEntity.ok(ApiResponse.success("Query analytics retrieved successfully", analytics));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get query analytics: " + e.getMessage()));
        }
    }
    
    @GetMapping("/analytics/users")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserAnalytics() {
        try {
            Map<String, Object> analytics = adminService.getUserAnalytics();
            return ResponseEntity.ok(ApiResponse.success("User analytics retrieved successfully", analytics));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get user analytics: " + e.getMessage()));
        }
    }
    
    @GetMapping("/analytics/content")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getContentAnalytics() {
        try {
            Map<String, Object> analytics = adminService.getContentAnalytics();
            return ResponseEntity.ok(ApiResponse.success("Content analytics retrieved successfully", analytics));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get content analytics: " + e.getMessage()));
        }
    }
    
    @GetMapping("/system/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemHealth() {
        try {
            Map<String, Object> health = adminService.getSystemHealth();
            return ResponseEntity.ok(ApiResponse.success("System health retrieved successfully", health));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get system health: " + e.getMessage()));
        }
    }
}