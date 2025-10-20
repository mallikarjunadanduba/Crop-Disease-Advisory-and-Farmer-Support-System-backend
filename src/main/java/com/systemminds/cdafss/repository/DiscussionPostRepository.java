package com.systemminds.cdafss.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.systemminds.cdafss.entity.DiscussionPost;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DiscussionPostRepository extends JpaRepository<DiscussionPost, Long> {
    
    List<DiscussionPost> findByIsApprovedTrueOrderByCreatedAtDesc();
    
    List<DiscussionPost> findByIsApprovedTrueAndIsPinnedTrueOrderByCreatedAtDesc();
    
    List<DiscussionPost> findByAuthorIdOrderByCreatedAtDesc(Long authorId);
    
    List<DiscussionPost> findByCategoryOrderByCreatedAtDesc(DiscussionPost.PostCategory category);
    
    List<DiscussionPost> findByCropIdOrderByCreatedAtDesc(Long cropId);
    
    @Query("SELECT dp FROM DiscussionPost dp WHERE dp.isApproved = true AND dp.category = :category ORDER BY dp.createdAt DESC")
    List<DiscussionPost> findApprovedByCategory(@Param("category") DiscussionPost.PostCategory category);
    
    @Query("SELECT dp FROM DiscussionPost dp WHERE dp.isApproved = true AND dp.crop.id = :cropId ORDER BY dp.createdAt DESC")
    List<DiscussionPost> findApprovedByCropId(@Param("cropId") Long cropId);
    
    @Query("SELECT dp FROM DiscussionPost dp WHERE dp.isApproved = true AND (dp.title ILIKE %:keyword% OR dp.content ILIKE %:keyword%) ORDER BY dp.createdAt DESC")
    List<DiscussionPost> findApprovedByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT dp FROM DiscussionPost dp WHERE dp.isApproved = false ORDER BY dp.createdAt ASC")
    List<DiscussionPost> findPendingApproval();
    
    @Query("SELECT dp FROM DiscussionPost dp WHERE dp.isApproved = true ORDER BY dp.likeCount DESC, dp.createdAt DESC")
    List<DiscussionPost> findApprovedOrderByLikes();
    
    @Query("SELECT dp FROM DiscussionPost dp WHERE dp.isApproved = true ORDER BY dp.viewCount DESC, dp.createdAt DESC")
    List<DiscussionPost> findApprovedOrderByViews();
    
    @Query("SELECT COUNT(dp) FROM DiscussionPost dp WHERE dp.author.id = :authorId")
    Long countByAuthorId(@Param("authorId") Long authorId);
    
    @Query("SELECT COUNT(dp) FROM DiscussionPost dp WHERE dp.isApproved = false")
    Long countPendingApproval();
    
    Long countByCreatedAtAfter(LocalDateTime date);
    
    Long countByIsApprovedTrue();
    
    @Query("SELECT c.name, COUNT(dp) FROM DiscussionPost dp JOIN dp.crop c WHERE dp.isApproved = true GROUP BY c.name ORDER BY COUNT(dp) DESC")
    List<Object[]> findCropDiscussionCounts();
    
    Long countByCategory(DiscussionPost.PostCategory category);
    
    List<DiscussionPost> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(String title, String content);
    
    Long countByIsApprovedFalse();
}
