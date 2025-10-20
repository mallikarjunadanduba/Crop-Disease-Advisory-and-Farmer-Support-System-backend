package com.systemminds.cdafss.dto;

import com.systemminds.cdafss.entity.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    
    private String token;
    
    private String type = "Bearer";
    
    private Long id;
    
    private String name;
    
    private String email;
    
    private User.UserRole role;
    
    private Boolean isApproved;
    
    public AuthResponse(String token, Long id, String name, String email, User.UserRole role, Boolean isApproved) {
        this.token = token;
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.isApproved = isApproved;
    }
}
