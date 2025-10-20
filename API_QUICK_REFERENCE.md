# API Quick Reference Card

## Base URL
```
http://localhost:8080/api
```

## Authentication
```javascript
// Login
POST /auth/login
{
  "email": "user@example.com",
  "password": "password123"
}

// Register
POST /auth/register
{
  "name": "John Farmer",
  "email": "john@example.com",
  "password": "password123",
  "mobileNumber": "+1234567890",
  "role": "FARMER",
  "address": "123 Farm Road",
  "state": "California",
  "district": "Fresno",
  "pincode": "93701"
}

// Get Profile
GET /auth/profile
Authorization: Bearer <token>
```

## Farmer Endpoints

### Browse Content
```javascript
// Get all crops
GET /crops

// Get all diseases
GET /diseases

// Search diseases
GET /diseases/search?keyword=rust&cropId=1

// Get government schemes
GET /government-schemes
```

### Submit Queries
```javascript
// Create query
POST /queries
{
  "title": "Yellow spots on wheat leaves",
  "description": "I noticed yellow spots appearing on my wheat crop leaves",
  "cropId": 1,
  "diseaseId": 1,
  "priority": "HIGH"
}

// Create query with image
POST /queries/with-image
Content-Type: multipart/form-data
title: Yellow spots on wheat leaves
description: I noticed yellow spots appearing on my wheat crop leaves
cropId: 1
diseaseId: 1
priority: HIGH
image: [file]

// Get my queries
GET /queries/my-queries
```

### Discussion Forum
```javascript
// Get all posts
GET /discussion/posts

// Create post
POST /discussion/posts
{
  "title": "Best practices for wheat cultivation",
  "content": "I want to share some tips for better wheat yield...",
  "category": "FARMING_TIPS",
  "cropId": 1
}

// Search posts
GET /discussion/posts/search?keyword=wheat

// Like post
POST /discussion/posts/{id}/like
```

### Notifications
```javascript
// Get notifications
GET /notifications

// Mark as read
PUT /notifications/{id}/read

// Mark all as read
PUT /notifications/mark-all-read
```

## Expert Endpoints

### Answer Queries
```javascript
// Get pending queries
GET /queries/pending

// Respond to query
POST /queries/{id}/respond
{
  "response": "This appears to be wheat rust. Apply fungicide immediately.",
  "isSolution": true
}

// Mark as resolved
PUT /queries/{id}/resolve
```

### Moderate Forum
```javascript
// Get all posts for moderation
GET /discussion/posts/admin/all

// Approve post
POST /discussion/posts/{id}/approve

// Reject post
POST /discussion/posts/{id}/reject?reason=Inappropriate content

// Bulk approve
POST /discussion/posts/admin/bulk-approve
{
  "ids": [1, 2, 3]
}
```

### Manage Content
```javascript
// Add new crop
POST /crops
{
  "name": "Wheat",
  "description": "Wheat is a cereal grain",
  "season": "Rabi",
  "plantingTime": "October-November",
  "harvestTime": "March-April",
  "waterRequirements": "Moderate",
  "soilType": "Well-drained loamy soil"
}

// Add new disease
POST /diseases
{
  "name": "Wheat Rust",
  "description": "Fungal disease affecting wheat",
  "symptoms": "Orange pustules on leaves",
  "causes": "Puccinia triticina fungus",
  "prevention": "Use resistant varieties",
  "treatment": "Fungicide application",
  "severityLevel": "HIGH",
  "affectedStage": "Flowering",
  "cropId": 1
}
```

## Admin Endpoints

### User Management
```javascript
// Get all users
GET /admin/users

// Approve user
PUT /admin/users/{id}/approve

// Deactivate user
PUT /admin/users/{id}/deactivate
```

### Analytics
```javascript
// Dashboard stats
GET /admin/dashboard/stats

// Query analytics
GET /admin/analytics/queries

// User analytics
GET /admin/analytics/users

// Content analytics
GET /admin/analytics/content
```

### Notifications
```javascript
// Create notification
POST /notifications/admin/create
{
  "title": "System Maintenance",
  "content": "System will be down for maintenance",
  "type": "SYSTEM_UPDATE",
  "priority": "HIGH",
  "userId": 1
}

// Send bulk notifications
POST /notifications/admin/bulk-send
{
  "title": "Important Update",
  "content": "New features available",
  "type": "SYSTEM_UPDATE",
  "priority": "MEDIUM",
  "role": "FARMER"
}
```

## File Upload
```javascript
// Upload single file
POST /files/upload
Content-Type: multipart/form-data
file: [file]
subdirectory: queries

// Upload multiple files
POST /files/upload-multiple
Content-Type: multipart/form-data
files: [file1, file2, file3]
subdirectory: posts

// View file
GET /files/{subdirectory}/{filename}
```

## Search
```javascript
// Global search
GET /search?keyword=wheat&searchCrops=true&searchDiseases=true&searchQueries=true&searchSchemes=true&searchPosts=true
```

## Common Headers
```javascript
const headers = {
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${token}`
};
```

## Response Format
```javascript
// Success Response
{
  "success": true,
  "message": "Operation successful",
  "data": { /* response data */ },
  "timestamp": "2023-10-26T10:00:00Z"
}

// Error Response
{
  "success": false,
  "message": "Error message",
  "data": null,
  "timestamp": "2023-10-26T10:00:00Z"
}
```

## Status Codes
- **200**: Success
- **201**: Created
- **400**: Bad Request
- **401**: Unauthorized
- **403**: Forbidden
- **404**: Not Found
- **500**: Internal Server Error
