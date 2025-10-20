package com.systemminds.cdafss.service;

import com.systemminds.cdafss.entity.DiscussionComment;
import com.systemminds.cdafss.entity.DiscussionPost;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.repository.DiscussionCommentRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DiscussionCommentService {
    
    private final DiscussionCommentRepository discussionCommentRepository;
    
    public List<DiscussionComment> getCommentsByPostId(Long postId) {
        return discussionCommentRepository.findApprovedByPostId(postId);
    }
    
    public List<DiscussionComment> getTopLevelCommentsByPostId(Long postId) {
        return discussionCommentRepository.findTopLevelApprovedByPostId(postId);
    }
    
    public List<DiscussionComment> getRepliesByParentId(Long parentCommentId) {
        return discussionCommentRepository.findApprovedRepliesByParentId(parentCommentId);
    }
    
    public List<DiscussionComment> getCommentsByAuthorId(Long authorId) {
        return discussionCommentRepository.findByAuthorIdOrderByCreatedAtDesc(authorId);
    }
    
    public List<DiscussionComment> getPendingApprovalComments() {
        return discussionCommentRepository.findPendingApproval();
    }
    
    public List<DiscussionComment> getCommentsOrderByLikes(Long postId) {
        return discussionCommentRepository.findByPostIdOrderByLikes(postId);
    }
    
    public Optional<DiscussionComment> getCommentById(Long id) {
        return discussionCommentRepository.findById(id);
    }
    
    public DiscussionComment createComment(DiscussionComment comment, User author) {
        comment.setAuthor(author);
        comment.setIsApproved(true); // Comments are auto-approved
        return discussionCommentRepository.save(comment);
    }
    
    public DiscussionComment updateComment(Long id, DiscussionComment updatedComment) {
        DiscussionComment comment = discussionCommentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        
        comment.setContent(updatedComment.getContent());
        
        return discussionCommentRepository.save(comment);
    }
    
    public DiscussionComment approveComment(Long id) {
        DiscussionComment comment = discussionCommentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        comment.setIsApproved(true);
        return discussionCommentRepository.save(comment);
    }
    
    public DiscussionComment incrementLikeCount(Long id) {
        DiscussionComment comment = discussionCommentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        comment.setLikeCount(comment.getLikeCount() + 1);
        return discussionCommentRepository.save(comment);
    }
    
    public void deleteComment(Long id) {
        discussionCommentRepository.deleteById(id);
    }
    
    public Long getCommentCountByAuthorId(Long authorId) {
        return discussionCommentRepository.countByAuthorId(authorId);
    }
    
    public Long getCommentCountByPostId(Long postId) {
        return discussionCommentRepository.countByPostId(postId);
    }
    
    public Long getPendingApprovalCount() {
        return discussionCommentRepository.countPendingApproval();
    }
}
