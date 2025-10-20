package com.systemminds.cdafss.util;

import com.systemminds.cdafss.exception.ValidationException;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class ValidationUtil {
    
    private static final String EMAIL_PATTERN = 
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    
    private static final String MOBILE_PATTERN = "^[+]?[0-9]{10,15}$";
    
    private static final String PINCODE_PATTERN = "^[0-9]{6}$";
    
    private static final Pattern emailPattern = Pattern.compile(EMAIL_PATTERN);
    private static final Pattern mobilePattern = Pattern.compile(MOBILE_PATTERN);
    private static final Pattern pincodePattern = Pattern.compile(PINCODE_PATTERN);
    
    public static void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email is required");
        }
        
        if (!emailPattern.matcher(email).matches()) {
            throw new ValidationException("Invalid email format");
        }
    }
    
    public static void validateMobileNumber(String mobileNumber) {
        if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
            throw new ValidationException("Mobile number is required");
        }
        
        if (!mobilePattern.matcher(mobileNumber).matches()) {
            throw new ValidationException("Invalid mobile number format");
        }
    }
    
    public static void validatePincode(String pincode) {
        if (pincode != null && !pincode.trim().isEmpty()) {
            if (!pincodePattern.matcher(pincode).matches()) {
                throw new ValidationException("Invalid pincode format");
            }
        }
    }
    
    public static void validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Password is required");
        }
        
        if (password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long");
        }
        
        if (password.length() > 100) {
            throw new ValidationException("Password must not exceed 100 characters");
        }
    }
    
    public static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Name is required");
        }
        
        if (name.trim().length() < 2) {
            throw new ValidationException("Name must be at least 2 characters long");
        }
        
        if (name.length() > 100) {
            throw new ValidationException("Name must not exceed 100 characters");
        }
    }
    
    public static void validateFileSize(long fileSize, long maxSize) {
        if (fileSize > maxSize) {
            throw new ValidationException("File size exceeds maximum allowed limit of " + (maxSize / 1024 / 1024) + "MB");
        }
    }
    
    public static void validateFileExtension(String filename, String[] allowedExtensions) {
        if (filename == null || filename.trim().isEmpty()) {
            throw new ValidationException("Filename is required");
        }
        
        String extension = getFileExtension(filename).toLowerCase();
        boolean isAllowed = false;
        
        for (String allowedExt : allowedExtensions) {
            if (extension.equals(allowedExt.toLowerCase())) {
                isAllowed = true;
                break;
            }
        }
        
        if (!isAllowed) {
            throw new ValidationException("File type not allowed. Allowed types: " + String.join(", ", allowedExtensions));
        }
    }
    
    public static void validateRequired(Object value, String fieldName) {
        if (value == null || (value instanceof String && ((String) value).trim().isEmpty())) {
            throw new ValidationException(fieldName + " is required");
        }
    }
    
    public static void validateStringLength(String value, String fieldName, int minLength, int maxLength) {
        if (value == null) {
            throw new ValidationException(fieldName + " is required");
        }
        
        if (value.length() < minLength) {
            throw new ValidationException(fieldName + " must be at least " + minLength + " characters long");
        }
        
        if (value.length() > maxLength) {
            throw new ValidationException(fieldName + " must not exceed " + maxLength + " characters");
        }
    }
    
    public static void validatePositiveNumber(Number value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " is required");
        }
        
        if (value.doubleValue() <= 0) {
            throw new ValidationException(fieldName + " must be a positive number");
        }
    }
    
    public static void validateNonNegativeNumber(Number value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " is required");
        }
        
        if (value.doubleValue() < 0) {
            throw new ValidationException(fieldName + " must be a non-negative number");
        }
    }
    
    public static Map<String, String> validateUserRegistration(String name, String email, String password, 
                                                              String mobileNumber, String role) {
        Map<String, String> errors = new HashMap<>();
        
        try {
            validateName(name);
        } catch (ValidationException e) {
            errors.put("name", e.getMessage());
        }
        
        try {
            validateEmail(email);
        } catch (ValidationException e) {
            errors.put("email", e.getMessage());
        }
        
        try {
            validatePassword(password);
        } catch (ValidationException e) {
            errors.put("password", e.getMessage());
        }
        
        try {
            validateMobileNumber(mobileNumber);
        } catch (ValidationException e) {
            errors.put("mobileNumber", e.getMessage());
        }
        
        if (role == null || role.trim().isEmpty()) {
            errors.put("role", "Role is required");
        } else if (!isValidRole(role)) {
            errors.put("role", "Invalid role. Must be FARMER, EXPERT, or ADMIN");
        }
        
        return errors;
    }
    
    private static String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
    
    private static boolean isValidRole(String role) {
        return "FARMER".equals(role) || "EXPERT".equals(role) || "ADMIN".equals(role);
    }
}
