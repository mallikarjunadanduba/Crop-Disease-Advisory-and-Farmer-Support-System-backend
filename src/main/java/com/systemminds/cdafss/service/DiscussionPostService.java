package com.systemminds.cdafss.service;

import com.systemminds.cdafss.entity.DiscussionPost;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.repository.DiscussionPostRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class DiscussionPostService {
    
    private final DiscussionPostRepository discussionPostRepository;
    
    public List<DiscussionPost> getAllApprovedPosts() {
        return discussionPostRepository.findByIsApprovedTrueOrderByCreatedAtDesc();
    }
    
    public List<DiscussionPost> getPinnedPosts() {
        return discussionPostRepository.findByIsApprovedTrueAndIsPinnedTrueOrderByCreatedAtDesc();
    }
    
    public List<DiscussionPost> getPostsByAuthorId(Long authorId) {
        return discussionPostRepository.findByAuthorIdOrderByCreatedAtDesc(authorId);
    }
    
    public List<DiscussionPost> getPostsByCategory(DiscussionPost.PostCategory category) {
        return discussionPostRepository.findApprovedByCategory(category);
    }
    
    public List<DiscussionPost> getPostsByCropId(Long cropId) {
        return discussionPostRepository.findApprovedByCropId(cropId);
    }
    
    public List<DiscussionPost> searchPostsByKeyword(String keyword) {
        return discussionPostRepository.findApprovedByKeyword(keyword);
    }
    
    public List<DiscussionPost> getPendingApprovalPosts() {
        return discussionPostRepository.findPendingApproval();
    }
    
    public List<DiscussionPost> getPostsOrderByLikes() {
        return discussionPostRepository.findApprovedOrderByLikes();
    }
    
    public List<DiscussionPost> getPostsOrderByViews() {
        return discussionPostRepository.findApprovedOrderByViews();
    }
    
    public Optional<DiscussionPost> getPostById(Long id) {
        return discussionPostRepository.findById(id);
    }
    
    public DiscussionPost createPost(DiscussionPost post, User author) {
        post.setAuthor(author);
        post.setIsApproved(author.getRole() == User.UserRole.ADMIN); // Admins' posts are auto-approved
        return discussionPostRepository.save(post);
    }
    
    public DiscussionPost updatePost(Long id, DiscussionPost updatedPost) {
        DiscussionPost post = discussionPostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        
        post.setTitle(updatedPost.getTitle());
        post.setContent(updatedPost.getContent());
        post.setImageUrl(updatedPost.getImageUrl());
        post.setCategory(updatedPost.getCategory());
        post.setCrop(updatedPost.getCrop());
        
        return discussionPostRepository.save(post);
    }
    
    public DiscussionPost approvePost(Long id) {
        DiscussionPost post = discussionPostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        post.setIsApproved(true);
        return discussionPostRepository.save(post);
    }
    
    public DiscussionPost pinPost(Long id) {
        DiscussionPost post = discussionPostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        post.setIsPinned(true);
        return discussionPostRepository.save(post);
    }
    
    public DiscussionPost unpinPost(Long id) {
        DiscussionPost post = discussionPostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        post.setIsPinned(false);
        return discussionPostRepository.save(post);
    }
    
    public DiscussionPost incrementViewCount(Long id) {
        DiscussionPost post = discussionPostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        post.setViewCount(post.getViewCount() + 1);
        return discussionPostRepository.save(post);
    }
    
    public DiscussionPost incrementLikeCount(Long id) {
        DiscussionPost post = discussionPostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        post.setLikeCount(post.getLikeCount() + 1);
        return discussionPostRepository.save(post);
    }
    
    public void deletePost(Long id) {
        discussionPostRepository.deleteById(id);
    }
    
    public Long getPostCountByAuthorId(Long authorId) {
        return discussionPostRepository.countByAuthorId(authorId);
    }
    
    public Long getPendingApprovalCount() {
        return discussionPostRepository.countPendingApproval();
    }
    
    // Moderation methods
    public List<DiscussionPost> getAllPosts() {
        return discussionPostRepository.findAll();
    }
    
    public DiscussionPost rejectPost(Long id, String reason) {
        DiscussionPost post = discussionPostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        post.setIsApproved(false);
        // In a real implementation, you might want to store the rejection reason
        return discussionPostRepository.save(post);
    }
    
    public Map<String, Object> bulkApprovePosts(Map<String, Object> bulkData) {
        Map<String, Object> result = new HashMap<>();
        int approvedCount = 0;
        int failedCount = 0;
        
        if (bulkData.containsKey("ids")) {
            List<Long> ids = (List<Long>) bulkData.get("ids");
            for (Long id : ids) {
                try {
                    DiscussionPost post = discussionPostRepository.findById(id)
                            .orElseThrow(() -> new RuntimeException("Post not found"));
                    post.setIsApproved(true);
                    discussionPostRepository.save(post);
                    approvedCount++;
                } catch (Exception e) {
                    failedCount++;
                }
            }
        } else if (bulkData.containsKey("category")) {
            DiscussionPost.PostCategory category = DiscussionPost.PostCategory.valueOf((String) bulkData.get("category"));
            List<DiscussionPost> posts = discussionPostRepository.findByCategoryOrderByCreatedAtDesc(category);
            for (DiscussionPost post : posts) {
                try {
                    post.setIsApproved(true);
                    discussionPostRepository.save(post);
                    approvedCount++;
                } catch (Exception e) {
                    failedCount++;
                }
            }
        }
        
        result.put("approvedCount", approvedCount);
        result.put("failedCount", failedCount);
        return result;
    }
    
    public Map<String, Object> bulkRejectPosts(Map<String, Object> bulkData) {
        Map<String, Object> result = new HashMap<>();
        int rejectedCount = 0;
        int failedCount = 0;
        
        if (bulkData.containsKey("ids")) {
            List<Long> ids = (List<Long>) bulkData.get("ids");
            for (Long id : ids) {
                try {
                    DiscussionPost post = discussionPostRepository.findById(id)
                            .orElseThrow(() -> new RuntimeException("Post not found"));
                    post.setIsApproved(false);
                    discussionPostRepository.save(post);
                    rejectedCount++;
                } catch (Exception e) {
                    failedCount++;
                }
            }
        }
        
        result.put("rejectedCount", rejectedCount);
        result.put("failedCount", failedCount);
        return result;
    }
    
    public Map<String, Object> getModerationStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalPosts = discussionPostRepository.count();
        long approvedPosts = discussionPostRepository.countByIsApprovedTrue();
        long pendingPosts = discussionPostRepository.countPendingApproval();
        long rejectedPosts = totalPosts - approvedPosts - pendingPosts;
        
        // Count by category
        Map<String, Long> categoryStats = new HashMap<>();
        for (DiscussionPost.PostCategory category : DiscussionPost.PostCategory.values()) {
            long count = discussionPostRepository.countByCategory(category);
            categoryStats.put(category.name(), count);
        }
        
        // Recent activity (last 7 days)
        long recentPosts = discussionPostRepository.countByCreatedAtAfter(
                java.time.LocalDateTime.now().minusDays(7));
        
        stats.put("totalPosts", totalPosts);
        stats.put("approvedPosts", approvedPosts);
        stats.put("pendingPosts", pendingPosts);
        stats.put("rejectedPosts", rejectedPosts);
        stats.put("categoryStats", categoryStats);
        stats.put("recentPosts", recentPosts);
        
        return stats;
    }
    
    public List<DiscussionPost> searchPostsForModeration(String keyword, DiscussionPost.PostCategory category, 
                                                        Boolean isApproved, Long authorId) {
        List<DiscussionPost> posts = discussionPostRepository.findAll();
        
        return posts.stream()
                .filter(post -> keyword == null || post.getTitle().toLowerCase().contains(keyword.toLowerCase()) 
                        || post.getContent().toLowerCase().contains(keyword.toLowerCase()))
                .filter(post -> category == null || post.getCategory() == category)
                .filter(post -> isApproved == null || post.getIsApproved().equals(isApproved))
                .filter(post -> authorId == null || post.getAuthor().getId().equals(authorId))
                .collect(Collectors.toList());
    }
}
