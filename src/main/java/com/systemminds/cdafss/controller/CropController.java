package com.systemminds.cdafss.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.systemminds.cdafss.dto.ApiResponse;
import com.systemminds.cdafss.entity.Crop;
import com.systemminds.cdafss.service.CropService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/crops")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class CropController {
    
    private final CropService cropService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Crop>>> getAllCrops() {
        List<Crop> crops = cropService.getAllCrops();
        return ResponseEntity.ok(ApiResponse.success("Crops retrieved successfully", crops));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Crop>> getCropById(@PathVariable Long id) {
        return cropService.getCropById(id)
                .map(crop -> ResponseEntity.ok(ApiResponse.success("Crop retrieved successfully", crop)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Crop>>> searchCropsByName(@RequestParam String name) {
        List<Crop> crops = cropService.searchCropsByName(name);
        return ResponseEntity.ok(ApiResponse.success("Search results", crops));
    }
    
    @GetMapping("/season/{season}")
    public ResponseEntity<ApiResponse<List<Crop>>> getCropsBySeason(@PathVariable String season) {
        List<Crop> crops = cropService.getCropsByGrowingSeason(season);
        return ResponseEntity.ok(ApiResponse.success("Crops by season", crops));
    }
    
    @GetMapping("/family/{family}")
    public ResponseEntity<ApiResponse<List<Crop>>> getCropsByFamily(@PathVariable String family) {
        List<Crop> crops = cropService.getCropsByFamily(family);
        return ResponseEntity.ok(ApiResponse.success("Crops by family", crops));
    }
    
    @GetMapping("/families")
    public ResponseEntity<ApiResponse<List<String>>> getAllFamilies() {
        List<String> families = cropService.getAllFamilies();
        return ResponseEntity.ok(ApiResponse.success("Crop families", families));
    }
    
    @GetMapping("/seasons")
    public ResponseEntity<ApiResponse<List<String>>> getAllSeasons() {
        List<String> seasons = cropService.getAllGrowingSeasons();
        return ResponseEntity.ok(ApiResponse.success("Growing seasons", seasons));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Crop>> createCrop(@RequestBody Crop crop) {
        try {
            Crop createdCrop = cropService.createCrop(crop);
            return ResponseEntity.ok(ApiResponse.success("Crop created successfully", createdCrop));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create crop: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Crop>> updateCrop(@PathVariable Long id, @RequestBody Crop crop) {
        try {
            Crop updatedCrop = cropService.updateCrop(id, crop);
            return ResponseEntity.ok(ApiResponse.success("Crop updated successfully", updatedCrop));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update crop: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCrop(@PathVariable Long id) {
        try {
            cropService.deleteCrop(id);
            return ResponseEntity.ok(ApiResponse.success("Crop deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to delete crop: " + e.getMessage()));
        }
    }
}
