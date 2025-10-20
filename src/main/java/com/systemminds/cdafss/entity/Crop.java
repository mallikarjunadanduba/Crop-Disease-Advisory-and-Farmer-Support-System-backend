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
@Table(name = "crops")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Crop {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Crop name is required")
    @Size(max = 100)
    @Column(name = "name", unique = true, nullable = false)
    private String name;
    
    @Size(max = 500)
    @Column(name = "description")
    private String description;
    
    @Size(max = 100)
    @Column(name = "scientific_name")
    private String scientificName;
    
    @Size(max = 100)
    @Column(name = "family")
    private String family;
    
    @Column(name = "growing_season")
    private String growingSeason;
    
    @Column(name = "climate_requirements")
    private String climateRequirements;
    
    @Column(name = "soil_requirements")
    private String soilRequirements;
    
    @Column(name = "water_requirements")
    private String waterRequirements;
    
    @Column(name = "harvesting_period")
    private String harvestingPeriod;
    
    @Column(name = "yield_per_hectare")
    private String yieldPerHectare;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "crop", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "crop", "queries"})
    private List<Disease> diseases;
    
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
