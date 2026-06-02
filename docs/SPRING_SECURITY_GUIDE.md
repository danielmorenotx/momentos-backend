# Spring Security with JWT - Complete Guide

This document explains how JWT authentication works in this project and what each class does.

---

## Table of Contents

1. [Overview](#overview)
2. [How JWT Authentication Works](#how-jwt-authentication-works)
3. [The Classes and Their Roles](#the-classes-and-their-roles)
4. [Request Flow Diagrams](#request-flow-diagrams)
5. [Key Concepts](#key-concepts)

---

## Overview

Spring Security is a framework that handles authentication (who are you?) and authorization (what can you do?).

In this project, we use **JWT (JSON Web Tokens)** for authentication instead of traditional session-based auth.

### Why JWT?

| Session-Based | JWT-Based |
|---------------|-----------|
| Server stores session data | Server stores nothing |
| Requires session storage (memory/DB) | Stateless - token contains all info |
| Hard to scale across multiple servers | Easy to scale - any server can verify |
| Cookie-based | Header-based |

---

## How JWT Authentication Works

### Registration Flow

```
┌─────────┐                                    ┌─────────┐
│ Client  │                                    │ Server  │
└────┬────┘                                    └────┬────┘
     │                                              │
     │  POST /api/auth/register                     │
     │  { email, password, name }                   │
     │ ────────────────────────────────────────────▶│
     │                                              │
     │                                              │ 1. Check if email exists
     │                                              │ 2. Hash password with BCrypt
     │                                              │ 3. Save user to database
     │                                              │ 4. Generate JWT token
     │                                              │
     │  { token, email, name }                      │
     │ ◀────────────────────────────────────────────│
     │                                              │
```

### Login Flow

```
┌─────────┐                                    ┌─────────┐
│ Client  │                                    │ Server  │
└────┬────┘                                    └────┬────┘
     │                                              │
     │  POST /api/auth/login                        │
     │  { email, password }                         │
     │ ────────────────────────────────────────────▶│
     │                                              │
     │                                              │ 1. Find user by email
     │                                              │ 2. Verify password matches hash
     │                                              │ 3. Generate JWT token
     │                                              │
     │  { token, email, name }                      │
     │ ◀────────────────────────────────────────────│
     │                                              │
```

### Accessing Protected Resources

```
┌─────────┐                                    ┌─────────┐
│ Client  │                                    │ Server  │
└────┬────┘                                    └────┬────┘
     │                                              │
     │  GET /api/memories                           │
     │  Header: Authorization: Bearer <token>       │
     │ ────────────────────────────────────────────▶│
     │                                              │
     │                         ┌────────────────────┤
     │                         │ JwtAuthFilter:     │
     │                         │ 1. Extract token   │
     │                         │ 2. Validate token  │
     │                         │ 3. Set user in     │
     │                         │    SecurityContext │
     │                         └────────────────────┤
     │                                              │
     │                         ┌────────────────────┤
     │                         │ SecurityConfig:    │
     │                         │ Check if user is   │
     │                         │ authenticated      │
     │                         └────────────────────┤
     │                                              │
     │  [ list of memories ]                        │
     │ ◀────────────────────────────────────────────│
     │                                              │
```

---

## The Classes and Their Roles

### 1. User Entity (`model/User.java`)

**Purpose:** Represents a user account in the database.

```java
@Entity
@Table(name = "users")
public class User {
    private Long id;
    private String email;      // Used as username
    private String password;   // Stored as BCrypt hash
    private String name;
    private LocalDateTime createdAt;
}
```

**Key Points:**
- Password is NEVER stored as plain text
- Email must be unique (used for login)
- `@PrePersist` automatically sets `createdAt`

---

### 2. UserRepository (`repository/UserRepository.java`)

**Purpose:** Database access for User entities.

```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
```

**Key Points:**
- Spring Data JPA auto-implements these methods
- `findByEmail` - Used during login
- `existsByEmail` - Used during registration to prevent duplicates

---

### 3. DTOs (Data Transfer Objects)

**Purpose:** Define the shape of data sent to/from the API.

| DTO | Used For | Fields |
|-----|----------|--------|
| `RegisterRequest` | Registration input | email, password, name |
| `LoginRequest` | Login input | email, password |
| `AuthResponse` | Auth response | token, email, name |

**Why DTOs?**
- Don't expose internal entity structure
- Control exactly what data is accepted/returned
- Separate API contract from database schema

---

### 4. JwtService (`service/JwtService.java`)

**Purpose:** Create and validate JWT tokens.

```java
@Service
public class JwtService {
    String generateToken(String email);      // Create a new token
    String extractEmail(String token);       // Read email from token
    boolean isTokenValid(String token, String email);  // Verify token
}
```

**Key Points:**
- Uses a secret key (from application.yaml) to sign tokens
- Tokens expire after a configured time (24 hours)
- If token is tampered with, signature verification fails

**JWT Structure:**
```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huQGVtYWlsLmNvbSJ9.signature
│                      │                                  │
│                      │                                  └── Signature
│                      └── Payload (email, expiration, etc.)
└── Header (algorithm)
```

---

### 5. AuthService (`service/AuthService.java`)

**Purpose:** Handle registration and login business logic.

```java
@Service
public class AuthService {
    AuthResponse register(RegisterRequest request);  // Create account
    AuthResponse login(LoginRequest request);        // Authenticate
}
```

**Registration Steps:**
1. Check if email already exists → throw error if yes
2. Create new User with hashed password
3. Save to database
4. Generate JWT token
5. Return token + user info

**Login Steps:**
1. Find user by email → throw error if not found
2. Verify password matches stored hash
3. Generate JWT token
4. Return token + user info

---

### 6. AuthController (`controller/AuthController.java`)

**Purpose:** Expose HTTP endpoints for authentication.

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @PostMapping("/register")
    ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request);

    @PostMapping("/login")
    ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request);
}
```

**Key Points:**
- Simple controller that delegates to AuthService
- Both endpoints are public (no token required)

---

### 7. JwtAuthenticationFilter (`security/JwtAuthenticationFilter.java`)

**Purpose:** Intercept every HTTP request and validate JWT tokens.

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(request, response, filterChain) {
        // 1. Get Authorization header
        // 2. Extract token (remove "Bearer " prefix)
        // 3. Validate token
        // 4. Set authentication in SecurityContext
        // 5. Continue to next filter
    }
}
```

**Key Points:**
- Runs BEFORE your controller code
- If no token or invalid token → continues anyway (might be public endpoint)
- If valid token → sets user info in `SecurityContextHolder`
- MUST call `filterChain.doFilter()` to continue the chain

**Flow:**
```
Request → JwtAuthFilter → Other Filters → Controller
                │
                └── Sets SecurityContext if token valid
```

---

### 8. CustomUserDetailsService (`service/CustomUserDetailsService.java`)

**Purpose:** Bridge between your User entity and Spring Security.

```java
@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Override
    public UserDetails loadUserByUsername(String email) {
        // 1. Find your User entity
        // 2. Convert to Spring Security's UserDetails
    }
}
```

**Why Needed?**
- Spring Security doesn't know about your User class
- This adapter converts your User → Spring's UserDetails
- Called by JwtAuthenticationFilter to load user details

---

### 9. SecurityConfig (`config/SecurityConfig.java`)

**Purpose:** Configure Spring Security rules.

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())           // No CSRF for REST API
            .sessionManagement(session -> session
                .sessionCreationPolicy(STATELESS))  // No sessions
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()  // Public
                .anyRequest().authenticated())                 // Protected
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
```

**Configuration Explained:**

| Setting | Purpose |
|---------|---------|
| `.csrf(disable)` | REST APIs use tokens, not cookies - CSRF not needed |
| `.sessionManagement(STATELESS)` | Don't create server sessions - JWT is stateless |
| `.requestMatchers("/api/auth/**").permitAll()` | Login/register don't need a token |
| `.anyRequest().authenticated()` | Everything else requires valid token |
| `.addFilterBefore(jwtFilter, ...)` | Run our filter first to extract JWT |

---

## Request Flow Diagrams

### Public Endpoint (No Token Needed)

```
POST /api/auth/login
        │
        ▼
