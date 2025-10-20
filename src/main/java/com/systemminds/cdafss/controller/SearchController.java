package com.systemminds.cdafss.controller;

import com.systemminds.cdafss.dto.ApiResponse;
import com.systemminds.cdafss.entity.*;
import com.systemminds.cdafss.service.SearchService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class SearchController {
    
    private final SearchService searchService;
    
    @GetMapping("/global")
    public ResponseEntity<ApiResponse<Map<String, Object>>> globalSearch(
            @RequestParam String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Map<String, Object> results = searchService.globalSearch(keyword, type, page, size);
            return ResponseEntity.ok(ApiResponse.success("Search completed successfully", results));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Search failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/crops")
    public ResponseEntity<ApiResponse<List<Crop>>> searchCrops(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String season) {
        try {
            List<Crop> crops = searchService.searchCrops(keyword, category, season);
            return ResponseEntity.ok(ApiResponse.success("Crops search completed", crops));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Crop search failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/diseases")
    public ResponseEntity<ApiResponse<List<Disease>>> searchDiseases(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long cropId,
            @RequestParam(required = false) String severity) {
        try {
            List<Disease> diseases = searchService.searchDiseases(keyword, cropId, severity);
            return ResponseEntity.ok(ApiResponse.success("Diseases search completed", diseases));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Disease search failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/queries")
    public ResponseEntity<ApiResponse<List<Query>>> searchQueries(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long farmerId,
            @RequestParam(required = false) Long expertId,
            @RequestParam(required = false) Long cropId) {
        try {
            List<Query> queries = searchService.searchQueries(keyword, status, farmerId, expertId, cropId);
            return ResponseEntity.ok(ApiResponse.success("Queries search completed", queries));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Query search failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/posts")
    public ResponseEntity<ApiResponse<List<DiscussionPost>>> searchPosts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) DiscussionPost.PostCategory category,
            @RequestParam(required = false) Boolean isApproved,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) Long cropId) {
        try {
            List<DiscussionPost> posts = searchService.searchPosts(keyword, category, isApproved, authorId, cropId);
            return ResponseEntity.ok(ApiResponse.success("Posts search completed", posts));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Post search failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/schemes")
    public ResponseEntity<ApiResponse<List<GovernmentScheme>>> searchSchemes(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String eligibility,
            @RequestParam(required = false) Boolean isActive) {
        try {
            List<GovernmentScheme> schemes = searchService.searchSchemes(keyword, eligibility, isActive);
            return ResponseEntity.ok(ApiResponse.success("Schemes search completed", schemes));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Scheme search failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> searchUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) User.UserRole role,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district) {
        try {
            List<User> users = searchService.searchUsers(keyword, role, state, district);
            return ResponseEntity.ok(ApiResponse.success("Users search completed", users));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("User search failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/suggestions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSearchSuggestions(
            @RequestParam String keyword) {
        try {
            Map<String, Object> suggestions = searchService.getSearchSuggestions(keyword);
            return ResponseEntity.ok(ApiResponse.success("Search suggestions retrieved", suggestions));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get suggestions: " + e.getMessage()));
        }
    }
    
    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPopularSearches() {
        try {
            Map<String, Object> popular = searchService.getPopularSearches();
            return ResponseEntity.ok(ApiResponse.success("Popular searches retrieved", popular));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get popular searches: " + e.getMessage()));
        }
    }
}
