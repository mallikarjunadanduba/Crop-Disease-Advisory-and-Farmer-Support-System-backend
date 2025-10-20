# 🌾 Crop Disease Advisory and Farmer Support System - Complete Project Documentation

## 📋 Table of Contents
1. [Project Overview](#project-overview)
2. [System Architecture](#system-architecture)
3. [Database Schema](#database-schema)
4. [API Endpoints Documentation](#api-endpoints-documentation)
5. [Authentication & Authorization](#authentication--authorization)
6. [Request/Response Examples](#requestresponse-examples)
7. [Project Workflow](#project-workflow)
8. [Frontend Integration Guide](#frontend-integration-guide)
9. [Deployment Guide](#deployment-guide)

---

## 🎯 Project Overview

The **Crop Disease Advisory and Farmer Support System** is a comprehensive Spring Boot application designed to provide farmers with expert advice on crop diseases, government schemes, and community support. The system facilitates communication between farmers, agricultural experts, and administrators through a robust REST API.

### Key Features
- **User Management**: Multi-role system (Farmers, Experts, Admins)
- **Crop Information**: Comprehensive crop database with growing requirements
- **Disease Advisory**: Disease identification, symptoms, and treatment recommendations
- **Query System**: Farmers can ask questions and get expert responses
- **Discussion Forum**: Community-driven discussions and knowledge sharing
- **Government Schemes**: Information about agricultural schemes and subsidies
- **Notification System**: Real-time alerts and updates
- **JWT Authentication**: Secure token-based authentication

---

## 🏗️ System Architecture

### Technology Stack
- **Backend**: Spring Boot 3.5.6, Java 17
- **Database**: PostgreSQL
- **Security**: Spring Security with JWT
- **Documentation**: Swagger/OpenAPI 3
- **Build Tool**: Maven
- **Validation**: Jakarta Validation

### Project Structure
```
src/main/java/com/systemminds/Crop/Disease/Advisory/and/Farmer/Support/System/
├── entity/              # JPA entities (User, Crop, Disease, etc.)
├── repository/          # Data access layer
├── service/            # Business logic layer
├── controller/         # REST API controllers
├── dto/               # Data transfer objects
├── security/          # Security configuration
├── config/            # Configuration classes
└── util/              # Utility classes
```

---

## 🗄️ Database Schema

### Core Entities

#### 1. User Entity
```java
@Entity
@Table(name = "users")
public class User implements UserDetails {
    private Long id;
    private String name;
    private String email;
    private String password;
    private String mobileNumber;
    private UserRole role; // FARMER, EXPERT, ADMIN
    private Boolean isActive;
    private Boolean isApproved;
    private String address;
    private String state;
    private String district;
    private String pincode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLogin;
}
```

#### 2. Crop Entity
```java
@Entity
@Table(name = "crops")
public class Crop {
    private Long id;
    private String name;
    private String description;
    private String scientificName;
    private String family;
    private String growingSeason;
    private String climateRequirements;
    private String soilRequirements;
    private String waterRequirements;
    private String harvestingPeriod;
    private String yieldPerHectare;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Disease> diseases;
}
```

#### 3. Disease Entity
```java
@Entity
@Table(name = "diseases")
public class Disease {
    private Long id;
    private String name;
    private String scientificName;
    private String symptoms;
    private String causes;
    private String prevention;
    private String treatment;
    private String fertilizerSuggestions;
    private String pesticideSuggestions;
    private String severityLevel;
    private String affectedStage;
    private String additionalNotes;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Crop crop;
    private List<Query> queries;
}
```

#### 4. Query Entity
```java
@Entity
@Table(name = "queries")
public class Query {
    private Long id;
    private String title;
    private String description;
    private String imageUrl;
    private QueryStatus status; // PENDING, IN_PROGRESS, RESOLVED, CLOSED
    private String priority;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private User farmer;
    private User expert;
    private Crop crop;
    private Disease disease;
    private List<QueryResponse> responses;
}
```

#### 5. GovernmentScheme Entity
```java
@Entity
@Table(name = "government_schemes")
public class GovernmentScheme {
    private Long id;
    private String name;
    private String description;
    private String eligibilityCriteria;
    private String benefits;
    private String applicationProcess;
    private String officialWebsite;
    private String contactInfo;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private User createdBy;
}
```

#### 6. DiscussionPost Entity
```java
@Entity
@Table(name = "discussion_posts")
public class DiscussionPost {
    private Long id;
    private String title;
    private String content;
    private String imageUrl;
    private PostCategory category; // GENERAL, CROP_DISEASE, FARMING_TIPS, etc.
    private Boolean isApproved;
    private Boolean isPinned;
    private Integer viewCount;
    private Integer likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private User author;
    private Crop crop;
    private List<DiscussionComment> comments;
}
```

#### 7. DiscussionComment Entity
```java
@Entity
@Table(name = "discussion_comments")
public class DiscussionComment {
    private Long id;
    private String content;
    private Boolean isApproved;
    private Integer likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private DiscussionPost post;
    private User author;
    private DiscussionComment parentComment; // For nested replies
}
```

#### 8. QueryResponse Entity
```java
@Entity
@Table(name = "query_responses")
public class QueryResponse {
    private Long id;
    private String content;
    private String imageUrl;
    private Boolean isSolution;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Query query;
    private User expert;
}
```

#### 9. Notification Entity
```java
@Entity
@Table(name = "notifications")
public class Notification {
    private Long id;
    private String title;
    private String content;
    private NotificationType type; // DISEASE_ALERT, WEATHER_ALERT, etc.
    private NotificationPriority priority; // LOW, MEDIUM, HIGH, URGENT
    private Boolean isRead;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
    private User user;
}
```

---

## 🔌 API Endpoints Documentation

### Base URL
```
http://localhost:8080/api
```

### Authentication Endpoints

#### 1. User Login
- **URL**: `POST /api/auth/login`
- **Description**: Authenticate user with email and password
- **Request Body**:
```json
{
  "email": "farmer@example.com",
  "password": "password123"
}
```
- **Response**:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "id": 1,
    "name": "John Doe",
    "email": "farmer@example.com",
    "role": "FARMER",
    "isApproved": true
  },
  "statusCode": 200
}
```

#### 2. User Registration
- **URL**: `POST /api/auth/register`
- **Description**: Register a new user account
- **Request Body**:
```json
{
  "name": "Jane Smith",
  "email": "jane@example.com",
  "password": "password123",
  "mobileNumber": "+1234567890",
  "role": "FARMER",
  "address": "123 Main Street",
  "state": "California",
  "district": "Los Angeles",
  "pincode": "90210"
}
```

#### 3. Get Current User
- **URL**: `GET /api/auth/me`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get current authenticated user information

### Crop Management Endpoints

#### 1. Get All Crops
- **URL**: `GET /api/crops`
- **Description**: Retrieve all available crops
- **Response**:
```json
{
  "success": true,
  "message": "Crops retrieved successfully",
  "data": [
    {
      "id": 1,
      "name": "Wheat",
      "description": "A cereal grain crop",
      "scientificName": "Triticum aestivum",
      "family": "Poaceae",
      "growingSeason": "Rabi",
      "climateRequirements": "Cool and dry climate",
      "soilRequirements": "Well-drained loamy soil",
      "waterRequirements": "Moderate water requirement",
      "harvestingPeriod": "120-150 days",
      "yieldPerHectare": "3-4 tons",
      "isActive": true,
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    }
  ],
  "statusCode": 200
}
```

#### 2. Get Crop by ID
- **URL**: `GET /api/crops/{id}`
- **Description**: Retrieve specific crop by ID

#### 3. Search Crops
- **URL**: `GET /api/crops/search?name=wheat`
- **Description**: Search crops by name

#### 4. Get Crops by Season
- **URL**: `GET /api/crops/season/{season}`
- **Description**: Get crops by growing season

#### 5. Get Crops by Family
- **URL**: `GET /api/crops/family/{family}`
- **Description**: Get crops by botanical family

#### 6. Create Crop (Admin/Expert)
- **URL**: `POST /api/crops`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Create new crop entry

#### 7. Update Crop (Admin/Expert)
- **URL**: `PUT /api/crops/{id}`
- **Headers**: `Authorization: Bearer <token>`

#### 8. Delete Crop (Admin/Expert)
- **URL**: `DELETE /api/crops/{id}`
- **Headers**: `Authorization: Bearer <token>`

### Disease Management Endpoints

#### 1. Get All Diseases
- **URL**: `GET /api/diseases`
- **Description**: Retrieve all diseases

#### 2. Get Disease by ID
- **URL**: `GET /api/diseases/{id}`
- **Description**: Get specific disease by ID

#### 3. Get Diseases by Crop
- **URL**: `GET /api/diseases/crop/{cropId}`
- **Description**: Get diseases affecting specific crop

#### 4. Search Diseases by Name
- **URL**: `GET /api/diseases/search?name=rust`
- **Description**: Search diseases by name

#### 5. Search Diseases by Symptoms
- **URL**: `GET /api/diseases/symptoms?symptoms=yellow spots`
- **Description**: Search diseases by symptoms

#### 6. Get Diseases by Severity
- **URL**: `GET /api/diseases/severity/{severity}`
- **Description**: Get diseases by severity level

#### 7. Get Diseases by Affected Stage
- **URL**: `GET /api/diseases/stage/{stage}`
- **Description**: Get diseases by affected growth stage

#### 8. Create Disease (Admin/Expert)
- **URL**: `POST /api/diseases`
- **Headers**: `Authorization: Bearer <token>`

#### 9. Update Disease (Admin/Expert)
- **URL**: `PUT /api/diseases/{id}`
- **Headers**: `Authorization: Bearer <token>`

#### 10. Delete Disease (Admin/Expert)
- **URL**: `DELETE /api/diseases/{id}`
- **Headers**: `Authorization: Bearer <token>`

### Query Management Endpoints

#### 1. Get All Queries
- **URL**: `GET /api/queries`
- **Description**: Get all queries (with pagination)

#### 2. Get Query by ID
- **URL**: `GET /api/queries/{id}`
- **Description**: Get specific query by ID

#### 3. Get Farmer Queries
- **URL**: `GET /api/queries/farmer`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get queries by current farmer

#### 4. Get Expert Queries
- **URL**: `GET /api/queries/expert`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get queries assigned to current expert

#### 5. Get Queries by Status
- **URL**: `GET /api/queries/status/{status}`
- **Description**: Get queries by status (PENDING, IN_PROGRESS, RESOLVED, CLOSED)

#### 6. Get Pending Queries
- **URL**: `GET /api/queries/pending`
- **Description**: Get all pending queries

#### 7. Search Queries
- **URL**: `GET /api/queries/search?keyword=disease`
- **Description**: Search queries by keyword

#### 8. Get Queries by Crop
- **URL**: `GET /api/queries/crop/{cropId}`
- **Description**: Get queries related to specific crop

#### 9. Get Queries by Disease
- **URL**: `GET /api/queries/disease/{diseaseId}`
- **Description**: Get queries related to specific disease

#### 10. Create Query
- **URL**: `POST /api/queries`
- **Headers**: `Authorization: Bearer <token>`
- **Request Body**:
```json
{
  "title": "Yellow spots on wheat leaves",
  "description": "I noticed yellow spots appearing on my wheat crop leaves. What could be causing this?",
  "imageUrl": "https://example.com/image.jpg",
  "priority": "HIGH",
  "cropId": 1,
  "diseaseId": 2
}
```

#### 11. Assign Query to Expert
- **URL**: `POST /api/queries/{queryId}/assign`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Assign query to current expert

#### 12. Add Response to Query
- **URL**: `POST /api/queries/{queryId}/responses`
- **Headers**: `Authorization: Bearer <token>`
- **Request Body**:
```json
{
  "content": "This appears to be wheat rust. Here's how to treat it...",
  "imageUrl": "https://example.com/treatment.jpg",
  "isSolution": true
}
```

#### 13. Get Query Responses
- **URL**: `GET /api/queries/{queryId}/responses`
- **Description**: Get all responses for a query

#### 14. Close Query
- **URL**: `POST /api/queries/{queryId}/close`
- **Headers**: `Authorization: Bearer <token>`

### Government Scheme Endpoints

#### 1. Get All Schemes
- **URL**: `GET /api/schemes`
- **Description**: Get all government schemes

#### 2. Get Active Schemes
- **URL**: `GET /api/schemes/active`
- **Description**: Get currently active schemes

#### 3. Get Currently Active Schemes
- **URL**: `GET /api/schemes/currently-active`
- **Description**: Get schemes active today

#### 4. Get Expired Schemes
- **URL**: `GET /api/schemes/expired`
- **Description**: Get expired schemes

#### 5. Get Scheme by ID
- **URL**: `GET /api/schemes/{id}`
- **Description**: Get specific scheme by ID

#### 6. Search Schemes by Name
- **URL**: `GET /api/schemes/search?name=subsidy`
- **Description**: Search schemes by name

#### 7. Search Schemes by Description
- **URL**: `GET /api/schemes/search/description?keyword=fertilizer`
- **Description**: Search schemes by description

#### 8. Search Schemes by Eligibility
- **URL**: `GET /api/schemes/search/eligibility?criteria=small farmer`
- **Description**: Search schemes by eligibility criteria

#### 9. Get My Schemes
- **URL**: `GET /api/schemes/my-schemes`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get schemes created by current user

#### 10. Create Scheme (Admin/Expert)
- **URL**: `POST /api/schemes`
- **Headers**: `Authorization: Bearer <token>`
- **Request Body**:
```json
{
  "name": "PM Kisan Samman Nidhi",
  "description": "Direct income support scheme for farmers",
  "eligibilityCriteria": "Small and marginal farmers",
  "benefits": "Rs. 6000 per year in three installments",
  "applicationProcess": "Apply through PM Kisan portal",
  "officialWebsite": "https://pmkisan.gov.in",
  "contactInfo": "1800-180-1551",
  "startDate": "2019-02-01",
  "endDate": "2025-03-31"
}
```

#### 11. Update Scheme (Admin/Expert)
- **URL**: `PUT /api/schemes/{id}`
- **Headers**: `Authorization: Bearer <token>`

#### 12. Delete Scheme (Admin/Expert)
- **URL**: `DELETE /api/schemes/{id}`
- **Headers**: `Authorization: Bearer <token>`

#### 13. Activate Scheme (Admin/Expert)
- **URL**: `POST /api/schemes/{id}/activate`
- **Headers**: `Authorization: Bearer <token>`

### Discussion Forum Endpoints

#### 1. Get All Posts
- **URL**: `GET /api/discussion/posts`
- **Description**: Get all approved discussion posts

#### 2. Get Pinned Posts
- **URL**: `GET /api/discussion/posts/pinned`
- **Description**: Get pinned discussion posts

#### 3. Get Post by ID
- **URL**: `GET /api/discussion/posts/{id}`
- **Description**: Get specific post by ID (increments view count)

#### 4. Get Posts by Category
- **URL**: `GET /api/discussion/posts/category/{category}`
- **Description**: Get posts by category (GENERAL, CROP_DISEASE, FARMING_TIPS, etc.)

#### 5. Get Posts by Crop
- **URL**: `GET /api/discussion/posts/crop/{cropId}`
- **Description**: Get posts related to specific crop

#### 6. Search Posts
- **URL**: `GET /api/discussion/posts/search?keyword=organic farming`
- **Description**: Search posts by keyword

#### 7. Get Popular Posts
- **URL**: `GET /api/discussion/posts/popular`
- **Description**: Get posts ordered by likes

#### 8. Get Trending Posts
- **URL**: `GET /api/discussion/posts/trending`
- **Description**: Get posts ordered by views

#### 9. Get My Posts
- **URL**: `GET /api/discussion/posts/my-posts`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get posts by current user

#### 10. Get Pending Posts
- **URL**: `GET /api/discussion/posts/pending`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get posts pending approval

#### 11. Create Post
- **URL**: `POST /api/discussion/posts`
- **Headers**: `Authorization: Bearer <token>`
- **Request Body**:
```json
{
  "title": "Best practices for organic farming",
  "content": "Share your experiences with organic farming techniques...",
  "imageUrl": "https://example.com/organic-farming.jpg",
  "category": "FARMING_TIPS",
  "cropId": 1
}
```

#### 12. Update Post
- **URL**: `PUT /api/discussion/posts/{id}`
- **Headers**: `Authorization: Bearer <token>`

#### 13. Approve Post (Admin/Expert)
- **URL**: `POST /api/discussion/posts/{id}/approve`
- **Headers**: `Authorization: Bearer <token>`

#### 14. Pin Post (Admin/Expert)
- **URL**: `POST /api/discussion/posts/{id}/pin`
- **Headers**: `Authorization: Bearer <token>`

#### 15. Unpin Post (Admin/Expert)
- **URL**: `POST /api/discussion/posts/{id}/unpin`
- **Headers**: `Authorization: Bearer <token>`

#### 16. Like Post
- **URL**: `POST /api/discussion/posts/{id}/like`
- **Headers**: `Authorization: Bearer <token>`

#### 17. Delete Post
- **URL**: `DELETE /api/discussion/posts/{id}`
- **Headers**: `Authorization: Bearer <token>`

### Discussion Comments Endpoints

#### 1. Get Comments by Post
- **URL**: `GET /api/discussion/comments/post/{postId}`
- **Description**: Get all comments for a specific post

#### 2. Get Top-Level Comments
- **URL**: `GET /api/discussion/comments/post/{postId}/top-level`
- **Description**: Get only top-level comments (not replies)

#### 3. Get Replies
- **URL**: `GET /api/discussion/comments/parent/{parentCommentId}`
- **Description**: Get replies to a specific comment

#### 4. Get Comment by ID
- **URL**: `GET /api/discussion/comments/{id}`
- **Description**: Get specific comment by ID

#### 5. Get My Comments
- **URL**: `GET /api/discussion/comments/my-comments`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get comments by current user

#### 6. Get Pending Comments
- **URL**: `GET /api/discussion/comments/pending`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get comments pending approval

#### 7. Create Comment
- **URL**: `POST /api/discussion/comments`
- **Headers**: `Authorization: Bearer <token>`
- **Request Body**:
```json
{
  "content": "Great post! I've tried this method and it works well.",
  "postId": 1,
  "parentCommentId": null
}
```

#### 8. Update Comment
- **URL**: `PUT /api/discussion/comments/{id}`
- **Headers**: `Authorization: Bearer <token>`

#### 9. Approve Comment (Admin/Expert)
- **URL**: `POST /api/discussion/comments/{id}/approve`
- **Headers**: `Authorization: Bearer <token>`

#### 10. Like Comment
- **URL**: `POST /api/discussion/comments/{id}/like`
- **Headers**: `Authorization: Bearer <token>`

#### 11. Delete Comment
- **URL**: `DELETE /api/discussion/comments/{id}`
- **Headers**: `Authorization: Bearer <token>`

### Notification Endpoints

#### 1. Get My Notifications
- **URL**: `GET /api/notifications`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get all notifications for current user

#### 2. Get Unread Notifications
- **URL**: `GET /api/notifications/unread`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get unread notifications

#### 3. Get Unread Count
- **URL**: `GET /api/notifications/unread-count`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get count of unread notifications

#### 4. Mark as Read
- **URL**: `POST /api/notifications/{id}/read`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Mark specific notification as read

#### 5. Mark All as Read
- **URL**: `POST /api/notifications/mark-all-read`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Mark all notifications as read

### Admin Endpoints

#### 1. Get All Users
- **URL**: `GET /api/admin/users`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get all users (Admin only)

#### 2. Get Users by Role
- **URL**: `GET /api/admin/users/role/{role}`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get users by role (FARMER, EXPERT, ADMIN)

#### 3. Get Pending Approval Users
- **URL**: `GET /api/admin/users/pending-approval`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get users pending approval

#### 4. Get Farmers by State
- **URL**: `GET /api/admin/users/farmers/state/{state}`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get farmers by state

#### 5. Get Farmers by District
- **URL**: `GET /api/admin/users/farmers/district/{district}`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Get farmers by district

#### 6. Approve User
- **URL**: `POST /api/admin/users/{userId}/approve`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Approve user account

#### 7. Update User
- **URL**: `PUT /api/admin/users/{userId}`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Update user information

#### 8. Deactivate User
- **URL**: `POST /api/admin/users/{userId}/deactivate`
- **Headers**: `Authorization: Bearer <token>`
- **Description**: Deactivate user account

---

## 🔐 Authentication & Authorization

### JWT Token Structure
The system uses JWT tokens for authentication. Include the token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

### Role-Based Access Control

#### Farmer Role
- Can create queries
- Can view crops and diseases
- Can participate in discussions
- Can view government schemes
- Can view their own queries and responses

#### Expert Role
- All Farmer permissions
- Can respond to queries
- Can create/update crops and diseases
- Can create government schemes
- Can approve discussion posts and comments
- Can manage their assigned queries

#### Admin Role
- All Expert permissions
- Can manage all users
- Can approve/reject user registrations
- Can manage all content
- Can view system statistics
- Can deactivate users

### Security Features
- **Password Encryption**: BCrypt hashing
- **JWT Expiration**: Configurable token expiration
- **CORS Configuration**: Secure cross-origin requests
- **Input Validation**: Server-side validation for all inputs
- **SQL Injection Protection**: JPA/Hibernate protection

---

## 📝 Request/Response Examples

### Standard API Response Format
All API responses follow this format:
```json
{
  "success": boolean,
  "message": string,
  "data": any,
  "statusCode": number
}
```

### Error Response Example
```json
{
  "success": false,
  "message": "Validation failed: Email is required",
  "data": null,
  "statusCode": 400
}
```

### Pagination (Future Enhancement)
```json
{
  "success": true,
  "message": "Data retrieved successfully",
  "data": {
    "content": [...],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 10,
      "totalElements": 100,
      "totalPages": 10
    }
  },
  "statusCode": 200
}
```

---

## 🔄 Project Workflow

### 1. User Registration & Authentication Flow
```
1. User visits frontend
2. User registers with email/password
3. System creates user account (isApproved = false for non-farmers)
4. User receives JWT token
5. Admin/Expert approves user (if needed)
6. User can access protected resources
```

### 2. Query & Response Flow
```
1. Farmer creates query about crop disease
2. Query is stored with PENDING status
3. Expert views pending queries
4. Expert assigns query to themselves
5. Expert provides response with treatment advice
6. Query status changes to IN_PROGRESS
7. Expert marks query as RESOLVED when solved
8. Farmer can close query if satisfied
```

### 3. Discussion Forum Flow
```
1. User creates discussion post
2. Post requires approval (isApproved = false)
3. Admin/Expert approves post
4. Post becomes visible to all users
5. Users can comment and like posts
6. Comments may require approval
7. Popular posts can be pinned
```

### 4. Government Scheme Flow
```
1. Admin/Expert creates government scheme
2. Scheme is marked as active
3. Farmers can search and view schemes
4. System can send notifications about new schemes
5. Schemes can be filtered by eligibility criteria
```

### 5. Notification Flow
```
1. System generates notifications for various events
2. Notifications are stored in database
3. User requests their notifications
4. User marks notifications as read
5. System tracks read/unread status
```

---

## 🎨 Frontend Integration Guide

### 1. Authentication Setup
```javascript
// Login function
const login = async (email, password) => {
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ email, password })
  });
  
  const data = await response.json();
  if (data.success) {
    localStorage.setItem('token', data.data.token);
    localStorage.setItem('user', JSON.stringify(data.data));
  }
  return data;
};

// API call with authentication
const apiCall = async (url, options = {}) => {
  const token = localStorage.getItem('token');
  return fetch(url, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
      ...options.headers
    }
  });
};
```

### 2. Crop Management Integration
```javascript
// Get all crops
const getCrops = async () => {
  const response = await fetch('/api/crops');
  return response.json();
};

