# Crop Disease Advisory & Farmer Support System - API Reference

This document lists all REST endpoints exposed by the backend, their HTTP methods, request inputs, and response formats.

- Base URL: http(s)://<host>[:port]
- All responses are wrapped in:

```json
{
  "success": boolean,
  "message": string,
  "data": any | null,
  "statusCode": number
}
```

- Authentication: Endpoints that operate on the current user require an Authorization header with a Bearer JWT token.

```http
Authorization: Bearer <JWT>
```

## Authentication (`/api/auth`)

### GET /api/auth/test
- Request: none
- Response: ApiResponse<string>

### POST /api/auth/login
- Request Body (application/json):
```json
{
  "email": "string",
  "password": "string"
}
```
- Response: ApiResponse<AuthResponse>
```json
{
  "token": "string",
  "type": "Bearer",
  "id": 0,
  "name": "string",
  "email": "string",
  "role": "FARMER|EXPERT|ADMIN",
  "isApproved": true
}
```

### POST /api/auth/register
- Request Body (application/json):
```json
{
  "name": "string",
  "email": "string",
  "password": "string",
  "role": "FARMER|EXPERT|ADMIN"
}
```
- Response: ApiResponse<AuthResponse>

### GET /api/auth/me
- Auth: Bearer JWT required
- Response: ApiResponse<User>

## Crops (`/api/crops`)

### GET /api/crops
- Response: ApiResponse<Crop[]>

### GET /api/crops/{id}
- Path Params: id: number
- Response: ApiResponse<Crop> (404 if not found)

### GET /api/crops/search?name={name}
- Query Params: name: string
- Response: ApiResponse<Crop[]>

### GET /api/crops/season/{season}
- Path Params: season: string
- Response: ApiResponse<Crop[]>

### GET /api/crops/family/{family}
- Path Params: family: string
- Response: ApiResponse<Crop[]>

### GET /api/crops/families
- Response: ApiResponse<string[]>

### GET /api/crops/seasons
- Response: ApiResponse<string[]>

### POST /api/crops
- Request Body:
```json
{
  "name": "string",
  "family": "string",
  "growingSeason": "string",
  "description": "string",
  "...": "other crop fields per entity"
}
```
- Response: ApiResponse<Crop>

### PUT /api/crops/{id}
- Path Params: id: number
- Request Body: Crop (same structure as POST)
- Response: ApiResponse<Crop>

### DELETE /api/crops/{id}
- Path Params: id: number
- Response: ApiResponse<null>

## Diseases (`/api/diseases`)

### GET /api/diseases
- Response: ApiResponse<Disease[]>

### GET /api/diseases/{id}
- Path Params: id: number
- Response: ApiResponse<Disease> (404 if not found)

### GET /api/diseases/crop/{cropId}
- Path Params: cropId: number
- Response: ApiResponse<Disease[]>

### GET /api/diseases/search?name={name}
- Query Params: name: string
- Response: ApiResponse<Disease[]>

### GET /api/diseases/symptoms?symptoms={symptoms}
- Query Params: symptoms: string
- Response: ApiResponse<Disease[]>

### GET /api/diseases/severity/{severity}
- Path Params: severity: string
- Response: ApiResponse<Disease[]>

### GET /api/diseases/stage/{stage}
- Path Params: stage: string
- Response: ApiResponse<Disease[]>

### GET /api/diseases/crop/{cropId}/severity/{severity}
- Path Params: cropId: number, severity: string
- Response: ApiResponse<Disease[]>

### GET /api/diseases/severity-levels
- Response: ApiResponse<string[]>

### GET /api/diseases/affected-stages
- Response: ApiResponse<string[]>

### POST /api/diseases
- Request Body: Disease
```json
{
  "name": "string",
  "severity": "string",
  "affectedStage": "string",
  "symptoms": "string",
  "cropId": 0,
  "...": "other disease fields per entity"
}
```
- Response: ApiResponse<Disease>

### PUT /api/diseases/{id}
- Path Params: id: number
- Request Body: Disease
- Response: ApiResponse<Disease>

### DELETE /api/diseases/{id}
- Path Params: id: number
- Response: ApiResponse<null>

## Government Schemes (`/api/schemes`)

### GET /api/schemes
- Response: ApiResponse<GovernmentScheme[]>

### GET /api/schemes/active
- Response: ApiResponse<GovernmentScheme[]>

### GET /api/schemes/currently-active
- Response: ApiResponse<GovernmentScheme[]>

### GET /api/schemes/expired
- Response: ApiResponse<GovernmentScheme[]>

### GET /api/schemes/{id}
- Path Params: id: number
- Response: ApiResponse<GovernmentScheme> (404 if not found)

