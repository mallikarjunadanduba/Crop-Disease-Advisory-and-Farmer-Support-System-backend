package com.systemminds.cdafss.service;

import com.systemminds.cdafss.entity.Crop;
import com.systemminds.cdafss.repository.CropRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CropService {
    
    private final CropRepository cropRepository;
    
    public List<Crop> getAllCrops() {
        return cropRepository.findByIsActiveTrue();
    }
    
    public Optional<Crop> getCropById(Long id) {
        return cropRepository.findById(id);
    }
    
    public Optional<Crop> getCropByName(String name) {
        return cropRepository.findByName(name);
    }
    
    public List<Crop> searchCropsByName(String name) {
        return cropRepository.findByNameContainingIgnoreCase(name);
    }
    
    public List<Crop> getCropsByGrowingSeason(String season) {
        return cropRepository.findByGrowingSeasonContaining(season);
    }
    
    public List<Crop> getCropsByFamily(String family) {
        return cropRepository.findByFamilyContaining(family);
    }
    
    public List<String> getAllFamilies() {
        return cropRepository.findDistinctFamilies();
    }
    
    public List<String> getAllGrowingSeasons() {
        return cropRepository.findDistinctGrowingSeasons();
    }
    
    public Crop createCrop(Crop crop) {
        if (cropRepository.existsByName(crop.getName())) {
            throw new RuntimeException("Crop with this name already exists");
        }
        return cropRepository.save(crop);
    }
    
    public Crop updateCrop(Long id, Crop updatedCrop) {
        Crop crop = cropRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Crop not found"));
        
        crop.setName(updatedCrop.getName());
        crop.setDescription(updatedCrop.getDescription());
        crop.setScientificName(updatedCrop.getScientificName());
        crop.setFamily(updatedCrop.getFamily());
        crop.setGrowingSeason(updatedCrop.getGrowingSeason());
        crop.setClimateRequirements(updatedCrop.getClimateRequirements());
        crop.setSoilRequirements(updatedCrop.getSoilRequirements());
        crop.setWaterRequirements(updatedCrop.getWaterRequirements());
        crop.setHarvestingPeriod(updatedCrop.getHarvestingPeriod());
        crop.setYieldPerHectare(updatedCrop.getYieldPerHectare());
        
        return cropRepository.save(crop);
    }
    
    public void deleteCrop(Long id) {
        Crop crop = cropRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Crop not found"));
        crop.setIsActive(false);
        cropRepository.save(crop);
    }
}
