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
@Table(name = "queries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Query {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Query title is required")
    @Size(max = 200)
    @Column(name = "title", nullable = false)
    private String title;
    
    @NotBlank(message = "Query description is required")
    @Size(max = 2000)
    @Column(name = "description", columnDefinition = "TEXT", nullable = false)
    private String description;
    
    @Size(max = 500)
    @Column(name = "image_url")
    private String imageUrl;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private QueryStatus status = QueryStatus.PENDING;
    
    @Column(name = "priority")
    private String priority = "MEDIUM";
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User farmer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expert_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User expert;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "diseases"})
    private Crop crop;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "queries"})
    private Disease disease;
    
    @OneToMany(mappedBy = "query", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "query"})
    private List<QueryResponse> responses;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum QueryStatus {
        PENDING, IN_PROGRESS, RESOLVED, CLOSED
    }
}
