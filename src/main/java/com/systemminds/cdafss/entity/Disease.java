package com.systemminds.cdafss.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "diseases")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Disease {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Disease name is required")
    @Size(max = 100)
    @Column(name = "name", nullable = false)
    private String name;
    
    @Size(max = 100)
    @Column(name = "scientific_name")
    private String scientificName;
    
    @Size(max = 1000)
    @Column(name = "symptoms", columnDefinition = "TEXT")
    private String symptoms;
    
    @Size(max = 1000)
    @Column(name = "causes", columnDefinition = "TEXT")
    private String causes;
    
    @Size(max = 1000)
    @Column(name = "prevention", columnDefinition = "TEXT")
    private String prevention;
    
    @Size(max = 1000)
    @Column(name = "treatment", columnDefinition = "TEXT")
    private String treatment;
    
    @Size(max = 1000)
    @Column(name = "fertilizer_suggestions", columnDefinition = "TEXT")
    private String fertilizerSuggestions;
    
    @Size(max = 1000)
    @Column(name = "pesticide_suggestions", columnDefinition = "TEXT")
    private String pesticideSuggestions;
    
    @Size(max = 100)
    @Column(name = "severity_level")
    private String severityLevel;
    
    @Size(max = 100)
    @Column(name = "affected_stage")
    private String affectedStage;
    
    @Size(max = 1000)
    @Column(name = "additional_notes", columnDefinition = "TEXT")
    private String additionalNotes;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "diseases"})
    private Crop crop;
    
    @OneToMany(mappedBy = "disease", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "disease"})
    private List<Query> queries;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
