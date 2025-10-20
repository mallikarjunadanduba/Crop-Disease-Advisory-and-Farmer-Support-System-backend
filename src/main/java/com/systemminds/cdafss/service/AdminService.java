package com.systemminds.cdafss.service;

import com.systemminds.cdafss.entity.*;
import com.systemminds.cdafss.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {
    
    private final UserRepository userRepository;
    private final QueryRepository queryRepository;
    private final QueryResponseRepository queryResponseRepository;
    private final CropRepository cropRepository;
    private final DiseaseRepository diseaseRepository;
    private final GovernmentSchemeRepository governmentSchemeRepository;
    private final DiscussionPostRepository discussionPostRepository;
    private final DiscussionCommentRepository discussionCommentRepository;
    private final NotificationRepository notificationRepository;
    
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // User statistics
        long totalUsers = userRepository.count();
        long totalFarmers = userRepository.countByRole(User.UserRole.FARMER);
        long totalExperts = userRepository.countByRole(User.UserRole.EXPERT);
        long pendingApprovals = userRepository.countByIsApprovedFalse();
        long activeUsers = userRepository.countByIsActiveTrue();
        
        Map<String, Long> userStats = new HashMap<>();
        userStats.put("totalUsers", totalUsers);
        userStats.put("totalFarmers", totalFarmers);
        userStats.put("totalExperts", totalExperts);
        userStats.put("pendingApprovals", pendingApprovals);
        userStats.put("activeUsers", activeUsers);
        stats.put("users", userStats);
        
        // Query statistics
        long totalQueries = queryRepository.count();
        long pendingQueries = queryRepository.countByStatus(Query.QueryStatus.PENDING);
        long resolvedQueries = queryRepository.countByStatus(Query.QueryStatus.RESOLVED);
        long inProgressQueries = queryRepository.countByStatus(Query.QueryStatus.IN_PROGRESS);
        long closedQueries = queryRepository.countByStatus(Query.QueryStatus.CLOSED);
        
        Map<String, Long> queryStats = new HashMap<>();
        queryStats.put("totalQueries", totalQueries);
        queryStats.put("pendingQueries", pendingQueries);
        queryStats.put("resolvedQueries", resolvedQueries);
        queryStats.put("inProgressQueries", inProgressQueries);
        queryStats.put("closedQueries", closedQueries);
        stats.put("queries", queryStats);
        
        // Content statistics
        long totalCrops = cropRepository.count();
        long totalDiseases = diseaseRepository.count();
        long totalSchemes = governmentSchemeRepository.count();
        long totalPosts = discussionPostRepository.count();
        long totalComments = discussionCommentRepository.count();
        
        Map<String, Long> contentStats = new HashMap<>();
        contentStats.put("totalCrops", totalCrops);
        contentStats.put("totalDiseases", totalDiseases);
        contentStats.put("totalSchemes", totalSchemes);
        contentStats.put("totalPosts", totalPosts);
        contentStats.put("totalComments", totalComments);
        stats.put("content", contentStats);
        
        // Recent activity (last 30 days)
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minus(30, ChronoUnit.DAYS);
        long recentQueries = queryRepository.countByCreatedAtAfter(thirtyDaysAgo);
        long recentUsers = userRepository.countByCreatedAtAfter(thirtyDaysAgo);
        long recentPosts = discussionPostRepository.countByCreatedAtAfter(thirtyDaysAgo);
        
        Map<String, Long> recentActivity = new HashMap<>();
        recentActivity.put("recentQueries", recentQueries);
        recentActivity.put("recentUsers", recentUsers);
        recentActivity.put("recentPosts", recentPosts);
        stats.put("recentActivity", recentActivity);
        
        return stats;
    }
    
    public Map<String, Object> getQueryAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        // Query resolution time analysis
        List<Query> resolvedQueries = queryRepository.findByStatus(Query.QueryStatus.RESOLVED);
        List<Long> resolutionTimes = resolvedQueries.stream()
                .filter(q -> q.getResolvedAt() != null)
                .map(q -> ChronoUnit.HOURS.between(q.getCreatedAt(), q.getResolvedAt()))
                .collect(Collectors.toList());
        
        if (!resolutionTimes.isEmpty()) {
            double avgResolutionTime = resolutionTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
            long minResolutionTime = resolutionTimes.stream().mapToLong(Long::longValue).min().orElse(0L);
            long maxResolutionTime = resolutionTimes.stream().mapToLong(Long::longValue).max().orElse(0L);
            
            Map<String, Object> resolutionStats = new HashMap<>();
            resolutionStats.put("averageResolutionHours", Math.round(avgResolutionTime * 100.0) / 100.0);
            resolutionStats.put("minResolutionHours", minResolutionTime);
            resolutionStats.put("maxResolutionHours", maxResolutionTime);
            analytics.put("resolutionTime", resolutionStats);
        }
        
        // Top crops with most queries
        List<Object[]> cropQueryCounts = queryRepository.findCropQueryCounts();
        List<Map<String, Object>> topCrops = cropQueryCounts.stream()
                .limit(10)
                .map(row -> {
                    Map<String, Object> cropData = new HashMap<>();
                    cropData.put("cropName", row[0]);
                    cropData.put("queryCount", row[1]);
                    return cropData;
                })
                .collect(Collectors.toList());
        analytics.put("topCrops", topCrops);
        
        // Query status distribution
        Map<String, Long> statusDistribution = new HashMap<>();
        statusDistribution.put("PENDING", queryRepository.countByStatus(Query.QueryStatus.PENDING));
        statusDistribution.put("IN_PROGRESS", queryRepository.countByStatus(Query.QueryStatus.IN_PROGRESS));
        statusDistribution.put("RESOLVED", queryRepository.countByStatus(Query.QueryStatus.RESOLVED));
        statusDistribution.put("CLOSED", queryRepository.countByStatus(Query.QueryStatus.CLOSED));
        analytics.put("statusDistribution", statusDistribution);
        
        return analytics;
    }
    
    public Map<String, Object> getUserAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        // User registration trends (last 12 months)
        LocalDateTime twelveMonthsAgo = LocalDateTime.now().minus(12, ChronoUnit.MONTHS);
        List<User> recentUsers = userRepository.findByCreatedAtAfter(twelveMonthsAgo);
        
        Map<String, Long> monthlyRegistrations = recentUsers.stream()
                .collect(Collectors.groupingBy(
                        user -> user.getCreatedAt().getYear() + "-" + String.format("%02d", user.getCreatedAt().getMonthValue()),
                        Collectors.counting()
                ));
        analytics.put("monthlyRegistrations", monthlyRegistrations);
        
        // User role distribution
        Map<String, Long> roleDistribution = new HashMap<>();
        roleDistribution.put("FARMER", userRepository.countByRole(User.UserRole.FARMER));
        roleDistribution.put("EXPERT", userRepository.countByRole(User.UserRole.EXPERT));
        roleDistribution.put("ADMIN", userRepository.countByRole(User.UserRole.ADMIN));
        analytics.put("roleDistribution", roleDistribution);
        
        // Geographic distribution of farmers
        List<Object[]> stateDistribution = userRepository.findFarmerStateDistribution();
        List<Map<String, Object>> farmerByState = stateDistribution.stream()
                .map(row -> {
                    Map<String, Object> stateData = new HashMap<>();
                    stateData.put("state", row[0]);
                    stateData.put("farmerCount", row[1]);
                    return stateData;
                })
                .collect(Collectors.toList());
        analytics.put("farmersByState", farmerByState);
        
        return analytics;
    }
    
    public Map<String, Object> getContentAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        // Most discussed crops in forum
        List<Object[]> cropDiscussionCounts = discussionPostRepository.findCropDiscussionCounts();
        List<Map<String, Object>> topDiscussedCrops = cropDiscussionCounts.stream()
                .limit(10)
                .map(row -> {
                    Map<String, Object> cropData = new HashMap<>();
                    cropData.put("cropName", row[0]);
                    cropData.put("discussionCount", row[1]);
                    return cropData;
                })
                .collect(Collectors.toList());
        analytics.put("topDiscussedCrops", topDiscussedCrops);
        
        // Most common diseases
        List<Object[]> diseaseCounts = queryRepository.findDiseaseQueryCounts();
        List<Map<String, Object>> topDiseases = diseaseCounts.stream()
                .limit(10)
                .map(row -> {
                    Map<String, Object> diseaseData = new HashMap<>();
                    diseaseData.put("diseaseName", row[0]);
                    diseaseData.put("queryCount", row[1]);
                    return diseaseData;
                })
                .collect(Collectors.toList());
        analytics.put("topDiseases", topDiseases);
        
        // Forum activity
        long totalPosts = discussionPostRepository.count();
        long totalComments = discussionCommentRepository.count();
        long approvedPosts = discussionPostRepository.countByIsApprovedTrue();
        long pendingPosts = discussionPostRepository.countByIsApprovedFalse();
        
        Map<String, Long> forumStats = new HashMap<>();
        forumStats.put("totalPosts", totalPosts);
        forumStats.put("totalComments", totalComments);
        forumStats.put("approvedPosts", approvedPosts);
        forumStats.put("pendingPosts", pendingPosts);
        analytics.put("forumActivity", forumStats);
        
        return analytics;
    }
    
    public Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();
        
        // Database health checks
        long userCount = userRepository.count();
        long queryCount = queryRepository.count();
        long notificationCount = notificationRepository.count();
        
        Map<String, Long> databaseHealth = new HashMap<>();
        databaseHealth.put("userCount", userCount);
        databaseHealth.put("queryCount", queryCount);
        databaseHealth.put("notificationCount", notificationCount);
        health.put("database", databaseHealth);
        
        // System performance indicators
        long unreadNotifications = notificationRepository.countByIsReadFalse();
        long pendingApprovals = userRepository.countByIsApprovedFalse();
        long pendingQueries = queryRepository.countByStatus(Query.QueryStatus.PENDING);
        
        Map<String, Long> performance = new HashMap<>();
        performance.put("unreadNotifications", unreadNotifications);
        performance.put("pendingApprovals", pendingApprovals);
        performance.put("pendingQueries", pendingQueries);
        health.put("performance", performance);
        
        return health;
    }
}
