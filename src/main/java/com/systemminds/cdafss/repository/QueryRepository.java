package com.systemminds.cdafss.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.systemminds.cdafss.entity.Query;
import com.systemminds.cdafss.entity.User;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface QueryRepository extends JpaRepository<Query, Long> {
    
    List<Query> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);
    
    List<Query> findByExpertIdOrderByCreatedAtDesc(Long expertId);
    
    List<Query> findByStatusOrderByCreatedAtDesc(Query.QueryStatus status);
    
    List<Query> findByCropIdOrderByCreatedAtDesc(Long cropId);
    
    List<Query> findByDiseaseIdOrderByCreatedAtDesc(Long diseaseId);
    
    @org.springframework.data.jpa.repository.Query("SELECT q FROM Query q WHERE q.farmer.id = :farmerId AND q.status = :status ORDER BY q.createdAt DESC")
    List<Query> findByFarmerIdAndStatus(@Param("farmerId") Long farmerId, @Param("status") Query.QueryStatus status);
    
    @org.springframework.data.jpa.repository.Query("SELECT q FROM Query q WHERE q.expert.id = :expertId AND q.status = :status ORDER BY q.createdAt DESC")
    List<Query> findByExpertIdAndStatus(@Param("expertId") Long expertId, @Param("status") Query.QueryStatus status);
    
    @org.springframework.data.jpa.repository.Query("SELECT q FROM Query q WHERE q.status = 'PENDING' ORDER BY q.priority DESC, q.createdAt ASC")
    List<Query> findPendingQueriesOrderByPriority();
    
    @org.springframework.data.jpa.repository.Query("SELECT q FROM Query q WHERE q.title ILIKE %:keyword% OR q.description ILIKE %:keyword% ORDER BY q.createdAt DESC")
    List<Query> findByKeyword(@Param("keyword") String keyword);
    
    @org.springframework.data.jpa.repository.Query("SELECT q FROM Query q WHERE q.crop.id = :cropId AND q.status = :status ORDER BY q.createdAt DESC")
    List<Query> findByCropIdAndStatus(@Param("cropId") Long cropId, @Param("status") Query.QueryStatus status);
    
    @org.springframework.data.jpa.repository.Query("SELECT COUNT(q) FROM Query q WHERE q.status = :status")
    Long countByStatus(@Param("status") Query.QueryStatus status);
    
    @org.springframework.data.jpa.repository.Query("SELECT COUNT(q) FROM Query q WHERE q.farmer.id = :farmerId")
    Long countByFarmerId(@Param("farmerId") Long farmerId);
    
    @org.springframework.data.jpa.repository.Query("SELECT COUNT(q) FROM Query q WHERE q.expert.id = :expertId")
    Long countByExpertId(@Param("expertId") Long expertId);
    
    @org.springframework.data.jpa.repository.Query("SELECT COUNT(q) FROM Query q WHERE q.createdAt > :date")
    Long countByCreatedAtAfter(@Param("date") LocalDateTime date);
    
    @org.springframework.data.jpa.repository.Query("SELECT c.name, COUNT(q) FROM Query q JOIN q.crop c GROUP BY c.name ORDER BY COUNT(q) DESC")
    List<Object[]> findCropQueryCounts();
    
    @org.springframework.data.jpa.repository.Query("SELECT d.name, COUNT(q) FROM Query q JOIN q.disease d GROUP BY d.name ORDER BY COUNT(q) DESC")
    List<Object[]> findDiseaseQueryCounts();
    
    List<Query> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
    
    List<Query> findByStatus(Query.QueryStatus status);
}
