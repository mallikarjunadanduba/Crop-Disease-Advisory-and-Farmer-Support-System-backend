package com.systemminds.cdafss.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.systemminds.cdafss.entity.Disease;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiseaseRepository extends JpaRepository<Disease, Long> {
    
    List<Disease> findByCropIdAndIsActiveTrue(Long cropId);
    
    List<Disease> findByIsActiveTrue();
    
    @Query("SELECT d FROM Disease d LEFT JOIN FETCH d.crop WHERE d.crop.id = :cropId AND d.isActive = true")
    List<Disease> findActiveDiseasesByCropId(@Param("cropId") Long cropId);
    
    @Query("SELECT d FROM Disease d LEFT JOIN FETCH d.crop WHERE d.isActive = true")
    List<Disease> findActiveDiseasesWithCrop();
    
    @Query("SELECT d FROM Disease d LEFT JOIN FETCH d.crop WHERE d.id = :id")
    Optional<Disease> findByIdWithCrop(@Param("id") Long id);
    
    @Query("SELECT d FROM Disease d WHERE d.name ILIKE %:name% AND d.isActive = true")
    List<Disease> findByNameContainingIgnoreCase(@Param("name") String name);
    
    @Query("SELECT d FROM Disease d WHERE d.symptoms ILIKE %:symptom% AND d.isActive = true")
    List<Disease> findBySymptomsContaining(@Param("symptom") String symptom);
    
    @Query("SELECT d FROM Disease d WHERE d.severityLevel = :severity AND d.isActive = true")
    List<Disease> findBySeverityLevel(@Param("severity") String severity);
    
    @Query("SELECT d FROM Disease d WHERE d.affectedStage = :stage AND d.isActive = true")
    List<Disease> findByAffectedStage(@Param("stage") String stage);
    
    @Query("SELECT d FROM Disease d WHERE d.crop.id = :cropId AND d.severityLevel = :severity AND d.isActive = true")
    List<Disease> findByCropIdAndSeverityLevel(@Param("cropId") Long cropId, @Param("severity") String severity);
    
    @Query("SELECT DISTINCT d.severityLevel FROM Disease d WHERE d.isActive = true")
    List<String> findDistinctSeverityLevels();
    
    @Query("SELECT DISTINCT d.affectedStage FROM Disease d WHERE d.isActive = true")
    List<String> findDistinctAffectedStages();
    
    List<Disease> findByNameContainingIgnoreCaseOrSymptomsContainingIgnoreCase(String name, String symptoms);
    
    Optional<Disease> findByName(String name);
}
