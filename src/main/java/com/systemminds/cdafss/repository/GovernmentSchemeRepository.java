package com.systemminds.cdafss.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.systemminds.cdafss.entity.GovernmentScheme;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface GovernmentSchemeRepository extends JpaRepository<GovernmentScheme, Long> {
    
    List<GovernmentScheme> findByIsActiveTrueOrderByCreatedAtDesc();
    
    @Query("SELECT gs FROM GovernmentScheme gs WHERE gs.isActive = true AND (gs.endDate IS NULL OR gs.endDate >= :currentDate) ORDER BY gs.createdAt DESC")
    List<GovernmentScheme> findActiveSchemes(@Param("currentDate") LocalDate currentDate);
    
    @Query("SELECT gs FROM GovernmentScheme gs WHERE gs.name ILIKE %:name% AND gs.isActive = true")
    List<GovernmentScheme> findByNameContainingIgnoreCase(@Param("name") String name);
    
    @Query("SELECT gs FROM GovernmentScheme gs WHERE gs.description ILIKE %:keyword% AND gs.isActive = true")
    List<GovernmentScheme> findByDescriptionContaining(@Param("keyword") String keyword);
    
    @Query("SELECT gs FROM GovernmentScheme gs WHERE gs.eligibilityCriteria ILIKE %:criteria% AND gs.isActive = true")
    List<GovernmentScheme> findByEligibilityCriteriaContaining(@Param("criteria") String criteria);
    
    @Query("SELECT gs FROM GovernmentScheme gs WHERE gs.createdBy.id = :createdById ORDER BY gs.createdAt DESC")
    List<GovernmentScheme> findByCreatedById(@Param("createdById") Long createdById);
    
    @Query("SELECT gs FROM GovernmentScheme gs WHERE gs.startDate <= :currentDate AND (gs.endDate IS NULL OR gs.endDate >= :currentDate) AND gs.isActive = true")
    List<GovernmentScheme> findCurrentlyActiveSchemes(@Param("currentDate") LocalDate currentDate);
    
    @Query("SELECT gs FROM GovernmentScheme gs WHERE gs.endDate < :currentDate AND gs.isActive = true")
    List<GovernmentScheme> findExpiredSchemes(@Param("currentDate") LocalDate currentDate);
    
    List<GovernmentScheme> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description);
}
