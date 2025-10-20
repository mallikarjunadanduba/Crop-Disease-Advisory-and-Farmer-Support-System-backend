package com.systemminds.cdafss.service;

import com.systemminds.cdafss.dto.RegisterRequest;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements UserDetailsService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setMobileNumber(request.getMobileNumber());
        user.setRole(request.getRole());
        user.setAddress(request.getAddress());
        user.setState(request.getState());
        user.setDistrict(request.getDistrict());
        user.setPincode(request.getPincode());
        user.setIsActive(true);
        user.setIsApproved(request.getRole() == User.UserRole.FARMER); // Farmers are auto-approved
        
        return userRepository.save(user);
    }
    
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public List<User> getUsersByRole(User.UserRole role) {
        return userRepository.findByRole(role);
    }
    
    public List<User> getPendingApprovalUsers() {
        return userRepository.findPendingApprovalUsers();
    }
    
    public User approveUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsApproved(true);
        return userRepository.save(user);
    }
    
    public User updateUser(Long userId, User updatedUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setName(updatedUser.getName());
        user.setMobileNumber(updatedUser.getMobileNumber());
        user.setAddress(updatedUser.getAddress());
        user.setState(updatedUser.getState());
        user.setDistrict(updatedUser.getDistrict());
        user.setPincode(updatedUser.getPincode());
        
        // Update status fields if provided
        if (updatedUser.getIsActive() != null) {
            user.setIsActive(updatedUser.getIsActive());
        }
        if (updatedUser.getIsApproved() != null) {
            user.setIsApproved(updatedUser.getIsApproved());
        }
        
        return userRepository.save(user);
    }
    
    public void updateLastLogin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
    }
    
    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsActive(false);
        userRepository.save(user);
    }
    
    public List<User> getFarmersByState(String state) {
        return userRepository.findFarmersByState(state);
    }
    
    public List<User> getFarmersByDistrict(String district) {
        return userRepository.findFarmersByDistrict(district);
    }
    
    public List<User> getFarmersByPincode(String pincode) {
        return userRepository.findFarmersByPincode(pincode);
    }
    
    public List<User> getExpertsBySpecialization(String specialization) {
        return userRepository.findExpertsBySpecialization(specialization);
    }
    
    public List<User> getAvailableExperts() {
        return userRepository.findAvailableExperts();
    }
    
    public List<User> getBusyExperts() {
        return userRepository.findBusyExperts();
    }
    
    public List<User> getExpertsByMinRating(double minRating) {
        return userRepository.findExpertsByMinRating(minRating);
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
    }
}
