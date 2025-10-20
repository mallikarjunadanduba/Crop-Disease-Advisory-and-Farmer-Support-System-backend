package com.systemminds.cdafss.service;

import com.systemminds.cdafss.dto.AuthResponse;
import com.systemminds.cdafss.dto.LoginRequest;
import com.systemminds.cdafss.dto.RegisterRequest;
import com.systemminds.cdafss.entity.User;
import com.systemminds.cdafss.util.JwtUtil;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        
        User user = (User) authentication.getPrincipal();
        String token = jwtUtil.generateToken(user.getEmail());
        
        userService.updateLastLogin(user.getId());
        
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), 
                user.getRole(), user.getIsApproved());
    }
    
    public AuthResponse register(RegisterRequest request) {
        User user = userService.registerUser(request);
        String token = jwtUtil.generateToken(user.getEmail());
        
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), 
                user.getRole(), user.getIsApproved());
    }
    
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            return (User) authentication.getPrincipal();
        }
        throw new RuntimeException("User not authenticated");
    }
}
