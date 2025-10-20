package com.systemminds.cdafss.dto;

import com.systemminds.cdafss.entity.User;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    
    @NotBlank(message = "Name is required")
    @Size(max = 100)
    private String name;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    
    @NotBlank(message = "Mobile number is required")
    @Size(max = 15)
    private String mobileNumber;
    
    private User.UserRole role = User.UserRole.FARMER;
    
    private String address;
    
    private String state;
    
    private String district;
    
    private String pincode;
}
