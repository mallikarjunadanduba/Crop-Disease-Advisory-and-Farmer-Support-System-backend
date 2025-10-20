package com.systemminds.cdafss.controller;

import com.systemminds.cdafss.dto.ApiResponse;
import com.systemminds.cdafss.entity.DiscussionPost;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.service.AuthService;
import com.systemminds.cdafss.service.DiscussionPostService;
import com.systemminds.cdafss.service.FileUploadService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/discussion/posts")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class DiscussionPostController {
    
    private final DiscussionPostService discussionPostService;
    private final AuthService authService;
    private final FileUploadService fileUploadService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> getAllPosts() {
        List<DiscussionPost> posts = discussionPostService.getAllApprovedPosts();
        return ResponseEntity.ok(ApiResponse.success("Posts retrieved successfully", posts));
    }
    
    @GetMapping("/pinned")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> getPinnedPosts() {
        List<DiscussionPost> posts = discussionPostService.getPinnedPosts();
        return ResponseEntity.ok(ApiResponse.success("Pinned posts", posts));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DiscussionPost>> getPostById(@PathVariable Long id) {
        return discussionPostService.getPostById(id)
                .map(post -> {
                    discussionPostService.incrementViewCount(id);
                    return ResponseEntity.ok(ApiResponse.success("Post retrieved successfully", post));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> getPostsByCategory(
            @PathVariable DiscussionPost.PostCategory category) {
        List<DiscussionPost> posts = discussionPostService.getPostsByCategory(category);
        return ResponseEntity.ok(ApiResponse.success("Posts by category", posts));
    }
    
    @GetMapping("/crop/{cropId}")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> getPostsByCropId(@PathVariable Long cropId) {
        List<DiscussionPost> posts = discussionPostService.getPostsByCropId(cropId);
        return ResponseEntity.ok(ApiResponse.success("Posts by crop", posts));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> searchPosts(@RequestParam String keyword) {
        List<DiscussionPost> posts = discussionPostService.searchPostsByKeyword(keyword);
        return ResponseEntity.ok(ApiResponse.success("Search results", posts));
    }
    
    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> getPopularPosts() {
        List<DiscussionPost> posts = discussionPostService.getPostsOrderByLikes();
        return ResponseEntity.ok(ApiResponse.success("Popular posts", posts));
    }
    
    @GetMapping("/trending")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> getTrendingPosts() {
        List<DiscussionPost> posts = discussionPostService.getPostsOrderByViews();
        return ResponseEntity.ok(ApiResponse.success("Trending posts", posts));
    }
    
    @GetMapping("/my-posts")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> getMyPosts() {
        User user = authService.getCurrentUser();
        List<DiscussionPost> posts = discussionPostService.getPostsByAuthorId(user.getId());
        return ResponseEntity.ok(ApiResponse.success("My posts", posts));
    }
    
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> getPendingPosts() {
        List<DiscussionPost> posts = discussionPostService.getPendingApprovalPosts();
        return ResponseEntity.ok(ApiResponse.success("Pending posts", posts));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<DiscussionPost>> createPost(@RequestBody DiscussionPost post) {
        try {
            User author = authService.getCurrentUser();
            DiscussionPost createdPost = discussionPostService.createPost(post, author);
            return ResponseEntity.ok(ApiResponse.success("Post created successfully", createdPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create post: " + e.getMessage()));
        }
    }
    
    @PostMapping("/with-image")
    public ResponseEntity<ApiResponse<DiscussionPost>> createPostWithImage(
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("category") DiscussionPost.PostCategory category,
            @RequestParam(value = "cropId", required = false) Long cropId,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        try {
            User author = authService.getCurrentUser();
            
            DiscussionPost post = new DiscussionPost();
            post.setTitle(title);
            post.setContent(content);
            post.setCategory(category);
            
            // Handle image upload
            if (image != null && !image.isEmpty()) {
                String imagePath = fileUploadService.uploadFile(image, "posts");
                post.setImageUrl(fileUploadService.getFileUrl(imagePath));
            }
            
            DiscussionPost createdPost = discussionPostService.createPost(post, author);
            return ResponseEntity.ok(ApiResponse.success("Post with image created successfully", createdPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create post with image: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DiscussionPost>> updatePost(
            @PathVariable Long id, @RequestBody DiscussionPost post) {
        try {
            DiscussionPost updatedPost = discussionPostService.updatePost(id, post);
            return ResponseEntity.ok(ApiResponse.success("Post updated successfully", updatedPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update post: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<DiscussionPost>> approvePost(@PathVariable Long id) {
        try {
            DiscussionPost approvedPost = discussionPostService.approvePost(id);
            return ResponseEntity.ok(ApiResponse.success("Post approved successfully", approvedPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to approve post: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/pin")
    public ResponseEntity<ApiResponse<DiscussionPost>> pinPost(@PathVariable Long id) {
        try {
            DiscussionPost pinnedPost = discussionPostService.pinPost(id);
            return ResponseEntity.ok(ApiResponse.success("Post pinned successfully", pinnedPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to pin post: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/unpin")
    public ResponseEntity<ApiResponse<DiscussionPost>> unpinPost(@PathVariable Long id) {
        try {
            DiscussionPost unpinnedPost = discussionPostService.unpinPost(id);
            return ResponseEntity.ok(ApiResponse.success("Post unpinned successfully", unpinnedPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to unpin post: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<ApiResponse<DiscussionPost>> likePost(@PathVariable Long id) {
        try {
            DiscussionPost likedPost = discussionPostService.incrementLikeCount(id);
            return ResponseEntity.ok(ApiResponse.success("Post liked successfully", likedPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to like post: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePost(@PathVariable Long id) {
        try {
            discussionPostService.deletePost(id);
            return ResponseEntity.ok(ApiResponse.success("Post deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to delete post: " + e.getMessage()));
        }
    }
    
    // Moderation endpoints for Admin/Expert roles
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> getAllPostsForModeration() {
        try {
            List<DiscussionPost> posts = discussionPostService.getAllPosts();
            return ResponseEntity.ok(ApiResponse.success("All posts for moderation", posts));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get posts for moderation: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<DiscussionPost>> rejectPost(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        try {
            DiscussionPost rejectedPost = discussionPostService.rejectPost(id, reason);
            return ResponseEntity.ok(ApiResponse.success("Post rejected successfully", rejectedPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to reject post: " + e.getMessage()));
        }
    }
    
    @PostMapping("/admin/bulk-approve")
    public ResponseEntity<ApiResponse<Map<String, Object>>> bulkApprovePosts(
            @RequestBody Map<String, Object> bulkData) {
        try {
            Map<String, Object> result = discussionPostService.bulkApprovePosts(bulkData);
            return ResponseEntity.ok(ApiResponse.success("Bulk approval completed", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to bulk approve posts: " + e.getMessage()));
        }
    }
    
    @PostMapping("/admin/bulk-reject")
    public ResponseEntity<ApiResponse<Map<String, Object>>> bulkRejectPosts(
            @RequestBody Map<String, Object> bulkData) {
        try {
            Map<String, Object> result = discussionPostService.bulkRejectPosts(bulkData);
            return ResponseEntity.ok(ApiResponse.success("Bulk rejection completed", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to bulk reject posts: " + e.getMessage()));
        }
    }
    
    @GetMapping("/admin/moderation-stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getModerationStats() {
        try {
            Map<String, Object> stats = discussionPostService.getModerationStats();
            return ResponseEntity.ok(ApiResponse.success("Moderation statistics retrieved", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get moderation statistics: " + e.getMessage()));
        }
    }
    
    @GetMapping("/admin/search")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> searchPostsForModeration(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) DiscussionPost.PostCategory category,
            @RequestParam(required = false) Boolean isApproved,
            @RequestParam(required = false) Long authorId) {
        try {
            List<DiscussionPost> posts = discussionPostService.searchPostsForModeration(keyword, category, isApproved, authorId);
            return ResponseEntity.ok(ApiResponse.success("Search results for moderation", posts));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to search posts for moderation: " + e.getMessage()));
        }
    }
}