┌───────────────────┐
│ JwtAuthFilter     │ No Authorization header?
│                   │ → Continue anyway
└─────────┬─────────┘
          │
          ▼
┌───────────────────┐
│ SecurityConfig    │ Matches /api/auth/** ?
│                   │ → permitAll() → ALLOWED
└─────────┬─────────┘
          │
          ▼
┌───────────────────┐
│ AuthController    │ Process login
└───────────────────┘
```

### Protected Endpoint (Token Required)

```
GET /api/memories
Header: Authorization: Bearer eyJ...
        │
        ▼
┌───────────────────┐
│ JwtAuthFilter     │ 1. Extract token
│                   │ 2. Validate signature
│                   │ 3. Extract email
│                   │ 4. Load UserDetails
│                   │ 5. Set in SecurityContext
└─────────┬─────────┘
          │
          ▼
┌───────────────────┐
│ SecurityConfig    │ anyRequest().authenticated()
│                   │ → Check SecurityContext
│                   │ → User is set → ALLOWED
└─────────┬─────────┘
          │
          ▼
┌───────────────────┐
│ MemoryController  │ Return memories
└───────────────────┘
```

### Protected Endpoint (No Token)

```
GET /api/memories
(No Authorization header)
        │
        ▼
┌───────────────────┐
│ JwtAuthFilter     │ No token?
│                   │ → Continue (don't set auth)
└─────────┬─────────┘
          │
          ▼
┌───────────────────┐
│ SecurityConfig    │ anyRequest().authenticated()
│                   │ → Check SecurityContext
│                   │ → Empty! → 401/403 DENIED
└───────────────────┘
```

---

## Key Concepts

### SecurityContextHolder

A thread-local storage that holds the current user's authentication info.

```java
// Set (in JwtAuthenticationFilter):
SecurityContextHolder.getContext().setAuthentication(authToken);

// Get (anywhere in your code):
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
String email = auth.getName();
```

### Password Encoding

NEVER store plain text passwords!

```java
// When saving (registration):
String hashed = passwordEncoder.encode("plaintext");
// Result: "$2a$10$N9qo8uLOickgx2ZMRZoMy..."

// When checking (login):
boolean matches = passwordEncoder.matches("plaintext", hashed);
// Returns true if password is correct
```

### Filter Chain

Requests pass through multiple filters before reaching your controller:

```
Request → CORS → CSRF → JWT → Auth → ... → Controller
                        ↑
                   Your filter
```

### Stateless vs Stateful

| Stateful (Sessions) | Stateless (JWT) |
|---------------------|-----------------|
| Server stores session | Server stores nothing |
| Session ID in cookie | Token in header |
| Server looks up session | Server verifies token |
| Hard to scale | Easy to scale |

---

## File Summary

```
src/main/java/com/moments/momentos_backend/
├── model/
│   └── User.java                    # User entity (database table)
├── repository/
│   └── UserRepository.java          # Database queries
├── dto/
│   ├── RegisterRequest.java         # Registration input
│   ├── LoginRequest.java            # Login input
│   └── AuthResponse.java            # Auth response (with token)
├── service/
│   ├── JwtService.java              # JWT creation/validation
│   ├── AuthService.java             # Registration/login logic
│   └── CustomUserDetailsService.java # Spring Security adapter
├── controller/
│   └── AuthController.java          # /api/auth/* endpoints
├── security/
│   └── JwtAuthenticationFilter.java # Token validation filter
└── config/
    └── SecurityConfig.java          # Security rules
```

---

## Common Issues

| Problem | Cause | Solution |
|---------|-------|----------|
| 401 on all requests | Token not sent or invalid | Check Authorization header format |
| 403 Forbidden | Authenticated but not authorized | Check endpoint permissions |
| Token expired | JWT past expiration time | Login again to get new token |
| "User not found" on login | Email doesn't exist | Register first |
| Password doesn't match | Wrong password or encoding issue | Verify password, check BCrypt |

---

## Testing Checklist

1. ✅ Register new user → Returns token
2. ✅ Register duplicate email → Returns error
3. ✅ Login with correct credentials → Returns token
4. ✅ Login with wrong password → Returns error
5. ✅ Access protected endpoint without token → 401/403
6. ✅ Access protected endpoint with valid token → 200
7. ✅ Access protected endpoint with expired token → 401/403
