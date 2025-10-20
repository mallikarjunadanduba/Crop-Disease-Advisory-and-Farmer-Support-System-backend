package com.systemminds.cdafss.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.systemminds.cdafss.entity.QueryResponse;

import java.util.List;

@Repository
public interface QueryResponseRepository extends JpaRepository<QueryResponse, Long> {
    
    List<QueryResponse> findByQueryIdOrderByCreatedAtAsc(Long queryId);
    
    List<QueryResponse> findByExpertIdOrderByCreatedAtDesc(Long expertId);
    
    @Query("SELECT qr FROM QueryResponse qr WHERE qr.query.id = :queryId AND qr.isSolution = true")
    List<QueryResponse> findSolutionsByQueryId(@Param("queryId") Long queryId);
    
    @Query("SELECT qr FROM QueryResponse qr WHERE qr.expert.id = :expertId AND qr.isSolution = true")
    List<QueryResponse> findSolutionsByExpertId(@Param("expertId") Long expertId);
    
    @Query("SELECT COUNT(qr) FROM QueryResponse qr WHERE qr.expert.id = :expertId")
    Long countByExpertId(@Param("expertId") Long expertId);
    
    @Query("SELECT COUNT(qr) FROM QueryResponse qr WHERE qr.query.id = :queryId")
    Long countByQueryId(@Param("queryId") Long queryId);
}