// Search crops
const searchCrops = async (name) => {
  const response = await fetch(`/api/crops/search?name=${name}`);
  return response.json();
};

// Get crops by season
const getCropsBySeason = async (season) => {
  const response = await fetch(`/api/crops/season/${season}`);
  return response.json();
};
```

### 3. Disease Management Integration
```javascript
// Get diseases by crop
const getDiseasesByCrop = async (cropId) => {
  const response = await fetch(`/api/diseases/crop/${cropId}`);
  return response.json();
};

// Search diseases by symptoms
const searchDiseasesBySymptoms = async (symptoms) => {
  const response = await fetch(`/api/diseases/symptoms?symptoms=${symptoms}`);
  return response.json();
};
```

### 4. Query System Integration
```javascript
// Create query
const createQuery = async (queryData) => {
  const response = await apiCall('/api/queries', {
    method: 'POST',
    body: JSON.stringify(queryData)
  });
  return response.json();
};

// Get farmer queries
const getFarmerQueries = async () => {
  const response = await apiCall('/api/queries/farmer');
  return response.json();
};

// Add response to query
const addResponse = async (queryId, responseData) => {
  const response = await apiCall(`/api/queries/${queryId}/responses`, {
    method: 'POST',
    body: JSON.stringify(responseData)
  });
  return response.json();
};
```

### 5. Discussion Forum Integration
```javascript
// Get all posts
const getPosts = async () => {
  const response = await fetch('/api/discussion/posts');
  return response.json();
};

