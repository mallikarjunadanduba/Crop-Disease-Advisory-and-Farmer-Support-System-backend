# Crop Disease Advisory and Farmer Support System - API Integration Guide

## Table of Contents
1. [Overview](#overview)
2. [Authentication & Authorization](#authentication--authorization)
3. [API Base Configuration](#api-base-configuration)
4. [User Workflows](#user-workflows)
5. [Complete API Endpoints](#complete-api-endpoints)
6. [React Integration Examples](#react-integration-examples)
7. [Error Handling](#error-handling)
8. [File Upload Guidelines](#file-upload-guidelines)

## Overview

This document provides comprehensive API documentation for integrating the Crop Disease Advisory and Farmer Support System backend with a React frontend. The system supports three user roles: **Farmer**, **Expert**, and **Admin**.

### System Architecture
- **Backend**: Spring Boot REST API
- **Database**: PostgreSQL
- **Authentication**: JWT (JSON Web Tokens)
- **File Storage**: Local file system
- **API Documentation**: Swagger/OpenAPI 3.0

## Authentication & Authorization

### JWT Token Structure
```json
{
  "sub": "user@example.com",
  "iat": 1640995200,
  "exp": 1641081600,
  "role": "FARMER",
  "userId": 1
}
```

### Token Management
- **Access Token**: Valid for 24 hours
- **Refresh Token**: Valid for 7 days
- **Header Format**: `Authorization: Bearer <token>`

## API Base Configuration

### Base URL
```
Development: http://localhost:8080
Production: https://your-domain.com
```

### Common Headers
```javascript
const headers = {
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${token}`
};
```

### CORS Configuration
- **Allowed Origins**: `http://localhost:3000`, `http://localhost:3001`
- **Allowed Methods**: GET, POST, PUT, DELETE, OPTIONS
- **Allowed Headers**: Authorization, Content-Type

## User Workflows

### 1. Farmer Workflow

#### Registration & Login
1. **Register** → `POST /api/auth/register`
2. **Login** → `POST /api/auth/login`
3. **Get Profile** → `GET /api/auth/profile`

#### Main Activities
1. **Browse Crops & Diseases**
   - View available crops → `GET /api/crops`
   - Search diseases → `GET /api/diseases/search`
   - Get disease details → `GET /api/diseases/{id}`

2. **Submit Queries**
   - Create query → `POST /api/queries`
   - Upload query with image → `POST /api/queries/with-image`
   - View my queries → `GET /api/queries/my-queries`

3. **Participate in Discussions**
   - Browse forum posts → `GET /api/discussion/posts`
   - Create post → `POST /api/discussion/posts`
   - Search posts → `GET /api/discussion/posts/search`

4. **View Government Schemes**
   - Browse schemes → `GET /api/government-schemes`
   - Search schemes → `GET /api/government-schemes/search`

5. **Manage Notifications**
   - View notifications → `GET /api/notifications`
   - Mark as read → `PUT /api/notifications/{id}/read`

### 2. Expert Workflow

#### Registration & Approval
1. **Register** → `POST /api/auth/register` (role: EXPERT)
2. **Wait for Admin Approval** → Admin approves via `PUT /api/admin/users/{id}/approve`
3. **Login** → `POST /api/auth/login`

#### Main Activities
1. **Answer Farmer Queries**
   - View pending queries → `GET /api/queries/pending`
   - Respond to query → `POST /api/queries/{id}/respond`
   - Mark query as resolved → `PUT /api/queries/{id}/resolve`

2. **Moderate Discussion Forum**
   - View all posts → `GET /api/discussion/posts/admin/all`
   - Approve/reject posts → `POST /api/discussion/posts/{id}/approve`
   - Bulk operations → `POST /api/discussion/posts/admin/bulk-approve`

3. **Manage Content**
   - Add new crops → `POST /api/crops`
   - Add new diseases → `POST /api/diseases`
   - Update disease information → `PUT /api/diseases/{id}`

### 3. Admin Workflow

#### Login & Dashboard
1. **Login** → `POST /api/auth/login` (role: ADMIN)
2. **View Dashboard** → `GET /api/admin/dashboard/stats`

#### Main Activities
1. **User Management**
   - View all users → `GET /api/admin/users`
   - Approve experts → `PUT /api/admin/users/{id}/approve`
   - Deactivate users → `PUT /api/admin/users/{id}/deactivate`

2. **Content Management**
   - Manage crops → Full CRUD operations
   - Manage diseases → Full CRUD operations
   - Manage government schemes → Full CRUD operations

3. **Analytics & Reports**
   - Dashboard statistics → `GET /api/admin/dashboard/stats`
   - Query analytics → `GET /api/admin/analytics/queries`
   - User analytics → `GET /api/admin/analytics/users`

4. **System Management**
   - Send notifications → `POST /api/notifications/admin/create`
   - Bulk notifications → `POST /api/notifications/admin/bulk-send`
   - System health → `GET /api/admin/system/health`

## Complete API Endpoints

### Authentication Endpoints

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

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
```

#### Login User
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "password123"
}
```

#### Get User Profile
```http
GET /api/auth/profile
Authorization: Bearer <token>
```

### Crop Management Endpoints

#### Get All Crops
```http
GET /api/crops
```

#### Get Crop by ID
```http
GET /api/crops/{id}
```

#### Search Crops
```http
GET /api/crops/search?keyword=wheat
```

#### Create Crop (Admin/Expert)
```http
POST /api/crops
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Wheat",
  "description": "Wheat is a cereal grain",
  "season": "Rabi",
  "plantingTime": "October-November",
  "harvestTime": "March-April",
  "waterRequirements": "Moderate",
  "soilType": "Well-drained loamy soil"
}
```

### Disease Management Endpoints

#### Get All Diseases
```http
GET /api/diseases
```

#### Get Disease by ID
```http
GET /api/diseases/{id}
```

#### Search Diseases
```http
GET /api/diseases/search?keyword=rust&cropId=1
```

#### Get Diseases by Crop
```http
GET /api/diseases/crop/{cropId}
```

#### Create Disease (Admin/Expert)
```http
POST /api/diseases
Authorization: Bearer <token>
Content-Type: application/json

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

### Query Management Endpoints

#### Get All Queries (Farmer)
```http
GET /api/queries/my-queries
Authorization: Bearer <token>
```

#### Get Pending Queries (Expert)
```http
GET /api/queries/pending
Authorization: Bearer <token>
```

#### Create Query
```http
POST /api/queries
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Yellow spots on wheat leaves",
  "description": "I noticed yellow spots appearing on my wheat crop leaves",
  "cropId": 1,
  "diseaseId": 1,
  "priority": "HIGH"
}
```

#### Create Query with Image
```http
POST /api/queries/with-image
Authorization: Bearer <token>
Content-Type: multipart/form-data

title: Yellow spots on wheat leaves
description: I noticed yellow spots appearing on my wheat crop leaves
cropId: 1
diseaseId: 1
priority: HIGH
image: [file]
```

#### Respond to Query (Expert)
```http
POST /api/queries/{id}/respond
Authorization: Bearer <token>
Content-Type: application/json

{
  "response": "This appears to be wheat rust. Apply fungicide immediately.",
  "isSolution": true
}
```

#### Mark Query as Resolved
```http
PUT /api/queries/{id}/resolve
Authorization: Bearer <token>
```

### Discussion Forum Endpoints

#### Get All Posts
```http
GET /api/discussion/posts
```

#### Get Post by ID
```http
GET /api/discussion/posts/{id}
```

#### Create Post
```http
POST /api/discussion/posts
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Best practices for wheat cultivation",
  "content": "I want to share some tips for better wheat yield...",
  "category": "FARMING_TIPS",
  "cropId": 1
}
```

#### Create Post with Image
```http
POST /api/discussion/posts/with-image
Authorization: Bearer <token>
Content-Type: multipart/form-data

title: Best practices for wheat cultivation
content: I want to share some tips for better wheat yield...
category: FARMING_TIPS
cropId: 1
image: [file]
```

#### Search Posts
```http
GET /api/discussion/posts/search?keyword=wheat
```

#### Get Posts by Category
```http
GET /api/discussion/posts/category/FARMING_TIPS
```

#### Like Post
```http
POST /api/discussion/posts/{id}/like
Authorization: Bearer <token>
```

#### Approve Post (Admin/Expert)
```http
POST /api/discussion/posts/{id}/approve
Authorization: Bearer <token>
```

### Government Scheme Endpoints

#### Get All Schemes
```http
GET /api/government-schemes
```

#### Get Scheme by ID
```http
GET /api/government-schemes/{id}
```

#### Search Schemes
```http
GET /api/government-schemes/search?keyword=PM-KISAN
```

#### Create Scheme (Admin)
```http
POST /api/government-schemes
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "PM-KISAN",
  "description": "Direct income support to farmers",
  "eligibilityCriteria": "Small and marginal farmers",
  "benefits": "Rs. 6000 per year",
  "applicationProcess": "Online application",
  "officialWebsite": "https://pmkisan.gov.in",
  "contactInfo": "1800-180-1551"
}
```

### Notification Endpoints

#### Get User Notifications
```http
GET /api/notifications
Authorization: Bearer <token>
```

#### Get Unread Notifications
```http
GET /api/notifications/unread
Authorization: Bearer <token>
```

#### Mark Notification as Read
```http
PUT /api/notifications/{id}/read
Authorization: Bearer <token>
```

#### Mark All as Read
```http
PUT /api/notifications/mark-all-read
Authorization: Bearer <token>
```

### Admin Endpoints

#### Get Dashboard Statistics
```http
GET /api/admin/dashboard/stats
Authorization: Bearer <token>
```

#### Get All Users
```http
GET /api/admin/users
Authorization: Bearer <token>
```

#### Approve User
```http
PUT /api/admin/users/{id}/approve
Authorization: Bearer <token>
```

#### Get Query Analytics
```http
GET /api/admin/analytics/queries
Authorization: Bearer <token>
```

#### Get User Analytics
```http
GET /api/admin/analytics/users
Authorization: Bearer <token>
```

#### Create Notification
```http
POST /api/notifications/admin/create
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "System Maintenance",
  "content": "System will be down for maintenance",
  "type": "SYSTEM_UPDATE",
  "priority": "HIGH",
  "userId": 1
}
```

### Search Endpoints

#### Global Search
```http
GET /api/search?keyword=wheat&searchCrops=true&searchDiseases=true
Authorization: Bearer <token>
```

### File Upload Endpoints

#### Upload Single File
```http
POST /api/files/upload
Authorization: Bearer <token>
Content-Type: multipart/form-data

file: [file]
subdirectory: queries
```

#### Upload Multiple Files
```http
POST /api/files/upload-multiple
Authorization: Bearer <token>
Content-Type: multipart/form-data

files: [file1, file2, file3]
subdirectory: posts
```

#### Download/View File
```http
GET /api/files/{subdirectory}/{filename}
```

## React Integration Examples

### 1. Authentication Service

```javascript
// services/authService.js
const API_BASE_URL = 'http://localhost:8080/api';

class AuthService {
  async login(email, password) {
    const response = await fetch(`${API_BASE_URL}/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ email, password }),
    });
    
    if (!response.ok) {
      throw new Error('Login failed');
    }
    
    const data = await response.json();
    localStorage.setItem('token', data.data.token);
    return data.data;
  }

  async register(userData) {
    const response = await fetch(`${API_BASE_URL}/auth/register`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(userData),
    });
    
    if (!response.ok) {
      throw new Error('Registration failed');
    }
    
    return response.json();
  }

  async getProfile() {
    const token = localStorage.getItem('token');
    const response = await fetch(`${API_BASE_URL}/auth/profile`, {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    
    if (!response.ok) {
      throw new Error('Failed to get profile');
    }
    
    return response.json();
  }

  logout() {
    localStorage.removeItem('token');
  }

  isAuthenticated() {
    return !!localStorage.getItem('token');
  }
}

export default new AuthService();
```

### 2. API Service with Error Handling

```javascript
// services/apiService.js
const API_BASE_URL = 'http://localhost:8080/api';

class ApiService {
  async request(endpoint, options = {}) {
    const token = localStorage.getItem('token');
    
    const config = {
      headers: {
        'Content-Type': 'application/json',
        ...(token && { 'Authorization': `Bearer ${token}` }),
        ...options.headers,
      },
      ...options,
    };

    try {
      const response = await fetch(`${API_BASE_URL}${endpoint}`, config);
      
      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Request failed');
      }
      
      return await response.json();
    } catch (error) {
      console.error('API Error:', error);
      throw error;
    }
  }

  // Crop methods
  async getCrops() {
    return this.request('/crops');
  }

  async getCrop(id) {
    return this.request(`/crops/${id}`);
  }

  async searchCrops(keyword) {
    return this.request(`/crops/search?keyword=${keyword}`);
  }

  // Disease methods
  async getDiseases() {
    return this.request('/diseases');
  }

  async getDisease(id) {
    return this.request(`/diseases/${id}`);
  }

  async searchDiseases(keyword, cropId) {
    const params = new URLSearchParams({ keyword });
    if (cropId) params.append('cropId', cropId);
    return this.request(`/diseases/search?${params}`);
  }

  // Query methods
  async getMyQueries() {
    return this.request('/queries/my-queries');
  }

  async getPendingQueries() {
    return this.request('/queries/pending');
  }

  async createQuery(queryData) {
    return this.request('/queries', {
      method: 'POST',
      body: JSON.stringify(queryData),
    });
  }

  async createQueryWithImage(formData) {
    return this.request('/queries/with-image', {
      method: 'POST',
      headers: {}, // Let browser set Content-Type for FormData
      body: formData,
    });
  }

  async respondToQuery(queryId, responseData) {
    return this.request(`/queries/${queryId}/respond`, {
      method: 'POST',
      body: JSON.stringify(responseData),
    });
  }

  // Discussion methods
  async getPosts() {
    return this.request('/discussion/posts');
  }

  async getPost(id) {
    return this.request(`/discussion/posts/${id}`);
  }

  async createPost(postData) {
    return this.request('/discussion/posts', {
      method: 'POST',
      body: JSON.stringify(postData),
    });
  }

  async searchPosts(keyword) {
    return this.request(`/discussion/posts/search?keyword=${keyword}`);
  }

  // Government Scheme methods
  async getSchemes() {
    return this.request('/government-schemes');
  }

  async getScheme(id) {
    return this.request(`/government-schemes/${id}`);
  }

  // Notification methods
  async getNotifications() {
    return this.request('/notifications');
  }

  async markNotificationAsRead(id) {
    return this.request(`/notifications/${id}/read`, {
      method: 'PUT',
    });
  }

  // Admin methods
  async getDashboardStats() {
    return this.request('/admin/dashboard/stats');
  }

  async getUsers() {
    return this.request('/admin/users');
  }

  async approveUser(userId) {
    return this.request(`/admin/users/${userId}/approve`, {
      method: 'PUT',
    });
  }

  // File upload methods
  async uploadFile(file, subdirectory = 'general') {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('subdirectory', subdirectory);
    
    return this.request('/files/upload', {
      method: 'POST',
      headers: {}, // Let browser set Content-Type
      body: formData,
    });
  }
}

export default new ApiService();
```

### 3. React Hooks for State Management

```javascript
// hooks/useAuth.js
import { useState, useEffect, createContext, useContext } from 'react';
import authService from '../services/authService';

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const initAuth = async () => {
      if (authService.isAuthenticated()) {
        try {
          const profile = await authService.getProfile();
          setUser(profile.data);
        } catch (error) {
          authService.logout();
        }
      }
      setLoading(false);
    };

    initAuth();
  }, []);

  const login = async (email, password) => {
    const data = await authService.login(email, password);
    setUser(data.user);
    return data;
  };

  const register = async (userData) => {
    const data = await authService.register(userData);
    return data;
  };

  const logout = () => {
    authService.logout();
    setUser(null);
  };

  const value = {
    user,
    login,
    register,
    logout,
    isAuthenticated: !!user,
    loading,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
```

### 4. Component Examples

```javascript
// components/LoginForm.jsx
import React, { useState } from 'react';
import { useAuth } from '../hooks/useAuth';

const LoginForm = () => {
  const [formData, setFormData] = useState({
    email: '',
    password: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const { login } = useAuth();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      await login(formData.email, formData.password);
      // Redirect to dashboard
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <div>
        <label>Email:</label>
        <input
          type="email"
          value={formData.email}
          onChange={(e) => setFormData({ ...formData, email: e.target.value })}
          required
        />
      </div>
      <div>
        <label>Password:</label>
        <input
          type="password"
          value={formData.password}
          onChange={(e) => setFormData({ ...formData, password: e.target.value })}
          required
        />
      </div>
      {error && <div className="error">{error}</div>}
      <button type="submit" disabled={loading}>
        {loading ? 'Logging in...' : 'Login'}
      </button>
    </form>
  );
};

export default LoginForm;
```

```javascript
// components/QueryForm.jsx
import React, { useState } from 'react';
import apiService from '../services/apiService';

const QueryForm = () => {
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    cropId: '',
    diseaseId: '',
    priority: 'MEDIUM',
  });
  const [image, setImage] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      if (image) {
        const formDataWithImage = new FormData();
        Object.keys(formData).forEach(key => {
          formDataWithImage.append(key, formData[key]);
        });
        formDataWithImage.append('image', image);
        
        await apiService.createQueryWithImage(formDataWithImage);
      } else {
        await apiService.createQuery(formData);
      }
      
      // Reset form or redirect
      setFormData({
        title: '',
        description: '',
        cropId: '',
        diseaseId: '',
        priority: 'MEDIUM',
      });
      setImage(null);
    } catch (error) {
      console.error('Error creating query:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <div>
        <label>Title:</label>
        <input
          type="text"
          value={formData.title}
          onChange={(e) => setFormData({ ...formData, title: e.target.value })}
          required
        />
      </div>
      <div>
        <label>Description:</label>
        <textarea
          value={formData.description}
          onChange={(e) => setFormData({ ...formData, description: e.target.value })}
          required
        />
      </div>
      <div>
        <label>Image (optional):</label>
        <input
          type="file"
          accept="image/*"
          onChange={(e) => setImage(e.target.files[0])}
        />
      </div>
      <button type="submit" disabled={loading}>
        {loading ? 'Submitting...' : 'Submit Query'}
      </button>
    </form>
  );
};

export default QueryForm;
```

## Error Handling

### Standard Error Response Format
```json
{
  "success": false,
  "message": "Error message",
  "data": null,
  "timestamp": "2023-10-26T10:00:00Z"
}
```

### Validation Error Response
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "email": "Invalid email format",
    "password": "Password must be at least 6 characters"
  },
  "timestamp": "2023-10-26T10:00:00Z"
}
```

### HTTP Status Codes
- **200**: Success
- **201**: Created
- **400**: Bad Request
- **401**: Unauthorized
- **403**: Forbidden
- **404**: Not Found
- **500**: Internal Server Error

## File Upload Guidelines

### Supported File Types
- **Images**: JPG, JPEG, PNG, GIF
- **Documents**: PDF, DOC, DOCX
- **Maximum Size**: 10MB per file

### File Upload Process
1. Use `multipart/form-data` content type
2. Include file in FormData object
3. Specify subdirectory for organization
4. Handle upload progress and errors
5. Store returned file URL for future reference

### File URL Format
```
http://localhost:8080/api/files/{subdirectory}/{filename}
```

## Security Considerations

1. **Always validate user input** on the frontend
2. **Store JWT tokens securely** (localStorage for development, httpOnly cookies for production)
3. **Implement token refresh** mechanism
4. **Sanitize file uploads** before processing
5. **Use HTTPS** in production
6. **Implement rate limiting** for API calls
7. **Validate file types and sizes** before upload

## Testing the API

### Using Swagger UI
1. Start the application
2. Navigate to `http://localhost:8080/swagger-ui.html`
3. Use the interactive API documentation
4. Test endpoints with sample data

### Using Postman/Insomnia
1. Import the OpenAPI specification
2. Set up authentication headers
3. Test all endpoints systematically
4. Verify response formats

This comprehensive guide should provide everything needed to integrate the Crop Disease Advisory and Farmer Support System backend with a React frontend application.
