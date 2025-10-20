package com.systemminds.cdafss.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.systemminds.cdafss.dto.ApiResponse;
import com.systemminds.cdafss.entity.Query;
import com.systemminds.cdafss.entity.QueryResponse;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.service.AuthService;
import com.systemminds.cdafss.service.FileUploadService;
import com.systemminds.cdafss.service.QueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/queries")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class QueryController {
    
    private final QueryService queryService;
    private final AuthService authService;
    private final FileUploadService fileUploadService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Query>>> getAllQueries() {
        List<Query> queries = queryService.getAllQueries();
        return ResponseEntity.ok(ApiResponse.success("Queries retrieved successfully", queries));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Query>> getQueryById(@PathVariable Long id) {
        return queryService.getQueryById(id)
                .map(query -> ResponseEntity.ok(ApiResponse.success("Query retrieved successfully", query)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/farmer")
    public ResponseEntity<ApiResponse<List<Query>>> getFarmerQueries() {
        User farmer = authService.getCurrentUser();
        List<Query> queries = queryService.getQueriesByFarmerId(farmer.getId());
        return ResponseEntity.ok(ApiResponse.success("Farmer queries", queries));
    }
    
    @GetMapping("/expert")
    public ResponseEntity<ApiResponse<List<Query>>> getExpertQueries() {
        User expert = authService.getCurrentUser();
        List<Query> queries = queryService.getQueriesByExpertId(expert.getId());
        return ResponseEntity.ok(ApiResponse.success("Expert queries", queries));
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<Query>>> getQueriesByStatus(@PathVariable Query.QueryStatus status) {
        List<Query> queries = queryService.getQueriesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Queries by status", queries));
    }
    
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<Query>>> getPendingQueries() {
        List<Query> queries = queryService.getPendingQueries();
        return ResponseEntity.ok(ApiResponse.success("Pending queries", queries));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Query>>> searchQueries(@RequestParam String keyword) {
        List<Query> queries = queryService.searchQueriesByKeyword(keyword);
        return ResponseEntity.ok(ApiResponse.success("Search results", queries));
    }
    
    @GetMapping("/crop/{cropId}")
    public ResponseEntity<ApiResponse<List<Query>>> getQueriesByCropId(@PathVariable Long cropId) {
        List<Query> queries = queryService.getQueriesByCropId(cropId);
        return ResponseEntity.ok(ApiResponse.success("Queries by crop", queries));
    }
    
    @GetMapping("/disease/{diseaseId}")
    public ResponseEntity<ApiResponse<List<Query>>> getQueriesByDiseaseId(@PathVariable Long diseaseId) {
        List<Query> queries = queryService.getQueriesByDiseaseId(diseaseId);
        return ResponseEntity.ok(ApiResponse.success("Queries by disease", queries));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Query>> createQuery(@Valid @RequestBody Query query) {
        try {
            User farmer = authService.getCurrentUser();
            Query createdQuery = queryService.createQuery(query, farmer);
            return ResponseEntity.ok(ApiResponse.success("Query created successfully", createdQuery));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create query: " + e.getMessage()));
        }
    }
    
    @PostMapping("/with-image")
    public ResponseEntity<ApiResponse<Query>> createQueryWithImage(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam(value = "cropId", required = false) Long cropId,
            @RequestParam(value = "diseaseId", required = false) Long diseaseId,
            @RequestParam(value = "priority", defaultValue = "MEDIUM") String priority,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        try {
            User farmer = authService.getCurrentUser();
            
            Query query = new Query();
            query.setTitle(title);
            query.setDescription(description);
            query.setPriority(priority);
            
            // Handle image upload
            if (image != null && !image.isEmpty()) {
                String imagePath = fileUploadService.uploadFile(image, "queries");
                query.setImageUrl(fileUploadService.getFileUrl(imagePath));
            }
            
            Query createdQuery = queryService.createQuery(query, farmer);
            return ResponseEntity.ok(ApiResponse.success("Query with image created successfully", createdQuery));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create query with image: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{queryId}/assign")
    public ResponseEntity<ApiResponse<Query>> assignQueryToExpert(@PathVariable Long queryId) {
        try {
            User expert = authService.getCurrentUser();
            Query assignedQuery = queryService.assignQueryToExpert(queryId, expert);
            return ResponseEntity.ok(ApiResponse.success("Query assigned successfully", assignedQuery));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to assign query: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{queryId}/responses")
    public ResponseEntity<ApiResponse<QueryResponse>> addResponse(
            @PathVariable Long queryId, @Valid @RequestBody QueryResponse response) {
        try {
            User expert = authService.getCurrentUser();
            Query query = queryService.getQueryById(queryId)
                    .orElseThrow(() -> new RuntimeException("Query not found"));
            response.setQuery(query);
            QueryResponse savedResponse = queryService.addResponse(response, expert);
            return ResponseEntity.ok(ApiResponse.success("Response added successfully", savedResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to add response: " + e.getMessage()));
        }
    }
    
    @GetMapping("/{queryId}/responses")
    public ResponseEntity<ApiResponse<List<QueryResponse>>> getQueryResponses(@PathVariable Long queryId) {
        List<QueryResponse> responses = queryService.getResponsesByQueryId(queryId);
        return ResponseEntity.ok(ApiResponse.success("Query responses", responses));
    }
    
    @GetMapping("/expert/responses")
    public ResponseEntity<ApiResponse<List<QueryResponse>>> getExpertResponses() {
        User expert = authService.getCurrentUser();
        List<QueryResponse> responses = queryService.getResponsesByExpertId(expert.getId());
        return ResponseEntity.ok(ApiResponse.success("Expert responses", responses));
    }
    
    @PostMapping("/{queryId}/close")
    public ResponseEntity<ApiResponse<Void>> closeQuery(@PathVariable Long queryId) {
        try {
            queryService.closeQuery(queryId);
            return ResponseEntity.ok(ApiResponse.success("Query closed successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to close query: " + e.getMessage()));
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Object>> getQueryStats() {
        try {
            Object stats = new Object() {
            };
            return ResponseEntity.ok(ApiResponse.success("Query statistics", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get statistics: " + e.getMessage()));
        }
    }
}