### GET /api/schemes/search?name={name}
- Query Params: name: string
- Response: ApiResponse<GovernmentScheme[]>

### GET /api/schemes/search/description?keyword={keyword}
- Query Params: keyword: string
- Response: ApiResponse<GovernmentScheme[]>

### GET /api/schemes/search/eligibility?criteria={criteria}
- Query Params: criteria: string
- Response: ApiResponse<GovernmentScheme[]>

### GET /api/schemes/my-schemes
- Auth: Bearer JWT required
- Response: ApiResponse<GovernmentScheme[]>

### POST /api/schemes
- Auth: Bearer JWT required
- Request Body: GovernmentScheme
```json
{
  "title": "string",
  "description": "string",
  "eligibility": "string",
  "startDate": "yyyy-MM-dd",
  "endDate": "yyyy-MM-dd",
  "active": true,
  "...": "other fields per entity"
}
```
- Response: ApiResponse<GovernmentScheme>

### PUT /api/schemes/{id}
- Path Params: id: number
- Request Body: GovernmentScheme
- Response: ApiResponse<GovernmentScheme>

### DELETE /api/schemes/{id}
- Path Params: id: number
- Response: ApiResponse<null>

### POST /api/schemes/{id}/activate
- Path Params: id: number
- Response: ApiResponse<null>

## Discussion Posts (`/api/discussion/posts`)

### GET /api/discussion/posts
- Response: ApiResponse<DiscussionPost[]>

### GET /api/discussion/posts/pinned
- Response: ApiResponse<DiscussionPost[]>

### GET /api/discussion/posts/{id}
- Path Params: id: number
- Side-effect: increments view count
- Response: ApiResponse<DiscussionPost> (404 if not found)

### GET /api/discussion/posts/category/{category}
- Path Params: category: enum DiscussionPost.PostCategory
- Response: ApiResponse<DiscussionPost[]>

### GET /api/discussion/posts/crop/{cropId}
- Path Params: cropId: number
- Response: ApiResponse<DiscussionPost[]>

### GET /api/discussion/posts/search?keyword={keyword}
- Query Params: keyword: string
- Response: ApiResponse<DiscussionPost[]>

### GET /api/discussion/posts/popular
- Response: ApiResponse<DiscussionPost[]>

### GET /api/discussion/posts/trending
- Response: ApiResponse<DiscussionPost[]>

### GET /api/discussion/posts/my-posts
- Auth: Bearer JWT required
- Response: ApiResponse<DiscussionPost[]>

### GET /api/discussion/posts/pending
- Response: ApiResponse<DiscussionPost[]>

### POST /api/discussion/posts
- Auth: Bearer JWT required
- Request Body: DiscussionPost
```json
{
  "title": "string",
  "content": "string",
  "category": "GENERAL|HELP|ADVICE|...",
  "cropId": 0,
  "...": "other fields per entity"
}
```
- Response: ApiResponse<DiscussionPost>

### PUT /api/discussion/posts/{id}
- Path Params: id: number
- Request Body: DiscussionPost
- Response: ApiResponse<DiscussionPost>

### POST /api/discussion/posts/{id}/approve
- Path Params: id: number
- Response: ApiResponse<DiscussionPost>

### POST /api/discussion/posts/{id}/pin
- Path Params: id: number
- Response: ApiResponse<DiscussionPost>

### POST /api/discussion/posts/{id}/unpin
- Path Params: id: number
- Response: ApiResponse<DiscussionPost>

### POST /api/discussion/posts/{id}/like
- Path Params: id: number
- Response: ApiResponse<DiscussionPost>

### DELETE /api/discussion/posts/{id}
- Path Params: id: number
- Response: ApiResponse<null>

## Discussion Comments (`/api/discussion/comments`)

### GET /api/discussion/comments/post/{postId}
- Path Params: postId: number
- Response: ApiResponse<DiscussionComment[]>

### GET /api/discussion/comments/post/{postId}/top-level
- Path Params: postId: number
- Response: ApiResponse<DiscussionComment[]>

### GET /api/discussion/comments/parent/{parentCommentId}
- Path Params: parentCommentId: number
- Response: ApiResponse<DiscussionComment[]>

### GET /api/discussion/comments/{id}
- Path Params: id: number
- Response: ApiResponse<DiscussionComment> (404 if not found)

### GET /api/discussion/comments/my-comments
- Auth: Bearer JWT required
- Response: ApiResponse<DiscussionComment[]>

### GET /api/discussion/comments/pending
- Response: ApiResponse<DiscussionComment[]>

### POST /api/discussion/comments
- Auth: Bearer JWT required
- Request Body: DiscussionComment
```json
{
  "postId": 0,
  "content": "string",
  "parentCommentId": 0,
  "...": "other fields per entity"
}
```
- Response: ApiResponse<DiscussionComment>

