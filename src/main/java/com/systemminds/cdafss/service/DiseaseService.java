package com.systemminds.cdafss.service;

import com.systemminds.cdafss.entity.Disease;
import com.systemminds.cdafss.repository.DiseaseRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DiseaseService {
    
    private final DiseaseRepository diseaseRepository;
    
    public List<Disease> getAllDiseases() {
        return diseaseRepository.findActiveDiseasesWithCrop();
    }
    
    public Optional<Disease> getDiseaseById(Long id) {
        return diseaseRepository.findByIdWithCrop(id);
    }
    
    public List<Disease> getDiseasesByCropId(Long cropId) {
        return diseaseRepository.findActiveDiseasesByCropId(cropId);
    }
    
    public List<Disease> searchDiseasesByName(String name) {
        return diseaseRepository.findByNameContainingIgnoreCase(name);
    }
    
    public List<Disease> searchDiseasesBySymptoms(String symptoms) {
        return diseaseRepository.findBySymptomsContaining(symptoms);
    }
    
    public List<Disease> getDiseasesBySeverityLevel(String severity) {
        return diseaseRepository.findBySeverityLevel(severity);
    }
    
    public List<Disease> getDiseasesByAffectedStage(String stage) {
        return diseaseRepository.findByAffectedStage(stage);
    }
    
    public List<Disease> getDiseasesByCropAndSeverity(Long cropId, String severity) {
        return diseaseRepository.findByCropIdAndSeverityLevel(cropId, severity);
    }
    
    public List<String> getAllSeverityLevels() {
        return diseaseRepository.findDistinctSeverityLevels();
    }
    
    public List<String> getAllAffectedStages() {
        return diseaseRepository.findDistinctAffectedStages();
    }
    
    public Disease createDisease(Disease disease) {
        return diseaseRepository.save(disease);
    }
    
    public Disease updateDisease(Long id, Disease updatedDisease) {
        Disease disease = diseaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Disease not found"));
        
        disease.setName(updatedDisease.getName());
        disease.setScientificName(updatedDisease.getScientificName());
        disease.setSymptoms(updatedDisease.getSymptoms());
        disease.setCauses(updatedDisease.getCauses());
        disease.setPrevention(updatedDisease.getPrevention());
        disease.setTreatment(updatedDisease.getTreatment());
        disease.setFertilizerSuggestions(updatedDisease.getFertilizerSuggestions());
        disease.setPesticideSuggestions(updatedDisease.getPesticideSuggestions());
        disease.setSeverityLevel(updatedDisease.getSeverityLevel());
        disease.setAffectedStage(updatedDisease.getAffectedStage());
        disease.setAdditionalNotes(updatedDisease.getAdditionalNotes());
        
        return diseaseRepository.save(disease);
    }
    
    public void deleteDisease(Long id) {
        Disease disease = diseaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Disease not found"));
        disease.setIsActive(false);
        diseaseRepository.save(disease);
    }
}
