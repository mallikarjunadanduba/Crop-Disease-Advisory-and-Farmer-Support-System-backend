package com.systemminds.cdafss.controller;

import com.systemminds.cdafss.dto.ApiResponse;
import com.systemminds.cdafss.entity.Disease;
import com.systemminds.cdafss.service.DiseaseService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/diseases")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class DiseaseController {
    
    private final DiseaseService diseaseService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Disease>>> getAllDiseases() {
        List<Disease> diseases = diseaseService.getAllDiseases();
        return ResponseEntity.ok(ApiResponse.success("Diseases retrieved successfully", diseases));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Disease>> getDiseaseById(@PathVariable Long id) {
        return diseaseService.getDiseaseById(id)
                .map(disease -> ResponseEntity.ok(ApiResponse.success("Disease retrieved successfully", disease)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/crop/{cropId}")
    public ResponseEntity<ApiResponse<List<Disease>>> getDiseasesByCropId(@PathVariable Long cropId) {
        List<Disease> diseases = diseaseService.getDiseasesByCropId(cropId);
        return ResponseEntity.ok(ApiResponse.success("Diseases by crop", diseases));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Disease>>> searchDiseasesByName(@RequestParam String name) {
        List<Disease> diseases = diseaseService.searchDiseasesByName(name);
        return ResponseEntity.ok(ApiResponse.success("Search results", diseases));
    }
    
    @GetMapping("/symptoms")
    public ResponseEntity<ApiResponse<List<Disease>>> searchDiseasesBySymptoms(@RequestParam String symptoms) {
        List<Disease> diseases = diseaseService.searchDiseasesBySymptoms(symptoms);
        return ResponseEntity.ok(ApiResponse.success("Diseases by symptoms", diseases));
    }
    
    @GetMapping("/severity/{severity}")
    public ResponseEntity<ApiResponse<List<Disease>>> getDiseasesBySeverity(@PathVariable String severity) {
        List<Disease> diseases = diseaseService.getDiseasesBySeverityLevel(severity);
        return ResponseEntity.ok(ApiResponse.success("Diseases by severity", diseases));
    }
    
    @GetMapping("/stage/{stage}")
    public ResponseEntity<ApiResponse<List<Disease>>> getDiseasesByStage(@PathVariable String stage) {
        List<Disease> diseases = diseaseService.getDiseasesByAffectedStage(stage);
        return ResponseEntity.ok(ApiResponse.success("Diseases by stage", diseases));
    }
    
    @GetMapping("/crop/{cropId}/severity/{severity}")
    public ResponseEntity<ApiResponse<List<Disease>>> getDiseasesByCropAndSeverity(
            @PathVariable Long cropId, @PathVariable String severity) {
        List<Disease> diseases = diseaseService.getDiseasesByCropAndSeverity(cropId, severity);
        return ResponseEntity.ok(ApiResponse.success("Diseases by crop and severity", diseases));
    }
    
    @GetMapping("/severity-levels")
    public ResponseEntity<ApiResponse<List<String>>> getAllSeverityLevels() {
        List<String> levels = diseaseService.getAllSeverityLevels();
        return ResponseEntity.ok(ApiResponse.success("Severity levels", levels));
    }
    
    @GetMapping("/affected-stages")
    public ResponseEntity<ApiResponse<List<String>>> getAllAffectedStages() {
        List<String> stages = diseaseService.getAllAffectedStages();
        return ResponseEntity.ok(ApiResponse.success("Affected stages", stages));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Disease>> createDisease(@RequestBody Disease disease) {
        try {
            Disease createdDisease = diseaseService.createDisease(disease);
            return ResponseEntity.ok(ApiResponse.success("Disease created successfully", createdDisease));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create disease: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Disease>> updateDisease(@PathVariable Long id, @RequestBody Disease disease) {
        try {
            Disease updatedDisease = diseaseService.updateDisease(id, disease);
            return ResponseEntity.ok(ApiResponse.success("Disease updated successfully", updatedDisease));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update disease: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDisease(@PathVariable Long id) {
        try {
            diseaseService.deleteDisease(id);
            return ResponseEntity.ok(ApiResponse.success("Disease deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to delete disease: " + e.getMessage()));
        }
    }
}
