package com.systemminds.cdafss.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.systemminds.cdafss.dto.ApiResponse;
import com.systemminds.cdafss.entity.DiscussionComment;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.service.AuthService;
import com.systemminds.cdafss.service.DiscussionCommentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/discussion/comments")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class DiscussionCommentController {
    
    private final DiscussionCommentService discussionCommentService;
    private final AuthService authService;
    
    @GetMapping("/post/{postId}")
    public ResponseEntity<ApiResponse<List<DiscussionComment>>> getCommentsByPostId(@PathVariable Long postId) {
        List<DiscussionComment> comments = discussionCommentService.getCommentsByPostId(postId);
        return ResponseEntity.ok(ApiResponse.success("Comments retrieved successfully", comments));
    }
    
    @GetMapping("/post/{postId}/top-level")
    public ResponseEntity<ApiResponse<List<DiscussionComment>>> getTopLevelCommentsByPostId(@PathVariable Long postId) {
        List<DiscussionComment> comments = discussionCommentService.getTopLevelCommentsByPostId(postId);
        return ResponseEntity.ok(ApiResponse.success("Top-level comments", comments));
    }
    
    @GetMapping("/parent/{parentCommentId}")
    public ResponseEntity<ApiResponse<List<DiscussionComment>>> getRepliesByParentId(@PathVariable Long parentCommentId) {
        List<DiscussionComment> comments = discussionCommentService.getRepliesByParentId(parentCommentId);
        return ResponseEntity.ok(ApiResponse.success("Replies", comments));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DiscussionComment>> getCommentById(@PathVariable Long id) {
        return discussionCommentService.getCommentById(id)
                .map(comment -> ResponseEntity.ok(ApiResponse.success("Comment retrieved successfully", comment)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/my-comments")
    public ResponseEntity<ApiResponse<List<DiscussionComment>>> getMyComments() {
        User user = authService.getCurrentUser();
        List<DiscussionComment> comments = discussionCommentService.getCommentsByAuthorId(user.getId());
        return ResponseEntity.ok(ApiResponse.success("My comments", comments));
    }
    
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<DiscussionComment>>> getPendingComments() {
        List<DiscussionComment> comments = discussionCommentService.getPendingApprovalComments();
        return ResponseEntity.ok(ApiResponse.success("Pending comments", comments));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<DiscussionComment>> createComment(@RequestBody DiscussionComment comment) {
        try {
            User author = authService.getCurrentUser();
            DiscussionComment createdComment = discussionCommentService.createComment(comment, author);
            return ResponseEntity.ok(ApiResponse.success("Comment created successfully", createdComment));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create comment: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DiscussionComment>> updateComment(
            @PathVariable Long id, @RequestBody DiscussionComment comment) {
        try {
            DiscussionComment updatedComment = discussionCommentService.updateComment(id, comment);
            return ResponseEntity.ok(ApiResponse.success("Comment updated successfully", updatedComment));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update comment: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<DiscussionComment>> approveComment(@PathVariable Long id) {
        try {
            DiscussionComment approvedComment = discussionCommentService.approveComment(id);
            return ResponseEntity.ok(ApiResponse.success("Comment approved successfully", approvedComment));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to approve comment: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<ApiResponse<DiscussionComment>> likeComment(@PathVariable Long id) {
        try {
            DiscussionComment likedComment = discussionCommentService.incrementLikeCount(id);
            return ResponseEntity.ok(ApiResponse.success("Comment liked successfully", likedComment));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to like comment: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(@PathVariable Long id) {
        try {
            discussionCommentService.deleteComment(id);
            return ResponseEntity.ok(ApiResponse.success("Comment deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to delete comment: " + e.getMessage()));
        }
    }
}