// Create post
const createPost = async (postData) => {
  const response = await apiCall('/api/discussion/posts', {
    method: 'POST',
    body: JSON.stringify(postData)
  });
  return response.json();
};

// Get comments for post
const getComments = async (postId) => {
  const response = await fetch(`/api/discussion/comments/post/${postId}`);
  return response.json();
};

// Create comment
const createComment = async (commentData) => {
  const response = await apiCall('/api/discussion/comments', {
    method: 'POST',
    body: JSON.stringify(commentData)
  });
  return response.json();
};
```

### 6. Government Schemes Integration
```javascript
// Get active schemes
const getActiveSchemes = async () => {
  const response = await fetch('/api/schemes/active');
  return response.json();
};

// Search schemes
const searchSchemes = async (name) => {
  const response = await fetch(`/api/schemes/search?name=${name}`);
  return response.json();
};
```

### 7. Notification Integration
```javascript
// Get notifications
const getNotifications = async () => {
  const response = await apiCall('/api/notifications');
  return response.json();
};

// Mark notification as read
const markAsRead = async (notificationId) => {
  const response = await apiCall(`/api/notifications/${notificationId}/read`, {
    method: 'POST'
  });
  return response.json();
};

// Get unread count
const getUnreadCount = async () => {
  const response = await apiCall('/api/notifications/unread-count');
  return response.json();
};
```

### 8. Error Handling
```javascript
const handleApiError = (error) => {
  if (error.status === 401) {
    // Token expired, redirect to login
    localStorage.removeItem('token');
    window.location.href = '/login';
  } else if (error.status === 403) {
    // Insufficient permissions
    alert('You do not have permission to perform this action');
  } else {
    // Other errors
    console.error('API Error:', error);
  }
};
```

---

## 🚀 Deployment Guide

### Prerequisites
- Java 17 or higher
- PostgreSQL 12 or higher
- Maven 3.6 or higher

### Database Setup
1. Install PostgreSQL
2. Create database:
```sql
CREATE DATABASE cdafss_db;
```
3. Update `application.properties` with your database credentials

### Backend Deployment
1. Clone the repository
2. Update configuration in `application.properties`
3. Build the application:
```bash
mvn clean package -DskipTests
```
4. Run the application:
```bash
java -jar target/Crop-Disease-Advisory-and-Farmer-Support-System-0.0.1-SNAPSHOT.war
```

### Configuration
Update `src/main/resources/application.properties`:
```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/cdafss_db
spring.datasource.username=your_username
spring.datasource.password=your_password

