package com.systemminds.cdafss.service;

import com.systemminds.cdafss.entity.Query;
import com.systemminds.cdafss.entity.QueryResponse;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.repository.QueryRepository;
import com.systemminds.cdafss.repository.QueryResponseRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class QueryService {
    
    private final QueryRepository queryRepository;
    private final QueryResponseRepository queryResponseRepository;
    private final NotificationService notificationService;
    
    public List<Query> getAllQueries() {
        return queryRepository.findAll();
    }
    
    public Optional<Query> getQueryById(Long id) {
        return queryRepository.findById(id);
    }
    
    public List<Query> getQueriesByFarmerId(Long farmerId) {
        return queryRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId);
    }
    
    public List<Query> getQueriesByExpertId(Long expertId) {
        return queryRepository.findByExpertIdOrderByCreatedAtDesc(expertId);
    }
    
    public List<Query> getQueriesByStatus(Query.QueryStatus status) {
        return queryRepository.findByStatusOrderByCreatedAtDesc(status);
    }
    
    public List<Query> getPendingQueries() {
        return queryRepository.findPendingQueriesOrderByPriority();
    }
    
    public List<Query> searchQueriesByKeyword(String keyword) {
        return queryRepository.findByKeyword(keyword);
    }
    
    public List<Query> getQueriesByCropId(Long cropId) {
        return queryRepository.findByCropIdOrderByCreatedAtDesc(cropId);
    }
    
    public List<Query> getQueriesByDiseaseId(Long diseaseId) {
        return queryRepository.findByDiseaseIdOrderByCreatedAtDesc(diseaseId);
    }
    
    public Query createQuery(Query query, User farmer) {
        query.setFarmer(farmer);
        query.setStatus(Query.QueryStatus.PENDING);
        Query savedQuery = queryRepository.save(query);
        
        // Notify experts about new query
        notificationService.notifyExpertsAboutNewQuery(savedQuery);
        
        return savedQuery;
    }
    
    public Query assignQueryToExpert(Long queryId, User expert) {
        Query query = queryRepository.findById(queryId)
                .orElseThrow(() -> new RuntimeException("Query not found"));
        
        query.setExpert(expert);
        query.setStatus(Query.QueryStatus.IN_PROGRESS);
        
        return queryRepository.save(query);
    }
    
    public QueryResponse addResponse(QueryResponse response, User expert) {
        response.setExpert(expert);
        QueryResponse savedResponse = queryResponseRepository.save(response);
        
        // Update query status if it's marked as solution
        if (response.getIsSolution()) {
            Query query = response.getQuery();
            query.setStatus(Query.QueryStatus.RESOLVED);
            query.setResolvedAt(LocalDateTime.now());
            queryRepository.save(query);
            
            // Notify farmer about solution
            notificationService.notifyFarmerAboutSolution(query, savedResponse);
        } else {
            // Notify farmer about response
            notificationService.notifyFarmerAboutResponse(response.getQuery(), savedResponse);
        }
        
        return savedResponse;
    }
    
    public List<QueryResponse> getResponsesByQueryId(Long queryId) {
        return queryResponseRepository.findByQueryIdOrderByCreatedAtAsc(queryId);
    }
    
    public List<QueryResponse> getResponsesByExpertId(Long expertId) {
        return queryResponseRepository.findByExpertIdOrderByCreatedAtDesc(expertId);
    }
    
    public void closeQuery(Long queryId) {
        Query query = queryRepository.findById(queryId)
                .orElseThrow(() -> new RuntimeException("Query not found"));
        query.setStatus(Query.QueryStatus.CLOSED);
        queryRepository.save(query);
    }
    
    public Long getQueryCountByStatus(Query.QueryStatus status) {
        return queryRepository.countByStatus(status);
    }
    
    public Long getQueryCountByFarmerId(Long farmerId) {
        return queryRepository.countByFarmerId(farmerId);
    }
    
    public Long getQueryCountByExpertId(Long expertId) {
        return queryRepository.countByExpertId(expertId);
    }
}
