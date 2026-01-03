# Backend API Errors

All API errors follow a consistent format:

```json
{
  "error_code": "UPPER_SNAKE_CASE",
  "message": "English description"
}
```

---

## Registration Errors

### USERNAME_TAKEN
- **Message:** Username is already taken
- **Endpoint:** `POST /auth/register/`
- **HTTP Status:** 409 Conflict

### EMAIL_TAKEN
- **Message:** Email is already taken
- **Endpoint:** `POST /auth/register/`
- **HTTP Status:** 409 Conflict

### PASSWORD_MISMATCH
- **Message:** Passwords do not match
- **Endpoint:** `POST /auth/register/`
- **HTTP Status:** 400 Bad Request

---

## Login / Validation Errors

### USERNAME_EMPTY
- **Message:** Username is required
- **Endpoint:** `POST /auth/login/`
- **HTTP Status:** 400 Bad Request

### PASSWORD_EMPTY
- **Message:** Password is required
- **Endpoint:** `POST /auth/login/`
- **HTTP Status:** 400 Bad Request

### USER_NOT_FOUND
- **Message:** User does not exist
- **Endpoint:** `POST /auth/login/`
- **HTTP Status:** 404 Not Found

### INVALID_CREDENTIALS
- **Message:** Invalid username or password
- **Endpoint:** `POST /auth/login/`
- **HTTP Status:** 401 Unauthorized

---

## Authentication Errors

### TOKEN_MISSING
- **Message:** Authorization token is required
- **Endpoint:** All authenticated endpoints
- **HTTP Status:** 401 Unauthorized

### INVALID_TOKEN_HEADER
- **Message:** Token header must be 'Bearer <token>'
- **Endpoint:** All authenticated endpoints
- **HTTP Status:** 401 Unauthorized

### TOKEN_EXPIRED
- **Message:** Token has expired
- **Endpoint:** All authenticated endpoints
- **HTTP Status:** 401 Unauthorized

### INVALID_TOKEN
- **Message:** Token is invalid
- **Endpoint:** All authenticated endpoints
- **HTTP Status:** 401 Unauthorized

### INVALID_USER
- **Message:** User associated with token does not exist
- **Endpoint:** All authenticated endpoints
- **HTTP Status:** 401 Unauthorized

---

## Keycloak Errors

### KEYCLOAK_UNAVAILABLE
- **Message:** Authentication service is unavailable
- **Endpoint:** All authentication endpoints
- **HTTP Status:** 503 Service Unavailable

### KEYCLOAK_USER_CREATION_FAILED
- **Message:** Failed to create user in authentication service
- **Endpoint:** `POST /auth/register/`
- **HTTP Status:** 500 Internal Server Error

### KEYCLOAK_LOGOUT_FAILED
- **Message:** Failed to logout user
- **Endpoint:** `POST /auth/logout/`
- **HTTP Status:** 500 Internal Server Error

### REFRESH_TOKEN_INVALID
- **Message:** Refresh token is invalid or expired
- **Endpoint:** `POST /auth/refresh-token/`
- **HTTP Status:** 401 Unauthorized

---

## Generic Errors

### UNKNOWN_ERROR
- **Message:** An unexpected error occurred
- **Endpoint:** Any endpoint
- **HTTP Status:** 500 Internal Server Error

### VALIDATION_ERROR
- **Message:** Validation failed (with field-specific details)
- **Endpoint:** Any endpoint with request body
- **HTTP Status:** 400 Bad Request

---

## Error Handling in Frontend

Frontend applications should:

1. Check `error_code` for programmatic handling
2. Display `message` to users (already in English)
3. Handle HTTP status codes for fallback behavior

Example error handling:

```kotlin
when (response.error_code) {
    "USERNAME_TAKEN" -> showError("Username already exists")
    "PASSWORD_MISMATCH" -> showError("Passwords don't match")
    "TOKEN_EXPIRED" -> refreshToken()
    else -> showError(response.message)
}
```
