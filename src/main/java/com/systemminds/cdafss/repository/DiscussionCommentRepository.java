package com.systemminds.cdafss.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.systemminds.cdafss.entity.DiscussionComment;

import java.util.List;

@Repository
public interface DiscussionCommentRepository extends JpaRepository<DiscussionComment, Long> {
    
    List<DiscussionComment> findByPostIdOrderByCreatedAtAsc(Long postId);
    
    List<DiscussionComment> findByAuthorIdOrderByCreatedAtDesc(Long authorId);
    
    List<DiscussionComment> findByParentCommentIdOrderByCreatedAtAsc(Long parentCommentId);
    
    @Query("SELECT dc FROM DiscussionComment dc WHERE dc.post.id = :postId AND dc.isApproved = true ORDER BY dc.createdAt ASC")
    List<DiscussionComment> findApprovedByPostId(@Param("postId") Long postId);
    
    @Query("SELECT dc FROM DiscussionComment dc WHERE dc.post.id = :postId AND dc.parentComment IS NULL AND dc.isApproved = true ORDER BY dc.createdAt ASC")
    List<DiscussionComment> findTopLevelApprovedByPostId(@Param("postId") Long postId);
    
    @Query("SELECT dc FROM DiscussionComment dc WHERE dc.parentComment.id = :parentCommentId AND dc.isApproved = true ORDER BY dc.createdAt ASC")
    List<DiscussionComment> findApprovedRepliesByParentId(@Param("parentCommentId") Long parentCommentId);
    
    @Query("SELECT dc FROM DiscussionComment dc WHERE dc.isApproved = false ORDER BY dc.createdAt ASC")
    List<DiscussionComment> findPendingApproval();
    
    @Query("SELECT dc FROM DiscussionComment dc WHERE dc.post.id = :postId ORDER BY dc.likeCount DESC, dc.createdAt ASC")
    List<DiscussionComment> findByPostIdOrderByLikes(@Param("postId") Long postId);
    
    @Query("SELECT COUNT(dc) FROM DiscussionComment dc WHERE dc.author.id = :authorId")
    Long countByAuthorId(@Param("authorId") Long authorId);
    
    @Query("SELECT COUNT(dc) FROM DiscussionComment dc WHERE dc.post.id = :postId")
    Long countByPostId(@Param("postId") Long postId);
    
    @Query("SELECT COUNT(dc) FROM DiscussionComment dc WHERE dc.isApproved = false")
    Long countPendingApproval();
}
