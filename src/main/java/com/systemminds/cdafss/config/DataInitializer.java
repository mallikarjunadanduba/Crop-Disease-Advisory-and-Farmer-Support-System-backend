package com.systemminds.cdafss.config;

import com.systemminds.cdafss.entity.*;
import com.systemminds.cdafss.repository.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final CropRepository cropRepository;
    private final DiseaseRepository diseaseRepository;
    private final GovernmentSchemeRepository governmentSchemeRepository;
    private final DiscussionPostRepository discussionPostRepository;
    private final QueryRepository queryRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        initializeAdminUser();
        initializeSampleUsers();
        initializeSampleCrops();
        initializeSampleDiseases();
        initializeSampleGovernmentSchemes();
        initializeSampleDiscussionPosts();
        initializeSampleQueries();
        
        log.info("🎉 Data initialization completed successfully!");
        log.info("📊 System is ready for use with comprehensive sample data");
    }
    
    private void initializeAdminUser() {
        // Check if admin user already exists
        if (userRepository.findByEmail("admin@system.com").isPresent()) {
            log.info("Admin user already exists, skipping creation");
            return;
        }
        
        try {
            // Create admin user
            User admin = new User();
            admin.setName("System Administrator");
            admin.setEmail("admin@system.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setMobileNumber("+1234567890");
            admin.setRole(User.UserRole.ADMIN);
            admin.setIsActive(true);
            admin.setIsApproved(true);
            admin.setAddress("System Headquarters");
            admin.setState("System State");
            admin.setDistrict("System District");
            admin.setPincode("000000");
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());
            
            userRepository.save(admin);
            
            log.info("✅ Admin user created successfully!");
            log.info("📧 Email: admin@system.com");
            log.info("🔑 Password: admin123");
            log.info("👤 Role: ADMIN");
            log.info("🔗 Login URL: http://localhost:8080/api/auth/login");
            
        } catch (Exception e) {
            log.error("❌ Failed to create admin user: {}", e.getMessage());
        }
    }
    
    private void initializeSampleCrops() {
        if (cropRepository.count() > 0) {
            log.info("Sample crops already exist, skipping creation");
            return;
        }
        
        try {
            // Create sample crops
            Crop wheat = createCrop("Wheat", "A cereal grain crop widely cultivated for its seed", 
                "Triticum aestivum", "Poaceae", "Rabi", "Cool and dry climate", 
                "Well-drained loamy soil", "Moderate water requirement", "120-150 days", "3-4 tons");
            
            Crop rice = createCrop("Rice", "A staple food crop for more than half the world's population", 
                "Oryza sativa", "Poaceae", "Kharif", "Warm and humid climate", 
                "Clayey soil with good water retention", "High water requirement", "100-120 days", "4-6 tons");
            
            Crop maize = createCrop("Maize", "A cereal grain crop also known as corn", 
                "Zea mays", "Poaceae", "Kharif", "Warm climate", 
                "Well-drained fertile soil", "Moderate water requirement", "80-100 days", "5-7 tons");
            
            Crop cotton = createCrop("Cotton", "A fiber crop grown for its soft, fluffy fiber", 
                "Gossypium hirsutum", "Malvaceae", "Kharif", "Warm and dry climate", 
                "Well-drained black soil", "Moderate water requirement", "150-180 days", "2-3 bales");
            
            Crop sugarcane = createCrop("Sugarcane", "A tall perennial grass grown for sugar production", 
                "Saccharum officinarum", "Poaceae", "Year-round", "Tropical climate", 
                "Deep, well-drained soil", "High water requirement", "12-18 months", "80-100 tons");
            
            cropRepository.saveAll(java.util.List.of(wheat, rice, maize, cotton, sugarcane));
            log.info("✅ Sample crops created successfully!");
            
        } catch (Exception e) {
            log.error("❌ Failed to create sample crops: {}", e.getMessage());
        }
    }
    
    private void initializeSampleDiseases() {
        if (diseaseRepository.count() > 0) {
            log.info("Sample diseases already exist, skipping creation");
            return;
        }
        
        try {
            // Get wheat crop for disease association
            Crop wheat = cropRepository.findByName("Wheat").orElse(null);
            if (wheat == null) {
                log.warn("Wheat crop not found, skipping disease creation");
                return;
            }
            
            // Create sample diseases
            Disease wheatRust = createDisease("Wheat Rust", "Puccinia triticina", 
                "Yellow to orange pustules on leaves, stems, and heads", 
                "Fungal infection spread by wind and rain", 
                "Use resistant varieties, proper spacing, crop rotation", 
                "Apply fungicides like Propiconazole or Tebuconazole", 
                "Apply nitrogen and potassium fertilizers", 
                "Spray with systemic fungicides", 
                "HIGH", "Flowering to grain filling", 
                "Most destructive disease of wheat worldwide", wheat);
            
            Disease wheatBlast = createDisease("Wheat Blast", "Magnaporthe oryzae", 
                "Bleached spikelets, dark lesions on leaves", 
                "Fungal disease favored by high humidity", 
                "Use resistant varieties, avoid late planting", 
                "Apply fungicides like Carbendazim or Propiconazole", 
                "Balanced NPK application", 
                "Preventive fungicide application", 
                "HIGH", "Flowering stage", 
                "Emerging threat to wheat production", wheat);
            
            diseaseRepository.saveAll(java.util.List.of(wheatRust, wheatBlast));
            log.info("✅ Sample diseases created successfully!");
            
        } catch (Exception e) {
            log.error("❌ Failed to create sample diseases: {}", e.getMessage());
        }
    }
    
    private Crop createCrop(String name, String description, String scientificName, String family, 
                           String growingSeason, String climateRequirements, String soilRequirements, 
                           String waterRequirements, String harvestingPeriod, String yieldPerHectare) {
        Crop crop = new Crop();
        crop.setName(name);
        crop.setDescription(description);
        crop.setScientificName(scientificName);
        crop.setFamily(family);
        crop.setGrowingSeason(growingSeason);
        crop.setClimateRequirements(climateRequirements);
        crop.setSoilRequirements(soilRequirements);
        crop.setWaterRequirements(waterRequirements);
        crop.setHarvestingPeriod(harvestingPeriod);
        crop.setYieldPerHectare(yieldPerHectare);
        crop.setIsActive(true);
        crop.setCreatedAt(LocalDateTime.now());
        crop.setUpdatedAt(LocalDateTime.now());
        return crop;
    }
    
    private Disease createDisease(String name, String scientificName, String symptoms, String causes, 
                                String prevention, String treatment, String fertilizerSuggestions, 
                                String pesticideSuggestions, String severityLevel, String affectedStage, 
                                String additionalNotes, Crop crop) {
        Disease disease = new Disease();
        disease.setName(name);
        disease.setScientificName(scientificName);
        disease.setSymptoms(symptoms);
        disease.setCauses(causes);
        disease.setPrevention(prevention);
        disease.setTreatment(treatment);
        disease.setFertilizerSuggestions(fertilizerSuggestions);
        disease.setPesticideSuggestions(pesticideSuggestions);
        disease.setSeverityLevel(severityLevel);
        disease.setAffectedStage(affectedStage);
        disease.setAdditionalNotes(additionalNotes);
        disease.setIsActive(true);
        disease.setCreatedAt(LocalDateTime.now());
        disease.setUpdatedAt(LocalDateTime.now());
        disease.setCrop(crop);
        return disease;
    }
    
    private void initializeSampleUsers() {
        if (userRepository.count() > 1) {
            log.info("Sample users already exist, skipping creation");
            return;
        }
        
        try {
            // Create sample farmers
            User farmer1 = createUser("John Farmer", "farmer1@example.com", "farmer123", 
                "+1234567891", User.UserRole.FARMER, "123 Farm Road", "California", "Fresno", "93701");
            
            User farmer2 = createUser("Jane Smith", "farmer2@example.com", "farmer123", 
                "+1234567892", User.UserRole.FARMER, "456 Agriculture Lane", "Texas", "Austin", "73301");
            
            // Create sample experts
            User expert1 = createUser("Dr. Agriculture Expert", "expert1@example.com", "expert123", 
                "+1234567893", User.UserRole.EXPERT, "789 Research Center", "Iowa", "Des Moines", "50301");
            
            User expert2 = createUser("Dr. Plant Pathologist", "expert2@example.com", "expert123", 
                "+1234567894", User.UserRole.EXPERT, "321 University Ave", "Florida", "Gainesville", "32601");
            
            userRepository.saveAll(java.util.List.of(farmer1, farmer2, expert1, expert2));
            log.info("✅ Sample users created successfully!");
            
        } catch (Exception e) {
            log.error("❌ Failed to create sample users: {}", e.getMessage());
        }
    }
    
    private void initializeSampleGovernmentSchemes() {
        if (governmentSchemeRepository.count() > 0) {
            log.info("Sample government schemes already exist, skipping creation");
            return;
        }
        
        try {
            User admin = userRepository.findByEmail("admin@system.com").orElse(null);
            if (admin == null) {
                log.warn("Admin user not found, skipping scheme creation");
                return;
            }
            
            GovernmentScheme scheme1 = createScheme("PM-KISAN", 
                "Direct income support to farmers with landholding up to 2 hectares",
                "Small and marginal farmers with landholding up to 2 hectares",
                "Rs. 6000 per year in three installments of Rs. 2000 each",
                "Online application through PM-KISAN portal or visit nearest CSC center",
                "https://pmkisan.gov.in", "1800-180-1551", admin);
            
            GovernmentScheme scheme2 = createScheme("Soil Health Card Scheme",
                "Soil testing and nutrient management for farmers",
                "All farmers across India",
                "Free soil testing, personalized recommendations, and nutrient management advice",
                "Apply at nearest soil testing laboratory or online through portal",
                "https://soilhealth.dac.gov.in", "011-2338-0000", admin);
            
            GovernmentScheme scheme3 = createScheme("Pradhan Mantri Fasal Bima Yojana",
                "Crop insurance scheme for farmers",
                "All farmers growing notified crops",
                "Premium subsidy up to 90%, quick claim settlement, and comprehensive coverage",
                "Online application through insurance company or visit bank",
                "https://pmfby.gov.in", "1800-180-1551", admin);
            
            governmentSchemeRepository.saveAll(java.util.List.of(scheme1, scheme2, scheme3));
            log.info("✅ Sample government schemes created successfully!");
            
        } catch (Exception e) {
            log.error("❌ Failed to create sample government schemes: {}", e.getMessage());
        }
    }
    
    private void initializeSampleDiscussionPosts() {
        if (discussionPostRepository.count() > 0) {
            log.info("Sample discussion posts already exist, skipping creation");
            return;
        }
        
        try {
            User farmer1 = userRepository.findByEmail("farmer1@example.com").orElse(null);
            User expert1 = userRepository.findByEmail("expert1@example.com").orElse(null);
            Crop wheat = cropRepository.findByName("Wheat").orElse(null);
            
            if (farmer1 == null || expert1 == null || wheat == null) {
                log.warn("Required users or crops not found, skipping post creation");
                return;
            }
            
            DiscussionPost post1 = createPost("Best practices for wheat cultivation", 
                "I've been growing wheat for 5 years and want to share some tips for better yield...",
                DiscussionPost.PostCategory.FARMING_TIPS, farmer1, wheat);
            
            DiscussionPost post2 = createPost("Common wheat diseases and their prevention",
                "As an expert, I want to help farmers identify and prevent common wheat diseases...",
                DiscussionPost.PostCategory.CROP_DISEASE, expert1, wheat);
            
            DiscussionPost post3 = createPost("Weather update for this week",
                "Heavy rainfall expected in the next 3 days. Farmers should take necessary precautions...",
                DiscussionPost.PostCategory.WEATHER, expert1, null);
            
            discussionPostRepository.saveAll(java.util.List.of(post1, post2, post3));
            log.info("✅ Sample discussion posts created successfully!");
            
        } catch (Exception e) {
            log.error("❌ Failed to create sample discussion posts: {}", e.getMessage());
        }
    }
    
    private void initializeSampleQueries() {
        if (queryRepository.count() > 0) {
            log.info("Sample queries already exist, skipping creation");
            return;
        }
        
        try {
            User farmer1 = userRepository.findByEmail("farmer1@example.com").orElse(null);
            User expert1 = userRepository.findByEmail("expert1@example.com").orElse(null);
            Crop wheat = cropRepository.findByName("Wheat").orElse(null);
            Disease wheatRust = diseaseRepository.findByName("Wheat Rust").orElse(null);
            
            if (farmer1 == null || expert1 == null || wheat == null) {
                log.warn("Required users or crops not found, skipping query creation");
                return;
            }
            
            Query query1 = createQuery("Yellow spots on wheat leaves", 
                "I noticed yellow spots appearing on my wheat crop leaves. What could be causing this?",
                Query.QueryStatus.PENDING, "HIGH", farmer1, null, wheat, wheatRust);
            
            Query query2 = createQuery("Best time to apply fertilizer", 
                "When is the best time to apply nitrogen fertilizer to wheat crop?",
                Query.QueryStatus.IN_PROGRESS, "MEDIUM", farmer1, expert1, wheat, null);
            
            queryRepository.saveAll(java.util.List.of(query1, query2));
            log.info("✅ Sample queries created successfully!");
            
        } catch (Exception e) {
            log.error("❌ Failed to create sample queries: {}", e.getMessage());
        }
    }
    
    private User createUser(String name, String email, String password, String mobileNumber, 
                           User.UserRole role, String address, String state, String district, String pincode) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setMobileNumber(mobileNumber);
        user.setRole(role);
        user.setIsActive(true);
        user.setIsApproved(role == User.UserRole.ADMIN || role == User.UserRole.EXPERT);
        user.setAddress(address);
        user.setState(state);
        user.setDistrict(district);
        user.setPincode(pincode);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }
    
    private GovernmentScheme createScheme(String name, String description, String eligibilityCriteria, 
                                        String benefits, String applicationProcess, String officialWebsite, 
                                        String contactInfo, User createdBy) {
        GovernmentScheme scheme = new GovernmentScheme();
        scheme.setName(name);
        scheme.setDescription(description);
        scheme.setEligibilityCriteria(eligibilityCriteria);
        scheme.setBenefits(benefits);
        scheme.setApplicationProcess(applicationProcess);
        scheme.setOfficialWebsite(officialWebsite);
        scheme.setContactInfo(contactInfo);
        scheme.setIsActive(true);
        scheme.setCreatedAt(LocalDateTime.now());
        scheme.setUpdatedAt(LocalDateTime.now());
        scheme.setCreatedBy(createdBy);
        return scheme;
    }
    
    private DiscussionPost createPost(String title, String content, DiscussionPost.PostCategory category, 
                                    User author, Crop crop) {
        DiscussionPost post = new DiscussionPost();
        post.setTitle(title);
        post.setContent(content);
        post.setCategory(category);
        post.setIsApproved(true);
        post.setIsPinned(false);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());
        post.setAuthor(author);
        post.setCrop(crop);
        return post;
    }
    
    private Query createQuery(String title, String description, Query.QueryStatus status, String priority, 
                            User farmer, User expert, Crop crop, Disease disease) {
        Query query = new Query();
        query.setTitle(title);
        query.setDescription(description);
        query.setStatus(status);
        query.setPriority(priority);
        query.setCreatedAt(LocalDateTime.now());
        query.setUpdatedAt(LocalDateTime.now());
        query.setFarmer(farmer);
        query.setExpert(expert);
        query.setCrop(crop);
        query.setDisease(disease);
        return query;
    }
}