### PUT /api/discussion/comments/{id}
- Path Params: id: number
- Request Body: DiscussionComment
- Response: ApiResponse<DiscussionComment>

### POST /api/discussion/comments/{id}/approve
- Path Params: id: number
- Response: ApiResponse<DiscussionComment>

### POST /api/discussion/comments/{id}/like
- Path Params: id: number
- Response: ApiResponse<DiscussionComment>

### DELETE /api/discussion/comments/{id}
- Path Params: id: number
- Response: ApiResponse<null>

## Queries (`/api/queries`)

### GET /api/queries
- Response: ApiResponse<Query[]>

### GET /api/queries/{id}
- Path Params: id: number
- Response: ApiResponse<Query> (404 if not found)

### GET /api/queries/farmer
- Auth: Bearer JWT required
- Response: ApiResponse<Query[]>

### GET /api/queries/expert
- Auth: Bearer JWT required
- Response: ApiResponse<Query[]>

### GET /api/queries/status/{status}
- Path Params: status: enum Query.QueryStatus
- Response: ApiResponse<Query[]>

### GET /api/queries/pending
- Response: ApiResponse<Query[]>

### GET /api/queries/search?keyword={keyword}
- Query Params: keyword: string
- Response: ApiResponse<Query[]>

### GET /api/queries/crop/{cropId}
- Path Params: cropId: number
- Response: ApiResponse<Query[]>

### GET /api/queries/disease/{diseaseId}
- Path Params: diseaseId: number
- Response: ApiResponse<Query[]>

### POST /api/queries
- Auth: Bearer JWT required
- Request Body: Query
```json
{
  "title": "string",
  "description": "string",
  "cropId": 0,
  "diseaseId": 0,
  "...": "other fields per entity"
}
```
- Response: ApiResponse<Query>

### POST /api/queries/{queryId}/assign
- Auth: Bearer JWT required (expert)
- Path Params: queryId: number
- Response: ApiResponse<Query>

### POST /api/queries/{queryId}/responses
- Auth: Bearer JWT required (expert)
- Path Params: queryId: number
- Request Body: QueryResponse
```json
{
  "content": "string",
  "attachments": ["string"],
  "...": "other fields per entity"
}
```
- Response: ApiResponse<QueryResponse>

### GET /api/queries/{queryId}/responses
- Path Params: queryId: number
- Response: ApiResponse<QueryResponse[]>

### GET /api/queries/expert/responses
- Auth: Bearer JWT required
- Response: ApiResponse<QueryResponse[]>

### POST /api/queries/{queryId}/close
- Auth: Bearer JWT required
- Path Params: queryId: number
- Response: ApiResponse<null>

### GET /api/queries/stats
- Auth: Bearer JWT required
- Response: ApiResponse<object> (implementation-specific)

## Notifications (`/api/notifications`)

### GET /api/notifications
- Auth: Bearer JWT required
- Response: ApiResponse<Notification[]>

### GET /api/notifications/unread
- Auth: Bearer JWT required
- Response: ApiResponse<Notification[]>

### GET /api/notifications/unread-count
- Auth: Bearer JWT required
- Response: ApiResponse<number>

### POST /api/notifications/{id}/read
- Path Params: id: number
- Response: ApiResponse<Notification>

### POST /api/notifications/mark-all-read
- Auth: Bearer JWT required
- Response: ApiResponse<null>

## Admin (`/api/admin`)

### GET /api/admin/users
- Response: ApiResponse<User[]>

### GET /api/admin/users/role/{role}
- Path Params: role: enum User.UserRole
- Response: ApiResponse<User[]>

### GET /api/admin/users/pending-approval
- Response: ApiResponse<User[]>

### GET /api/admin/users/farmers/state/{state}
- Path Params: state: string
- Response: ApiResponse<User[]>

### GET /api/admin/users/farmers/district/{district}
- Path Params: district: string
- Response: ApiResponse<User[]>

### POST /api/admin/users/{userId}/approve
- Path Params: userId: number
- Response: ApiResponse<User>

### PUT /api/admin/users/{userId}
- Path Params: userId: number
- Request Body: User
- Response: ApiResponse<User>

### POST /api/admin/users/{userId}/deactivate
- Path Params: userId: number
- Response: ApiResponse<null>

---

Notes
- Entities (`User`, `Crop`, `Disease`, `GovernmentScheme`, `DiscussionPost`, `DiscussionComment`, `Query`, `QueryResponse`, `Notification`) are defined under `src/main/java/.../entity`. Field names above are indicative; consult entities for the exact schema.
- Error responses typically use HTTP 400 with `ApiResponse.error(message)`, while some GET-by-id endpoints return HTTP 404 when not found.
