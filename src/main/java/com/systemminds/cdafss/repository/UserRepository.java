package com.systemminds.cdafss.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.systemminds.cdafss.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    List<User> findByRole(User.UserRole role);
    
    List<User> findByRoleAndIsApproved(User.UserRole role, Boolean isApproved);
    
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.isActive = true")
    List<User> findActiveUsersByRole(@Param("role") User.UserRole role);
    
    @Query("SELECT u FROM User u WHERE u.isApproved = false")
    List<User> findPendingApprovalUsers();
    
    @Query("SELECT u FROM User u WHERE u.state = :state AND u.role = 'FARMER'")
    List<User> findFarmersByState(@Param("state") String state);
    
    @Query("SELECT u FROM User u WHERE u.district = :district AND u.role = 'FARMER'")
    List<User> findFarmersByDistrict(@Param("district") String district);
    
    @Query("SELECT u FROM User u WHERE u.pincode = :pincode AND u.role = 'FARMER'")
    List<User> findFarmersByPincode(@Param("pincode") String pincode);
    
    @Query("SELECT u FROM User u WHERE u.role = 'EXPERT' AND u.specialization = :specialization")
    List<User> findExpertsBySpecialization(@Param("specialization") String specialization);
    
    @Query("SELECT u FROM User u WHERE u.role = 'EXPERT' AND u.isActive = true AND u.isApproved = true")
    List<User> findAvailableExperts();
    
    @Query("SELECT u FROM User u WHERE u.role = 'EXPERT' AND u.isActive = false")
    List<User> findBusyExperts();
    
    @Query("SELECT u FROM User u WHERE u.role = 'EXPERT' AND u.rating >= :minRating")
    List<User> findExpertsByMinRating(@Param("minRating") double minRating);
    
    Long countByRole(User.UserRole role);
    
    Long countByIsApprovedFalse();
    
    Long countByIsActiveTrue();
    
    Long countByCreatedAtAfter(LocalDateTime date);
    
    List<User> findByCreatedAtAfter(LocalDateTime date);
    
    @Query("SELECT u.state, COUNT(u) FROM User u WHERE u.role = 'FARMER' GROUP BY u.state ORDER BY COUNT(u) DESC")
    List<Object[]> findFarmerStateDistribution();
    
    List<User> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);
}