# JWT Configuration
jwt.secret=your_secret_key
jwt.expiration=86400000

# Mail Configuration (Optional)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
```

### Swagger Documentation
Access the API documentation at:
- Swagger UI: `http://localhost:8080/api/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/api/api-docs`

---

## 📊 System Features Summary

### Core Features
- ✅ **User Management**: Multi-role authentication system
- ✅ **Crop Database**: Comprehensive crop information
- ✅ **Disease Advisory**: Disease identification and treatment
- ✅ **Query System**: Farmer-expert communication
- ✅ **Discussion Forum**: Community knowledge sharing
- ✅ **Government Schemes**: Agricultural scheme information
- ✅ **Notification System**: Real-time alerts
- ✅ **Search Functionality**: Advanced search capabilities
- ✅ **Content Moderation**: Approval system for content
- ✅ **JWT Security**: Secure token-based authentication

### Technical Features
- ✅ **RESTful API**: Well-structured REST endpoints
- ✅ **Database Relations**: Proper JPA entity relationships
- ✅ **Input Validation**: Comprehensive validation
- ✅ **Error Handling**: Standardized error responses
- ✅ **CORS Support**: Cross-origin resource sharing
- ✅ **Swagger Documentation**: Interactive API documentation
- ✅ **Role-based Access**: Granular permission system

### Future Enhancements
- 📱 **Mobile App**: React Native mobile application
- 🔔 **Real-time Notifications**: WebSocket support
- 📊 **Analytics Dashboard**: System usage analytics
- 🌐 **Multi-language Support**: Internationalization
- 📧 **Email Notifications**: Automated email alerts
- 🗺️ **Geolocation**: Location-based features
- 📈 **Reporting**: Advanced reporting capabilities

---

This comprehensive documentation provides everything needed for frontend integration and system understanding. The API is well-structured, secure, and ready for production use.
