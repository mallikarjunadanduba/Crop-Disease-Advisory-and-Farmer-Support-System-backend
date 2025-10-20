package com.systemminds.cdafss.service;

import com.systemminds.cdafss.entity.*;
import com.systemminds.cdafss.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SearchService {
    
    private final CropRepository cropRepository;
    private final DiseaseRepository diseaseRepository;
    private final QueryRepository queryRepository;
    private final DiscussionPostRepository discussionPostRepository;
    private final GovernmentSchemeRepository governmentSchemeRepository;
    private final UserRepository userRepository;
    
    public Map<String, Object> globalSearch(String keyword, String type, int page, int size) {
        Map<String, Object> results = new HashMap<>();
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        
        String searchTerm = keyword.trim().toLowerCase();
        
        // Search crops
        if (type == null || type.equals("crops") || type.equals("all")) {
            List<Crop> crops = cropRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(searchTerm, searchTerm);
            results.put("crops", crops.stream().limit(size).collect(Collectors.toList()));
        }
        
        // Search diseases
        if (type == null || type.equals("diseases") || type.equals("all")) {
            List<Disease> diseases = diseaseRepository.findByNameContainingIgnoreCaseOrSymptomsContainingIgnoreCase(searchTerm, searchTerm);
            results.put("diseases", diseases.stream().limit(size).collect(Collectors.toList()));
        }
        
        // Search queries
        if (type == null || type.equals("queries") || type.equals("all")) {
            List<Query> queries = queryRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(searchTerm, searchTerm);
            results.put("queries", queries.stream().limit(size).collect(Collectors.toList()));
        }
        
        // Search discussion posts
        if (type == null || type.equals("posts") || type.equals("all")) {
            List<DiscussionPost> posts = discussionPostRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(searchTerm, searchTerm);
            results.put("posts", posts.stream().limit(size).collect(Collectors.toList()));
        }
        
        // Search government schemes
        if (type == null || type.equals("schemes") || type.equals("all")) {
            List<GovernmentScheme> schemes = governmentSchemeRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(searchTerm, searchTerm);
            results.put("schemes", schemes.stream().limit(size).collect(Collectors.toList()));
        }
        
        // Search users (admin only)
        if (type == null || type.equals("users") || type.equals("all")) {
            List<User> users = userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(searchTerm, searchTerm);
            results.put("users", users.stream().limit(size).collect(Collectors.toList()));
        }
        
        return results;
    }
    
    public List<Crop> searchCrops(String keyword, String category, String season) {
        List<Crop> crops = cropRepository.findAll();
        
        return crops.stream()
                .filter(crop -> keyword == null || crop.getName().toLowerCase().contains(keyword.toLowerCase()) 
                        || crop.getDescription().toLowerCase().contains(keyword.toLowerCase())
                        || crop.getScientificName().toLowerCase().contains(keyword.toLowerCase()))
                .filter(crop -> category == null || crop.getFamily().toLowerCase().contains(category.toLowerCase()))
                .filter(crop -> season == null || crop.getGrowingSeason().toLowerCase().contains(season.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    public List<Disease> searchDiseases(String keyword, Long cropId, String severity) {
        List<Disease> diseases = diseaseRepository.findAll();
        
        return diseases.stream()
                .filter(disease -> keyword == null || disease.getName().toLowerCase().contains(keyword.toLowerCase())
                        || disease.getSymptoms().toLowerCase().contains(keyword.toLowerCase())
                        || disease.getCauses().toLowerCase().contains(keyword.toLowerCase())
                        || disease.getTreatment().toLowerCase().contains(keyword.toLowerCase()))
                .filter(disease -> cropId == null || disease.getCrop().getId().equals(cropId))
                .filter(disease -> severity == null || disease.getSeverityLevel().toLowerCase().contains(severity.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    public List<Query> searchQueries(String keyword, String status, Long farmerId, Long expertId, Long cropId) {
        List<Query> queries = queryRepository.findAll();
        
        return queries.stream()
                .filter(query -> keyword == null || query.getTitle().toLowerCase().contains(keyword.toLowerCase())
                        || query.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .filter(query -> status == null || query.getStatus().name().toLowerCase().contains(status.toLowerCase()))
                .filter(query -> farmerId == null || query.getFarmer().getId().equals(farmerId))
                .filter(query -> expertId == null || (query.getExpert() != null && query.getExpert().getId().equals(expertId)))
                .filter(query -> cropId == null || (query.getCrop() != null && query.getCrop().getId().equals(cropId)))
                .collect(Collectors.toList());
    }
    
    public List<DiscussionPost> searchPosts(String keyword, DiscussionPost.PostCategory category, 
                                          Boolean isApproved, Long authorId, Long cropId) {
        List<DiscussionPost> posts = discussionPostRepository.findAll();
        
        return posts.stream()
                .filter(post -> keyword == null || post.getTitle().toLowerCase().contains(keyword.toLowerCase())
                        || post.getContent().toLowerCase().contains(keyword.toLowerCase()))
                .filter(post -> category == null || post.getCategory() == category)
                .filter(post -> isApproved == null || post.getIsApproved().equals(isApproved))
                .filter(post -> authorId == null || post.getAuthor().getId().equals(authorId))
                .filter(post -> cropId == null || (post.getCrop() != null && post.getCrop().getId().equals(cropId)))
                .collect(Collectors.toList());
    }
    
    public List<GovernmentScheme> searchSchemes(String keyword, String eligibility, Boolean isActive) {
        List<GovernmentScheme> schemes = governmentSchemeRepository.findAll();
        
        return schemes.stream()
                .filter(scheme -> keyword == null || scheme.getName().toLowerCase().contains(keyword.toLowerCase())
                        || scheme.getDescription().toLowerCase().contains(keyword.toLowerCase())
                        || scheme.getBenefits().toLowerCase().contains(keyword.toLowerCase()))
                .filter(scheme -> eligibility == null || scheme.getEligibilityCriteria().toLowerCase().contains(eligibility.toLowerCase()))
                .filter(scheme -> isActive == null || scheme.getIsActive().equals(isActive))
                .collect(Collectors.toList());
    }
    
    public List<User> searchUsers(String keyword, User.UserRole role, String state, String district) {
        List<User> users = userRepository.findAll();
        
        return users.stream()
                .filter(user -> keyword == null || user.getName().toLowerCase().contains(keyword.toLowerCase())
                        || user.getEmail().toLowerCase().contains(keyword.toLowerCase())
                        || (user.getAddress() != null && user.getAddress().toLowerCase().contains(keyword.toLowerCase())))
                .filter(user -> role == null || user.getRole() == role)
                .filter(user -> state == null || (user.getState() != null && user.getState().toLowerCase().contains(state.toLowerCase())))
                .filter(user -> district == null || (user.getDistrict() != null && user.getDistrict().toLowerCase().contains(district.toLowerCase())))
                .collect(Collectors.toList());
    }
    
    public Map<String, Object> getSearchSuggestions(String keyword) {
        Map<String, Object> suggestions = new HashMap<>();
        
        if (keyword == null || keyword.trim().length() < 2) {
            return suggestions;
        }
        
        String searchTerm = keyword.trim().toLowerCase();
        
        // Get crop suggestions
        List<String> cropSuggestions = cropRepository.findAll().stream()
                .map(Crop::getName)
                .filter(name -> name.toLowerCase().contains(searchTerm))
                .limit(5)
                .collect(Collectors.toList());
        suggestions.put("crops", cropSuggestions);
        
        // Get disease suggestions
        List<String> diseaseSuggestions = diseaseRepository.findAll().stream()
                .map(Disease::getName)
                .filter(name -> name.toLowerCase().contains(searchTerm))
                .limit(5)
                .collect(Collectors.toList());
        suggestions.put("diseases", diseaseSuggestions);
        
        // Get scheme suggestions
        List<String> schemeSuggestions = governmentSchemeRepository.findAll().stream()
                .map(GovernmentScheme::getName)
                .filter(name -> name.toLowerCase().contains(searchTerm))
                .limit(5)
                .collect(Collectors.toList());
        suggestions.put("schemes", schemeSuggestions);
        
        return suggestions;
    }
    
    public Map<String, Object> getPopularSearches() {
        Map<String, Object> popular = new HashMap<>();
        
        // Get most searched crops (based on query count)
        List<Object[]> popularCrops = queryRepository.findCropQueryCounts();
        popular.put("popularCrops", popularCrops.stream().limit(10).collect(Collectors.toList()));
        
        // Get most searched diseases
        List<Object[]> popularDiseases = queryRepository.findDiseaseQueryCounts();
        popular.put("popularDiseases", popularDiseases.stream().limit(10).collect(Collectors.toList()));
        
        // Get most discussed topics
        List<Object[]> popularTopics = discussionPostRepository.findCropDiscussionCounts();
        popular.put("popularTopics", popularTopics.stream().limit(10).collect(Collectors.toList()));
        
        return popular;
    }
}
