package com.systemminds.cdafss.controller;

import com.systemminds.cdafss.dto.ApiResponse;
import com.systemminds.cdafss.entity.GovernmentScheme;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.service.AuthService;
import com.systemminds.cdafss.service.GovernmentSchemeService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/government-schemes")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class GovernmentSchemeController {
    
    private final GovernmentSchemeService governmentSchemeService;
    private final AuthService authService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<GovernmentScheme>>> getAllSchemes() {
        List<GovernmentScheme> schemes = governmentSchemeService.getAllSchemes();
        return ResponseEntity.ok(ApiResponse.success("Schemes retrieved successfully", schemes));
    }
    
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<GovernmentScheme>>> getActiveSchemes() {
        List<GovernmentScheme> schemes = governmentSchemeService.getActiveSchemes();
        return ResponseEntity.ok(ApiResponse.success("Active schemes", schemes));
    }
    
    @GetMapping("/currently-active")
    public ResponseEntity<ApiResponse<List<GovernmentScheme>>> getCurrentlyActiveSchemes() {
        List<GovernmentScheme> schemes = governmentSchemeService.getCurrentlyActiveSchemes();
        return ResponseEntity.ok(ApiResponse.success("Currently active schemes", schemes));
    }
    
    @GetMapping("/expired")
    public ResponseEntity<ApiResponse<List<GovernmentScheme>>> getExpiredSchemes() {
        List<GovernmentScheme> schemes = governmentSchemeService.getExpiredSchemes();
        return ResponseEntity.ok(ApiResponse.success("Expired schemes", schemes));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GovernmentScheme>> getSchemeById(@PathVariable Long id) {
        return governmentSchemeService.getSchemeById(id)
                .map(scheme -> ResponseEntity.ok(ApiResponse.success("Scheme retrieved successfully", scheme)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<GovernmentScheme>>> searchSchemesByName(@RequestParam String name) {
        List<GovernmentScheme> schemes = governmentSchemeService.searchSchemesByName(name);
        return ResponseEntity.ok(ApiResponse.success("Search results", schemes));
    }
    
    @GetMapping("/search/description")
    public ResponseEntity<ApiResponse<List<GovernmentScheme>>> searchSchemesByDescription(@RequestParam String keyword) {
        List<GovernmentScheme> schemes = governmentSchemeService.searchSchemesByDescription(keyword);
        return ResponseEntity.ok(ApiResponse.success("Search results", schemes));
    }
    
    @GetMapping("/search/eligibility")
    public ResponseEntity<ApiResponse<List<GovernmentScheme>>> searchSchemesByEligibility(@RequestParam String criteria) {
        List<GovernmentScheme> schemes = governmentSchemeService.searchSchemesByEligibility(criteria);
        return ResponseEntity.ok(ApiResponse.success("Search results", schemes));
    }
    
    @GetMapping("/my-schemes")
    public ResponseEntity<ApiResponse<List<GovernmentScheme>>> getMySchemes() {
        User user = authService.getCurrentUser();
        List<GovernmentScheme> schemes = governmentSchemeService.getSchemesByCreatedBy(user.getId());
        return ResponseEntity.ok(ApiResponse.success("My schemes", schemes));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<GovernmentScheme>> createScheme(@RequestBody GovernmentScheme scheme) {
        try {
            User user = authService.getCurrentUser();
            GovernmentScheme createdScheme = governmentSchemeService.createScheme(scheme, user);
            return ResponseEntity.ok(ApiResponse.success("Scheme created successfully", createdScheme));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create scheme: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GovernmentScheme>> updateScheme(
            @PathVariable Long id, @RequestBody GovernmentScheme scheme) {
        try {
            GovernmentScheme updatedScheme = governmentSchemeService.updateScheme(id, scheme);
            return ResponseEntity.ok(ApiResponse.success("Scheme updated successfully", updatedScheme));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update scheme: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteScheme(@PathVariable Long id) {
        try {
            governmentSchemeService.deleteScheme(id);
            return ResponseEntity.ok(ApiResponse.success("Scheme deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to delete scheme: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activateScheme(@PathVariable Long id) {
        try {
            governmentSchemeService.activateScheme(id);
            return ResponseEntity.ok(ApiResponse.success("Scheme activated successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to activate scheme: " + e.getMessage()));
        }
    }
}
