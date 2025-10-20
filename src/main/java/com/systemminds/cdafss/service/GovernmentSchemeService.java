package com.systemminds.cdafss.service;

import com.systemminds.cdafss.entity.GovernmentScheme;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.repository.GovernmentSchemeRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class GovernmentSchemeService {
    
    private final GovernmentSchemeRepository governmentSchemeRepository;
    private final NotificationService notificationService;
    
    public List<GovernmentScheme> getAllSchemes() {
        return governmentSchemeRepository.findByIsActiveTrueOrderByCreatedAtDesc();
    }
    
    public List<GovernmentScheme> getActiveSchemes() {
        return governmentSchemeRepository.findActiveSchemes(LocalDate.now());
    }
    
    public List<GovernmentScheme> getCurrentlyActiveSchemes() {
        return governmentSchemeRepository.findCurrentlyActiveSchemes(LocalDate.now());
    }
    
    public List<GovernmentScheme> getExpiredSchemes() {
        return governmentSchemeRepository.findExpiredSchemes(LocalDate.now());
    }
    
    public Optional<GovernmentScheme> getSchemeById(Long id) {
        return governmentSchemeRepository.findById(id);
    }
    
    public List<GovernmentScheme> searchSchemesByName(String name) {
        return governmentSchemeRepository.findByNameContainingIgnoreCase(name);
    }
    
    public List<GovernmentScheme> searchSchemesByDescription(String keyword) {
        return governmentSchemeRepository.findByDescriptionContaining(keyword);
    }
    
    public List<GovernmentScheme> searchSchemesByEligibility(String criteria) {
        return governmentSchemeRepository.findByEligibilityCriteriaContaining(criteria);
    }
    
    public List<GovernmentScheme> getSchemesByCreatedBy(Long createdById) {
        return governmentSchemeRepository.findByCreatedById(createdById);
    }
    
    public GovernmentScheme createScheme(GovernmentScheme scheme, User createdBy) {
        scheme.setCreatedBy(createdBy);
        GovernmentScheme savedScheme = governmentSchemeRepository.save(scheme);
        
        // Notify farmers about new scheme
        notificationService.notifyFarmersAboutNewScheme(savedScheme);
        
        return savedScheme;
    }
    
    public GovernmentScheme updateScheme(Long id, GovernmentScheme updatedScheme) {
        GovernmentScheme scheme = governmentSchemeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scheme not found"));
        
        scheme.setName(updatedScheme.getName());
        scheme.setDescription(updatedScheme.getDescription());
        scheme.setEligibilityCriteria(updatedScheme.getEligibilityCriteria());
        scheme.setBenefits(updatedScheme.getBenefits());
        scheme.setApplicationProcess(updatedScheme.getApplicationProcess());
        scheme.setOfficialWebsite(updatedScheme.getOfficialWebsite());
        scheme.setContactInfo(updatedScheme.getContactInfo());
        scheme.setStartDate(updatedScheme.getStartDate());
        scheme.setEndDate(updatedScheme.getEndDate());
        
        return governmentSchemeRepository.save(scheme);
    }
    
    public void deleteScheme(Long id) {
        GovernmentScheme scheme = governmentSchemeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scheme not found"));
        scheme.setIsActive(false);
        governmentSchemeRepository.save(scheme);
    }
    
    public void activateScheme(Long id) {
        GovernmentScheme scheme = governmentSchemeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scheme not found"));
        scheme.setIsActive(true);
        governmentSchemeRepository.save(scheme);
    }
}
