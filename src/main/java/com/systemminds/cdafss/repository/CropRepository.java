package com.systemminds.cdafss.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.systemminds.cdafss.entity.Crop;

import java.util.List;
import java.util.Optional;

@Repository
public interface CropRepository extends JpaRepository<Crop, Long> {
    
    Optional<Crop> findByName(String name);
    
    boolean existsByName(String name);
    
    List<Crop> findByIsActiveTrue();
    
    @Query("SELECT c FROM Crop c WHERE c.name ILIKE %:name% AND c.isActive = true")
    List<Crop> findByNameContainingIgnoreCase(@Param("name") String name);
    
    @Query("SELECT c FROM Crop c WHERE c.growingSeason ILIKE %:season% AND c.isActive = true")
    List<Crop> findByGrowingSeasonContaining(@Param("season") String season);
    
    @Query("SELECT c FROM Crop c WHERE c.family ILIKE %:family% AND c.isActive = true")
    List<Crop> findByFamilyContaining(@Param("family") String family);
    
    @Query("SELECT DISTINCT c.family FROM Crop c WHERE c.isActive = true")
    List<String> findDistinctFamilies();
    
    @Query("SELECT DISTINCT c.growingSeason FROM Crop c WHERE c.isActive = true")
    List<String> findDistinctGrowingSeasons();
    
    List<Crop> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description);
}
