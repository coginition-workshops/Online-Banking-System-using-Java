# Module Design Specification
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides detailed module design specifications for the modernized Online Banking System. It defines module boundaries, interfaces, dependencies, and implementation guidelines for each functional module. The design follows Domain-Driven Design (DDD) principles with clear separation of concerns.

---

## 1. Module Overview

### 1.1 Module Architecture

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE ARCHITECTURE                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Package Structure:
    ──────────────────
    
    com.banking.online
    ├── common                    # Shared utilities and cross-cutting concerns
    │   ├── config               # Application configuration
    │   ├── exception            # Global exception handling
    │   ├── security             # Security utilities
    │   ├── util                 # Common utilities
    │   └── validation           # Custom validators
    │
    ├── auth                      # Authentication & Authorization Module
    │   ├── controller           # Auth REST endpoints
    │   ├── service              # Auth business logic
    │   ├── repository           # Auth data access
    │   ├── dto                  # Auth DTOs
    │   └── entity               # Auth entities (if separate)
    │
    ├── user                      # User Management Module
    │   ├── controller           # User REST endpoints
    │   ├── service              # User business logic
    │   ├── repository           # User data access
    │   ├── dto                  # User DTOs
    │   └── entity               # User entity
    │
    ├── account                   # Account Management Module
    │   ├── controller           # Account REST endpoints
    │   ├── service              # Account business logic
    │   ├── repository           # Account data access
    │   ├── dto                  # Account DTOs
    │   ├── entity               # Account entities
    │   └── event                # Account domain events
    │
    ├── transaction               # Transaction Processing Module
    │   ├── controller           # Transaction REST endpoints
    │   ├── service              # Transaction business logic
    │   ├── repository           # Transaction data access
    │   ├── dto                  # Transaction DTOs
    │   ├── entity               # Transaction entity
    │   └── event                # Transaction domain events
    │
    ├── notification              # Notification Module
    │   ├── service              # Notification services
    │   ├── template             # Email/SMS templates
    │   └── event                # Notification events
    │
    └── audit                     # Audit & Logging Module
        ├── service              # Audit services
        ├── repository           # Audit data access
        └── entity               # Audit entities
```

### 1.2 Module Dependency Graph

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE DEPENDENCY GRAPH                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

                              ┌─────────────────┐
                              │     common      │
                              │  (foundation)   │
                              └────────┬────────┘
                                       │
              ┌────────────────────────┼────────────────────────┐
              │                        │                        │
              ▼                        ▼                        ▼
    ┌─────────────────┐      ┌─────────────────┐      ┌─────────────────┐
    │      auth       │      │      user       │      │     audit       │
    │ (authentication)│      │  (user mgmt)    │      │   (logging)     │
    └────────┬────────┘      └────────┬────────┘      └────────┬────────┘
             │                        │                        │
             └────────────────────────┼────────────────────────┘
                                      │
                                      ▼
                            ┌─────────────────┐
                            │    account      │
                            │ (account mgmt)  │
                            └────────┬────────┘
                                     │
                                     ▼
                            ┌─────────────────┐
                            │  transaction    │
                            │ (txn processing)│
                            └────────┬────────┘
                                     │
                                     ▼
                            ┌─────────────────┐
                            │  notification   │
                            │  (alerts/email) │
                            └─────────────────┘
    
    
    Dependency Rules:
    ─────────────────
    
    1. common → No dependencies (foundation layer)
    2. auth → common
    3. user → common, auth
    4. audit → common (cross-cutting)
    5. account → common, user, audit
    6. transaction → common, account, audit, notification
    7. notification → common (event-driven, no direct dependencies)
    
    
    Circular Dependency Prevention:
    ───────────────────────────────
    
    - Use interfaces for cross-module communication
    - Use events for loose coupling
    - Dependency injection for runtime binding
```

---

## 2. Common Module

### 2.1 Module Specification

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    COMMON MODULE                                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Module ID: M-COMMON
    Package: com.banking.online.common
    
    Purpose:
    ────────
    Provides shared utilities, configurations, and cross-cutting concerns
    used by all other modules.
    
    
    Sub-packages:
    ─────────────
    
    config/
    ├── ApplicationConfig.java       # Main application configuration
    ├── WebConfig.java               # Web MVC configuration
    ├── CacheConfig.java             # Caching configuration
    ├── AsyncConfig.java             # Async processing configuration
    └── OpenApiConfig.java           # Swagger/OpenAPI configuration
    
    exception/
    ├── GlobalExceptionHandler.java  # @ControllerAdvice for exceptions
    ├── BusinessException.java       # Base business exception
    ├── ResourceNotFoundException.java
    ├── ValidationException.java
    ├── AuthenticationException.java
    └── InsufficientFundsException.java
    
    security/
    ├── JwtTokenProvider.java        # JWT token generation/validation
    ├── JwtAuthenticationFilter.java # JWT filter
    ├── SecurityUtils.java           # Security utilities
    └── PasswordUtils.java           # Password hashing utilities
    
    util/
    ├── DateTimeUtils.java           # Date/time utilities
    ├── StringUtils.java             # String utilities
    ├── MoneyUtils.java              # Money/currency utilities
    └── AccountNumberGenerator.java  # Account number generation
    
    validation/
    ├── ValidAccountNumber.java      # Custom annotation
    ├── AccountNumberValidator.java  # Custom validator
    ├── ValidMoney.java              # Money validation annotation
    └── MoneyValidator.java          # Money validator
    
    dto/
    ├── ApiResponse.java             # Standard API response wrapper
    ├── PagedResponse.java           # Paginated response wrapper
    └── ErrorResponse.java           # Error response structure
```

### 2.2 Key Components

```java
// ApiResponse.java - Standard response wrapper
public record ApiResponse<T>(
    String status,
    T data,
    Meta meta
) {
    public record Meta(
        Instant timestamp,
        String requestId
    ) {}
    
    public static <T> ApiResponse<T> success(T data, String requestId) {
        return new ApiResponse<>("success", data, 
            new Meta(Instant.now(), requestId));
    }
    
    public static <T> ApiResponse<T> error(T data, String requestId) {
        return new ApiResponse<>("error", data, 
            new Meta(Instant.now(), requestId));
    }
}

// GlobalExceptionHandler.java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex, 
            HttpServletRequest request) {
        log.warn("Resource not found: {}", ex.getMessage());
        return ApiResponse.error(
            new ErrorResponse("RESOURCE_NOT_FOUND", ex.getMessage(), null),
            getRequestId(request)
        );
    }
    
    @ExceptionHandler(InsufficientFundsException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ApiResponse<ErrorResponse> handleInsufficientFunds(
            InsufficientFundsException ex,
            HttpServletRequest request) {
        log.warn("Insufficient funds: {}", ex.getMessage());
        return ApiResponse.error(
            new ErrorResponse("INSUFFICIENT_FUNDS", ex.getMessage(), 
                Map.of("availableBalance", ex.getAvailableBalance(),
                       "requestedAmount", ex.getRequestedAmount())),
            getRequestId(request)
        );
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        Map<String, String> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.toMap(
                FieldError::getField,
                FieldError::getDefaultMessage,
                (a, b) -> a
            ));
        return ApiResponse.error(
            new ErrorResponse("VALIDATION_ERROR", "Validation failed", errors),
            getRequestId(request)
        );
    }
}

// JwtTokenProvider.java
@Component
@Slf4j
public class JwtTokenProvider {
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private long jwtExpiration;
    
    private SecretKey key;
    
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }
    
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .toList());
        
        return Jwts.builder()
            .setClaims(claims)
            .setSubject(userDetails.getUsername())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
            .signWith(key, SignatureAlgorithm.HS256)
            .compact();
    }
    
    public String getUsernameFromToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getSubject();
    }
    
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
}
```

---

## 3. Authentication Module

### 3.1 Module Specification

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    AUTHENTICATION MODULE                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Module ID: M-AUTH
    Package: com.banking.online.auth
    
    Purpose:
    ────────
    Handles user authentication, token management, and session handling.
    
    
    Dependencies:
    ─────────────
    - common (utilities, security)
    - user (user lookup)
    
    
    Interfaces Provided:
    ────────────────────
    - AuthenticationService: Login, logout, token refresh
    - TokenService: Token generation and validation
    
    
    REST Endpoints:
    ───────────────
    POST /api/v1/auth/login
    POST /api/v1/auth/logout
    POST /api/v1/auth/register
    POST /api/v1/auth/refresh
    POST /api/v1/auth/password/reset
    PUT  /api/v1/auth/password
    
    
    Package Structure:
    ──────────────────
    
    auth/
    ├── controller/
    │   └── AuthController.java
    ├── service/
    │   ├── AuthenticationService.java
    │   ├── AuthenticationServiceImpl.java
    │   ├── TokenService.java
    │   └── TokenServiceImpl.java
    ├── dto/
    │   ├── LoginRequest.java
    │   ├── LoginResponse.java
    │   ├── RegisterRequest.java
    │   ├── RefreshTokenRequest.java
    │   ├── PasswordResetRequest.java
    │   └── ChangePasswordRequest.java
    └── event/
        ├── LoginSuccessEvent.java
        ├── LoginFailureEvent.java
        └── PasswordChangedEvent.java
```

### 3.2 Key Components

```java
// AuthController.java
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {
    
    private final AuthenticationService authService;
    
    @PostMapping("/login")
    @Operation(summary = "User login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response, 
            getRequestId(httpRequest)));
    }
    
    @PostMapping("/register")
    @Operation(summary = "User registration")
    public ResponseEntity<ApiResponse<UserDto>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {
        UserDto user = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(user, getRequestId(httpRequest)));
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest) {
        LoginResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success(response, 
            getRequestId(httpRequest)));
    }
    
    @PostMapping("/logout")
    @Operation(summary = "User logout")
    public ResponseEntity<Void> logout(
            @RequestHeader("Authorization") String token) {
        authService.logout(token);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/password")
    @Operation(summary = "Change password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        authService.changePassword(userDetails.getUsername(), request);
        return ResponseEntity.noContent().build();
    }
}

// AuthenticationService.java
public interface AuthenticationService {
    LoginResponse login(LoginRequest request);
    UserDto register(RegisterRequest request);
    LoginResponse refreshToken(RefreshTokenRequest request);
    void logout(String token);
    void changePassword(String username, ChangePasswordRequest request);
}

// AuthenticationServiceImpl.java
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {
    
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;
    
    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.username(), 
                    request.password()
                )
            );
            
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String accessToken = tokenService.generateAccessToken(userDetails);
            String refreshToken = tokenService.generateRefreshToken(userDetails);
            
            userService.updateLastLogin(request.username());
            eventPublisher.publishEvent(new LoginSuccessEvent(request.username()));
            
            log.info("User {} logged in successfully", request.username());
            
            return new LoginResponse(
                accessToken,
                refreshToken,
                tokenService.getAccessTokenExpiration(),
                "Bearer"
            );
        } catch (AuthenticationException e) {
            eventPublisher.publishEvent(
                new LoginFailureEvent(request.username(), e.getMessage()));
            log.warn("Login failed for user {}: {}", request.username(), e.getMessage());
            throw new BadCredentialsException("Invalid username or password");
        }
    }
    
    @Override
    @Transactional
    public UserDto register(RegisterRequest request) {
        if (userService.existsByUsername(request.username())) {
            throw new BusinessException("Username already exists");
        }
        if (userService.existsByEmail(request.email())) {
            throw new BusinessException("Email already exists");
        }
        
        User user = User.builder()
            .username(request.username())
            .passwordHash(passwordEncoder.encode(request.password()))
            .email(request.email())
            .fullName(request.fullName())
            .status(UserStatus.PENDING_VERIFICATION)
            .build();
        
        User savedUser = userService.save(user);
        log.info("New user registered: {}", savedUser.getUsername());
        
        return UserMapper.toDto(savedUser);
    }
    
    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        if (!tokenService.validateRefreshToken(request.refreshToken())) {
            throw new AuthenticationException("Invalid refresh token");
        }
        
        String username = tokenService.getUsernameFromToken(request.refreshToken());
        UserDetails userDetails = userService.loadUserByUsername(username);
        
        String newAccessToken = tokenService.generateAccessToken(userDetails);
        String newRefreshToken = tokenService.generateRefreshToken(userDetails);
        
        tokenService.invalidateRefreshToken(request.refreshToken());
        
        return new LoginResponse(
            newAccessToken,
            newRefreshToken,
            tokenService.getAccessTokenExpiration(),
            "Bearer"
        );
    }
    
    @Override
    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Current password is incorrect");
        }
        
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userService.save(user);
        
        eventPublisher.publishEvent(new PasswordChangedEvent(username));
        log.info("Password changed for user {}", username);
    }
}

// DTOs
public record LoginRequest(
    @NotBlank(message = "Username is required")
    String username,
    
    @NotBlank(message = "Password is required")
    String password
) {}

public record LoginResponse(
    String accessToken,
    String refreshToken,
    long expiresIn,
    String tokenType
) {}

public record RegisterRequest(
    @NotBlank @Size(min = 3, max = 50)
    String username,
    
    @NotBlank @Size(min = 8, max = 100)
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
             message = "Password must contain uppercase, lowercase, digit, and special character")
    String password,
    
    @NotBlank @Email
    String email,
    
    @NotBlank @Size(min = 2, max = 100)
    String fullName
) {}
```

---

## 4. User Module

### 4.1 Module Specification

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    USER MODULE                                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Module ID: M-USER
    Package: com.banking.online.user
    
    Purpose:
    ────────
    Manages user profiles, preferences, and user-related operations.
    
    
    Dependencies:
    ─────────────
    - common (utilities)
    - auth (authentication context)
    
    
    Interfaces Provided:
    ────────────────────
    - UserService: User CRUD operations
    - UserDetailsService: Spring Security integration
    
    
    REST Endpoints:
    ───────────────
    GET    /api/v1/users/me
    PUT    /api/v1/users/me
    GET    /api/v1/users/{id}        (admin)
    GET    /api/v1/users             (admin)
    PUT    /api/v1/users/{id}/status (admin)
    
    
    Package Structure:
    ──────────────────
    
    user/
    ├── controller/
    │   └── UserController.java
    ├── service/
    │   ├── UserService.java
    │   └── UserServiceImpl.java
    ├── repository/
    │   └── UserRepository.java
    ├── dto/
    │   ├── UserDto.java
    │   ├── UserProfileDto.java
    │   ├── UpdateProfileRequest.java
    │   └── UserSearchCriteria.java
    ├── entity/
    │   └── User.java
    └── mapper/
        └── UserMapper.java
```

### 4.2 Key Components

```java
// User.java - Entity
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(unique = true, nullable = false, length = 50)
    private String username;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.ACTIVE;
    
    @Column(name = "failed_login_count")
    private int failedLoginCount = 0;
    
    @Column(name = "last_login_at")
    private Instant lastLoginAt;
    
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Account> accounts = new ArrayList<>();
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    private Set<Role> roles = new HashSet<>();
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
    
    // UserDetails implementation
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
            .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
            .collect(Collectors.toSet());
    }
    
    @Override
    public String getPassword() {
        return passwordHash;
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return status != UserStatus.LOCKED;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return status == UserStatus.ACTIVE;
    }
}

// UserRepository.java
@Repository
public interface UserRepository extends JpaRepository<User, UUID>, 
                                        JpaSpecificationExecutor<User> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT u FROM User u WHERE u.status = :status")
    Page<User> findByStatus(@Param("status") UserStatus status, Pageable pageable);
    
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :timestamp WHERE u.username = :username")
    void updateLastLogin(@Param("username") String username, 
                         @Param("timestamp") Instant timestamp);
    
    @Modifying
    @Query("UPDATE User u SET u.failedLoginCount = u.failedLoginCount + 1 " +
           "WHERE u.username = :username")
    void incrementFailedLoginCount(@Param("username") String username);
    
    @Modifying
    @Query("UPDATE User u SET u.failedLoginCount = 0 WHERE u.username = :username")
    void resetFailedLoginCount(@Param("username") String username);
}

// UserService.java
public interface UserService extends UserDetailsService {
    
    Optional<User> findById(UUID id);
    
    Optional<User> findByUsername(String username);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    User save(User user);
    
    void updateLastLogin(String username);
    
    UserDto getCurrentUser();
    
    UserDto updateProfile(UpdateProfileRequest request);
    
    Page<UserDto> searchUsers(UserSearchCriteria criteria, Pageable pageable);
    
    void updateUserStatus(UUID userId, UserStatus status);
}

// UserServiceImpl.java
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException(
                "User not found: " + username));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    @Override
    @Transactional
    public void updateLastLogin(String username) {
        userRepository.updateLastLogin(username, Instant.now());
        userRepository.resetFailedLoginCount(username);
    }
    
    @Override
    @Transactional(readOnly = true)
    public UserDto getCurrentUser() {
        String username = SecurityContextHolder.getContext()
            .getAuthentication().getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return UserMapper.toDto(user);
    }
    
    @Override
    @Transactional
    public UserDto updateProfile(UpdateProfileRequest request) {
        String username = SecurityContextHolder.getContext()
            .getAuthentication().getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (request.email() != null && !request.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.email())) {
                throw new BusinessException("Email already in use");
            }
            user.setEmail(request.email());
        }
        
        if (request.fullName() != null) {
            user.setFullName(request.fullName());
        }
        
        User savedUser = userRepository.save(user);
        log.info("Profile updated for user {}", username);
        return UserMapper.toDto(savedUser);
    }
    
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void updateUserStatus(UUID userId, UserStatus status) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setStatus(status);
        userRepository.save(user);
        log.info("User {} status updated to {}", user.getUsername(), status);
    }
}

// UserController.java
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management endpoints")
public class UserController {
    
    private final UserService userService;
    
    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(
            HttpServletRequest request) {
        UserDto user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(user, getRequestId(request)));
    }
    
    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<ApiResponse<UserDto>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            HttpServletRequest httpRequest) {
        UserDto user = userService.updateProfile(request);
        return ResponseEntity.ok(ApiResponse.success(user, getRequestId(httpRequest)));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user by ID (admin only)")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(
            @PathVariable UUID id,
            HttpServletRequest request) {
        UserDto user = userService.findById(id)
            .map(UserMapper::toDto)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(ApiResponse.success(user, getRequestId(request)));
    }
    
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update user status (admin only)")
    public ResponseEntity<Void> updateUserStatus(
            @PathVariable UUID id,
            @RequestParam UserStatus status) {
        userService.updateUserStatus(id, status);
        return ResponseEntity.noContent().build();
    }
}
```

---

## 5. Account Module

### 5.1 Module Specification

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    ACCOUNT MODULE                                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Module ID: M-ACCOUNT
    Package: com.banking.online.account
    
    Purpose:
    ────────
    Manages bank accounts including creation, balance inquiries, and account operations.
    
    
    Dependencies:
    ─────────────
    - common (utilities)
    - user (account ownership)
    - audit (account activity logging)
    
    
    Interfaces Provided:
    ────────────────────
    - AccountService: Account CRUD and balance operations
    - AccountNumberService: Account number generation
    
    
    REST Endpoints:
    ───────────────
    GET    /api/v1/accounts
    GET    /api/v1/accounts/{id}
    POST   /api/v1/accounts
    PUT    /api/v1/accounts/{id}
    DELETE /api/v1/accounts/{id}
    GET    /api/v1/accounts/{id}/balance
    
    
    Package Structure:
    ──────────────────
    
    account/
    ├── controller/
    │   └── AccountController.java
    ├── service/
    │   ├── AccountService.java
    │   ├── AccountServiceImpl.java
    │   └── AccountNumberService.java
    ├── repository/
    │   ├── AccountRepository.java
    │   └── AccountSpecifications.java
    ├── dto/
    │   ├── AccountDto.java
    │   ├── AccountSummaryDto.java
    │   ├── CreateAccountRequest.java
    │   ├── UpdateAccountRequest.java
    │   └── BalanceResponse.java
    ├── entity/
    │   ├── Account.java
    │   ├── CheckingAccount.java
    │   └── SavingsAccount.java
    ├── mapper/
    │   └── AccountMapper.java
    └── event/
        ├── AccountCreatedEvent.java
        ├── AccountClosedEvent.java
        └── BalanceChangedEvent.java
```

### 5.2 Key Components

```java
// Account.java - Abstract Entity
@Entity
@Table(name = "accounts")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "account_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
public abstract class Account {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "account_number", unique = true, nullable = false, length = 20)
    private String accountNumber;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency = Currency.USD;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status = AccountStatus.ACTIVE;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;
    
    @OneToMany(mappedBy = "fromAccount", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Transaction> outgoingTransactions = new ArrayList<>();
    
    @OneToMany(mappedBy = "toAccount", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Transaction> incomingTransactions = new ArrayList<>();
    
    @Version
    private Long version;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
    
    // Abstract methods
    public abstract AccountType getAccountType();
    public abstract boolean canWithdraw(BigDecimal amount);
    public abstract BigDecimal getAvailableBalance();
    
    // Common methods
    public void credit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.balance = this.balance.add(amount);
    }
    
    public void debit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (!canWithdraw(amount)) {
            throw new InsufficientFundsException(
                "Insufficient funds", getAvailableBalance(), amount);
        }
        this.balance = this.balance.subtract(amount);
    }
}

// CheckingAccount.java
@Entity
@DiscriminatorValue("CHECKING")
@Getter
@Setter
public class CheckingAccount extends Account {
    
    @Column(name = "overdraft_limit", precision = 19, scale = 4)
    private BigDecimal overdraftLimit = BigDecimal.ZERO;
    
    @Override
    public AccountType getAccountType() {
        return AccountType.CHECKING;
    }
    
    @Override
    public boolean canWithdraw(BigDecimal amount) {
        return getBalance().add(overdraftLimit).compareTo(amount) >= 0;
    }
    
    @Override
    public BigDecimal getAvailableBalance() {
        return getBalance().add(overdraftLimit);
    }
}

// SavingsAccount.java
@Entity
@DiscriminatorValue("SAVINGS")
@Getter
@Setter
public class SavingsAccount extends Account {
    
    @Column(name = "interest_rate", precision = 5, scale = 4)
    private BigDecimal interestRate = new BigDecimal("0.0250");
    
    @Column(name = "minimum_balance", precision = 19, scale = 4)
    private BigDecimal minimumBalance = new BigDecimal("100.00");
    
    @Override
    public AccountType getAccountType() {
        return AccountType.SAVINGS;
    }
    
    @Override
    public boolean canWithdraw(BigDecimal amount) {
        return getBalance().subtract(amount).compareTo(minimumBalance) >= 0;
    }
    
    @Override
    public BigDecimal getAvailableBalance() {
        return getBalance().subtract(minimumBalance).max(BigDecimal.ZERO);
    }
    
    public BigDecimal calculateMonthlyInterest() {
        return getBalance()
            .multiply(interestRate)
            .divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
    }
}

// AccountService.java
public interface AccountService {
    
    List<AccountDto> getAccountsForCurrentUser();
    
    AccountDto getAccountById(UUID accountId);
    
    AccountDto createAccount(CreateAccountRequest request);
    
    AccountDto updateAccount(UUID accountId, UpdateAccountRequest request);
    
    void closeAccount(UUID accountId);
    
    BalanceResponse getBalance(UUID accountId);
    
    Account getAccountEntity(UUID accountId);
    
    void updateBalance(UUID accountId, BigDecimal newBalance);
}

// AccountServiceImpl.java
@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {
    
    private final AccountRepository accountRepository;
    private final UserService userService;
    private final AccountNumberService accountNumberService;
    private final ApplicationEventPublisher eventPublisher;
    
    @Override
    @Transactional(readOnly = true)
    public List<AccountDto> getAccountsForCurrentUser() {
        String username = SecurityContextHolder.getContext()
            .getAuthentication().getName();
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return accountRepository.findByOwnerIdAndStatus(user.getId(), AccountStatus.ACTIVE)
            .stream()
            .map(AccountMapper::toDto)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public AccountDto getAccountById(UUID accountId) {
        Account account = getAccountEntity(accountId);
        validateAccountOwnership(account);
        return AccountMapper.toDto(account);
    }
    
    @Override
    @Transactional
    public AccountDto createAccount(CreateAccountRequest request) {
        String username = SecurityContextHolder.getContext()
            .getAuthentication().getName();
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Account account = switch (request.accountType()) {
            case CHECKING -> {
                CheckingAccount checking = new CheckingAccount();
                checking.setOverdraftLimit(
                    request.overdraftLimit() != null ? 
                    request.overdraftLimit() : BigDecimal.ZERO);
                yield checking;
            }
            case SAVINGS -> {
                SavingsAccount savings = new SavingsAccount();
                savings.setInterestRate(
                    request.interestRate() != null ? 
                    request.interestRate() : new BigDecimal("0.0250"));
                savings.setMinimumBalance(
                    request.minimumBalance() != null ? 
                    request.minimumBalance() : new BigDecimal("100.00"));
                yield savings;
            }
        };
        
        account.setAccountNumber(accountNumberService.generateAccountNumber());
        account.setOwner(user);
        account.setCurrency(request.currency() != null ? request.currency() : Currency.USD);
        
        if (request.initialDeposit() != null && 
            request.initialDeposit().compareTo(BigDecimal.ZERO) > 0) {
            account.credit(request.initialDeposit());
        }
        
        Account savedAccount = accountRepository.save(account);
        
        eventPublisher.publishEvent(new AccountCreatedEvent(
            savedAccount.getId(), 
            savedAccount.getAccountNumber(),
            savedAccount.getAccountType(),
            user.getUsername()
        ));
        
        log.info("Account {} created for user {}", 
            savedAccount.getAccountNumber(), username);
        
        return AccountMapper.toDto(savedAccount);
    }
    
    @Override
    @Transactional
    public void closeAccount(UUID accountId) {
        Account account = getAccountEntity(accountId);
        validateAccountOwnership(account);
        
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessException(
                "Account must have zero balance before closing");
        }
        
        account.setStatus(AccountStatus.CLOSED);
        accountRepository.save(account);
        
        eventPublisher.publishEvent(new AccountClosedEvent(
            account.getId(),
            account.getAccountNumber(),
            account.getOwner().getUsername()
        ));
        
        log.info("Account {} closed", account.getAccountNumber());
    }
    
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "balances", key = "#accountId")
    public BalanceResponse getBalance(UUID accountId) {
        Account account = getAccountEntity(accountId);
        validateAccountOwnership(account);
        
        return new BalanceResponse(
            account.getAccountNumber(),
            account.getBalance(),
            account.getAvailableBalance(),
            account.getCurrency(),
            Instant.now()
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public Account getAccountEntity(UUID accountId) {
        return accountRepository.findById(accountId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Account not found: " + accountId));
    }
    
    private void validateAccountOwnership(Account account) {
        String username = SecurityContextHolder.getContext()
            .getAuthentication().getName();
        if (!account.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Access denied to account");
        }
    }
}

// AccountController.java
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts", description = "Account management endpoints")
public class AccountController {
    
    private final AccountService accountService;
    
    @GetMapping
    @Operation(summary = "List user accounts")
    public ResponseEntity<ApiResponse<List<AccountDto>>> getAccounts(
            HttpServletRequest request) {
        List<AccountDto> accounts = accountService.getAccountsForCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(accounts, getRequestId(request)));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID")
    public ResponseEntity<ApiResponse<AccountDto>> getAccount(
            @PathVariable UUID id,
            HttpServletRequest request) {
        AccountDto account = accountService.getAccountById(id);
        return ResponseEntity.ok(ApiResponse.success(account, getRequestId(request)));
    }
    
    @PostMapping
    @Operation(summary = "Create new account")
    public ResponseEntity<ApiResponse<AccountDto>> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            HttpServletRequest httpRequest) {
        AccountDto account = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(account, getRequestId(httpRequest)));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Close account")
    public ResponseEntity<Void> closeAccount(@PathVariable UUID id) {
        accountService.closeAccount(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{id}/balance")
    @Operation(summary = "Get account balance")
    public ResponseEntity<ApiResponse<BalanceResponse>> getBalance(
            @PathVariable UUID id,
            HttpServletRequest request) {
        BalanceResponse balance = accountService.getBalance(id);
        return ResponseEntity.ok(ApiResponse.success(balance, getRequestId(request)));
    }
}

// DTOs
public record CreateAccountRequest(
    @NotNull(message = "Account type is required")
    AccountType accountType,
    
    Currency currency,
    
    @PositiveOrZero(message = "Initial deposit must be non-negative")
    BigDecimal initialDeposit,
    
    @PositiveOrZero(message = "Overdraft limit must be non-negative")
    BigDecimal overdraftLimit,
    
    @DecimalMin(value = "0.0001", message = "Interest rate must be positive")
    @DecimalMax(value = "1.0000", message = "Interest rate must be <= 100%")
    BigDecimal interestRate,
    
    @PositiveOrZero(message = "Minimum balance must be non-negative")
    BigDecimal minimumBalance
) {}

public record BalanceResponse(
    String accountNumber,
    BigDecimal currentBalance,
    BigDecimal availableBalance,
    Currency currency,
    Instant asOf
) {}
```

---

## 6. Transaction Module

### 6.1 Module Specification

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TRANSACTION MODULE                                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Module ID: M-TRANSACTION
    Package: com.banking.online.transaction
    
    Purpose:
    ────────
    Handles all financial transactions including deposits, withdrawals, and transfers.
    
    
    Dependencies:
    ─────────────
    - common (utilities)
    - account (balance operations)
    - audit (transaction logging)
    - notification (transaction alerts)
    
    
    Interfaces Provided:
    ────────────────────
    - TransactionService: Transaction processing
    - TransactionQueryService: Transaction history queries
    
    
    REST Endpoints:
    ───────────────
    GET    /api/v1/transactions
    GET    /api/v1/transactions/{id}
    POST   /api/v1/transactions/deposit
    POST   /api/v1/transactions/withdraw
    POST   /api/v1/transactions/transfer
    GET    /api/v1/accounts/{id}/transactions
    
    
    Package Structure:
    ──────────────────
    
    transaction/
    ├── controller/
    │   └── TransactionController.java
    ├── service/
    │   ├── TransactionService.java
    │   ├── TransactionServiceImpl.java
    │   ├── TransactionQueryService.java
    │   └── TransactionNumberGenerator.java
    ├── repository/
    │   ├── TransactionRepository.java
    │   └── TransactionSpecifications.java
    ├── dto/
    │   ├── TransactionDto.java
    │   ├── DepositRequest.java
    │   ├── WithdrawRequest.java
    │   ├── TransferRequest.java
    │   └── TransactionSearchCriteria.java
    ├── entity/
    │   └── Transaction.java
    ├── mapper/
    │   └── TransactionMapper.java
    └── event/
        ├── TransactionCompletedEvent.java
        └── TransactionFailedEvent.java
```

### 6.2 Key Components

```java
// Transaction.java - Entity
@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "transaction_number", unique = true, nullable = false, length = 30)
    private String transactionNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency = Currency.USD;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private Account toAccount;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status = TransactionStatus.PENDING;
    
    @Column(nullable = false)
    private Instant timestamp;
    
    @Column(length = 500)
    private String description;
    
    @Column(name = "reference_number", length = 100)
    private String referenceNumber;
    
    @Column(name = "balance_after_from", precision = 19, scale = 4)
    private BigDecimal balanceAfterFrom;
    
    @Column(name = "balance_after_to", precision = 19, scale = 4)
    private BigDecimal balanceAfterTo;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
    
    @PrePersist
    public void prePersist() {
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }
}

// TransactionService.java
public interface TransactionService {
    
    TransactionDto deposit(DepositRequest request);
    
    TransactionDto withdraw(WithdrawRequest request);
    
    TransactionDto transfer(TransferRequest request);
    
    TransactionDto getTransaction(UUID transactionId);
    
    Page<TransactionDto> getTransactions(TransactionSearchCriteria criteria, 
                                          Pageable pageable);
    
    Page<TransactionDto> getAccountTransactions(UUID accountId, 
                                                 TransactionSearchCriteria criteria,
                                                 Pageable pageable);
}

// TransactionServiceImpl.java
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final TransactionNumberGenerator txnNumberGenerator;
    private final ApplicationEventPublisher eventPublisher;
    
    @Override
    @Transactional
    public TransactionDto deposit(DepositRequest request) {
        Account account = accountService.getAccountEntity(request.accountId());
        validateAccountOwnership(account);
        validateAccountActive(account);
        
        Transaction transaction = Transaction.builder()
            .transactionNumber(txnNumberGenerator.generate())
            .type(TransactionType.DEPOSIT)
            .amount(request.amount())
            .currency(account.getCurrency())
            .toAccount(account)
            .description(request.description())
            .referenceNumber(request.referenceNumber())
            .status(TransactionStatus.PENDING)
            .build();
        
        try {
            account.credit(request.amount());
            transaction.setBalanceAfterTo(account.getBalance());
            transaction.setStatus(TransactionStatus.COMPLETED);
            
            Transaction savedTxn = transactionRepository.save(transaction);
            
            eventPublisher.publishEvent(new TransactionCompletedEvent(
                savedTxn.getId(),
                savedTxn.getTransactionNumber(),
                savedTxn.getType(),
                savedTxn.getAmount(),
                account.getOwner().getUsername()
            ));
            
            log.info("Deposit {} completed: {} to account {}", 
                savedTxn.getTransactionNumber(), 
                request.amount(), 
                account.getAccountNumber());
            
            return TransactionMapper.toDto(savedTxn);
            
        } catch (Exception e) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            
            eventPublisher.publishEvent(new TransactionFailedEvent(
                transaction.getId(),
                transaction.getTransactionNumber(),
                e.getMessage()
            ));
            
            throw e;
        }
    }
    
    @Override
    @Transactional
    public TransactionDto withdraw(WithdrawRequest request) {
        Account account = accountService.getAccountEntity(request.accountId());
        validateAccountOwnership(account);
        validateAccountActive(account);
        
        Transaction transaction = Transaction.builder()
            .transactionNumber(txnNumberGenerator.generate())
            .type(TransactionType.WITHDRAWAL)
            .amount(request.amount())
            .currency(account.getCurrency())
            .fromAccount(account)
            .description(request.description())
            .referenceNumber(request.referenceNumber())
            .status(TransactionStatus.PENDING)
            .build();
        
        try {
            account.debit(request.amount()); // Throws InsufficientFundsException if needed
            transaction.setBalanceAfterFrom(account.getBalance());
            transaction.setStatus(TransactionStatus.COMPLETED);
            
            Transaction savedTxn = transactionRepository.save(transaction);
            
            eventPublisher.publishEvent(new TransactionCompletedEvent(
                savedTxn.getId(),
                savedTxn.getTransactionNumber(),
                savedTxn.getType(),
                savedTxn.getAmount(),
                account.getOwner().getUsername()
            ));
            
            log.info("Withdrawal {} completed: {} from account {}", 
                savedTxn.getTransactionNumber(), 
                request.amount(), 
                account.getAccountNumber());
            
            return TransactionMapper.toDto(savedTxn);
            
        } catch (InsufficientFundsException e) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw e;
        }
    }
    
    @Override
    @Transactional
    public TransactionDto transfer(TransferRequest request) {
        Account fromAccount = accountService.getAccountEntity(request.fromAccountId());
        Account toAccount = accountService.getAccountEntity(request.toAccountId());
        
        validateAccountOwnership(fromAccount);
        validateAccountActive(fromAccount);
        validateAccountActive(toAccount);
        
        if (fromAccount.getId().equals(toAccount.getId())) {
            throw new BusinessException("Cannot transfer to the same account");
        }
        
        Transaction transaction = Transaction.builder()
            .transactionNumber(txnNumberGenerator.generate())
            .type(TransactionType.TRANSFER)
            .amount(request.amount())
            .currency(fromAccount.getCurrency())
            .fromAccount(fromAccount)
            .toAccount(toAccount)
            .description(request.description())
            .referenceNumber(request.referenceNumber())
            .status(TransactionStatus.PENDING)
            .build();
        
        try {
            fromAccount.debit(request.amount());
            toAccount.credit(request.amount());
            
            transaction.setBalanceAfterFrom(fromAccount.getBalance());
            transaction.setBalanceAfterTo(toAccount.getBalance());
            transaction.setStatus(TransactionStatus.COMPLETED);
            
            Transaction savedTxn = transactionRepository.save(transaction);
            
            eventPublisher.publishEvent(new TransactionCompletedEvent(
                savedTxn.getId(),
                savedTxn.getTransactionNumber(),
                savedTxn.getType(),
                savedTxn.getAmount(),
                fromAccount.getOwner().getUsername()
            ));
            
            log.info("Transfer {} completed: {} from {} to {}", 
                savedTxn.getTransactionNumber(), 
                request.amount(),
                fromAccount.getAccountNumber(),
                toAccount.getAccountNumber());
            
            return TransactionMapper.toDto(savedTxn);
            
        } catch (InsufficientFundsException e) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw e;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TransactionDto> getAccountTransactions(
            UUID accountId,
            TransactionSearchCriteria criteria,
            Pageable pageable) {
        
        Account account = accountService.getAccountEntity(accountId);
        validateAccountOwnership(account);
        
        Specification<Transaction> spec = TransactionSpecifications
            .forAccount(accountId)
            .and(TransactionSpecifications.withCriteria(criteria));
        
        return transactionRepository.findAll(spec, pageable)
            .map(TransactionMapper::toDto);
    }
    
    private void validateAccountOwnership(Account account) {
        String username = SecurityContextHolder.getContext()
            .getAuthentication().getName();
        if (!account.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Access denied to account");
        }
    }
    
    private void validateAccountActive(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException("Account is not active");
        }
    }
}

// TransactionController.java
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Transaction endpoints")
public class TransactionController {
    
    private final TransactionService transactionService;
    
    @PostMapping("/deposit")
    @Operation(summary = "Make a deposit")
    public ResponseEntity<ApiResponse<TransactionDto>> deposit(
            @Valid @RequestBody DepositRequest request,
            HttpServletRequest httpRequest) {
        TransactionDto transaction = transactionService.deposit(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(transaction, getRequestId(httpRequest)));
    }
    
    @PostMapping("/withdraw")
    @Operation(summary = "Make a withdrawal")
    public ResponseEntity<ApiResponse<TransactionDto>> withdraw(
            @Valid @RequestBody WithdrawRequest request,
            HttpServletRequest httpRequest) {
        TransactionDto transaction = transactionService.withdraw(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(transaction, getRequestId(httpRequest)));
    }
    
    @PostMapping("/transfer")
    @Operation(summary = "Make a transfer")
    public ResponseEntity<ApiResponse<TransactionDto>> transfer(
            @Valid @RequestBody TransferRequest request,
            HttpServletRequest httpRequest) {
        TransactionDto transaction = transactionService.transfer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(transaction, getRequestId(httpRequest)));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID")
    public ResponseEntity<ApiResponse<TransactionDto>> getTransaction(
            @PathVariable UUID id,
            HttpServletRequest request) {
        TransactionDto transaction = transactionService.getTransaction(id);
        return ResponseEntity.ok(ApiResponse.success(transaction, getRequestId(request)));
    }
    
    @GetMapping
    @Operation(summary = "Search transactions")
    public ResponseEntity<PagedResponse<TransactionDto>> getTransactions(
            @Valid TransactionSearchCriteria criteria,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) 
            Pageable pageable,
            HttpServletRequest request) {
        Page<TransactionDto> page = transactionService.getTransactions(criteria, pageable);
        return ResponseEntity.ok(PagedResponse.from(page, getRequestId(request)));
    }
}

// DTOs
public record DepositRequest(
    @NotNull(message = "Account ID is required")
    UUID accountId,
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Digits(integer = 15, fraction = 4, message = "Invalid amount format")
    BigDecimal amount,
    
    @Size(max = 500, message = "Description too long")
    String description,
    
    @Size(max = 100, message = "Reference number too long")
    String referenceNumber
) {}

public record WithdrawRequest(
    @NotNull(message = "Account ID is required")
    UUID accountId,
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Digits(integer = 15, fraction = 4, message = "Invalid amount format")
    BigDecimal amount,
    
    @Size(max = 500, message = "Description too long")
    String description,
    
    @Size(max = 100, message = "Reference number too long")
    String referenceNumber
) {}

public record TransferRequest(
    @NotNull(message = "From account ID is required")
    UUID fromAccountId,
    
    @NotNull(message = "To account ID is required")
    UUID toAccountId,
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Digits(integer = 15, fraction = 4, message = "Invalid amount format")
    BigDecimal amount,
    
    @Size(max = 500, message = "Description too long")
    String description,
    
    @Size(max = 100, message = "Reference number too long")
    String referenceNumber
) {}

public record TransactionSearchCriteria(
    LocalDate fromDate,
    LocalDate toDate,
    Set<TransactionType> types,
    BigDecimal minAmount,
    BigDecimal maxAmount,
    TransactionStatus status
) {}
```

---

## 7. Notification Module

### 7.1 Module Specification

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    NOTIFICATION MODULE                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Module ID: M-NOTIFICATION
    Package: com.banking.online.notification
    
    Purpose:
    ────────
    Handles all notifications including email, SMS, and in-app notifications.
    Event-driven design for loose coupling.
    
    
    Dependencies:
    ─────────────
    - common (utilities)
    
    
    Interfaces Provided:
    ────────────────────
    - NotificationService: Send notifications
    - EmailService: Email-specific operations
    - TemplateService: Template rendering
    
    
    Event Listeners:
    ────────────────
    - TransactionCompletedEvent → Send transaction confirmation
    - AccountCreatedEvent → Send welcome email
    - PasswordChangedEvent → Send security alert
    - LoginFailureEvent → Send suspicious activity alert
    
    
    Package Structure:
    ──────────────────
    
    notification/
    ├── service/
    │   ├── NotificationService.java
    │   ├── NotificationServiceImpl.java
    │   ├── EmailService.java
    │   ├── EmailServiceImpl.java
    │   └── TemplateService.java
    ├── listener/
    │   ├── TransactionEventListener.java
    │   ├── AccountEventListener.java
    │   └── SecurityEventListener.java
    ├── template/
    │   ├── transaction-confirmation.html
    │   ├── welcome-email.html
    │   ├── password-changed.html
    │   └── suspicious-activity.html
    └── dto/
        ├── EmailRequest.java
        └── NotificationRequest.java
```

### 7.2 Key Components

```java
// NotificationService.java
public interface NotificationService {
    void sendEmail(EmailRequest request);
    void sendSms(String phoneNumber, String message);
    void sendPushNotification(String userId, String title, String message);
}

// TransactionEventListener.java
@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventListener {
    
    private final NotificationService notificationService;
    private final UserService userService;
    private final TemplateService templateService;
    
    @Async
    @EventListener
    public void handleTransactionCompleted(TransactionCompletedEvent event) {
        try {
            User user = userService.findByUsername(event.username())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            
            String subject = switch (event.type()) {
                case DEPOSIT -> "Deposit Confirmation";
                case WITHDRAWAL -> "Withdrawal Confirmation";
                case TRANSFER -> "Transfer Confirmation";
                default -> "Transaction Confirmation";
            };
            
            Map<String, Object> variables = Map.of(
                "transactionNumber", event.transactionNumber(),
                "type", event.type().name(),
                "amount", event.amount(),
                "customerName", user.getFullName()
            );
            
            String body = templateService.render("transaction-confirmation", variables);
            
            notificationService.sendEmail(new EmailRequest(
                user.getEmail(),
                subject,
                body,
                true // isHtml
            ));
            
            log.info("Transaction confirmation sent for {}", event.transactionNumber());
            
        } catch (Exception e) {
            log.error("Failed to send transaction notification: {}", e.getMessage());
        }
    }
}

// EmailServiceImpl.java
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${spring.mail.from}")
    private String fromAddress;
    
    @Override
    @Async
    public void send(EmailRequest request) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromAddress);
            helper.setTo(request.to());
            helper.setSubject(request.subject());
            helper.setText(request.body(), request.isHtml());
            
            if (request.attachments() != null) {
                for (EmailAttachment attachment : request.attachments()) {
                    helper.addAttachment(attachment.filename(), attachment.resource());
                }
            }
            
            mailSender.send(message);
            log.info("Email sent to {}: {}", request.to(), request.subject());
            
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", request.to(), e.getMessage());
            throw new NotificationException("Failed to send email", e);
        }
    }
}
```

---

## 8. Audit Module

### 8.1 Module Specification

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    AUDIT MODULE                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Module ID: M-AUDIT
    Package: com.banking.online.audit
    
    Purpose:
    ────────
    Provides comprehensive audit logging for compliance and security monitoring.
    
    
    Dependencies:
    ─────────────
    - common (utilities)
    
    
    Interfaces Provided:
    ────────────────────
    - AuditService: Audit log operations
    - AuditEventPublisher: Publish audit events
    
    
    Audit Events:
    ─────────────
    - Authentication events (login, logout, failed attempts)
    - Account events (create, update, close)
    - Transaction events (all financial operations)
    - User events (profile changes, password changes)
    - Admin events (user management, system configuration)
    
    
    Package Structure:
    ──────────────────
    
    audit/
    ├── service/
    │   ├── AuditService.java
    │   └── AuditServiceImpl.java
    ├── repository/
    │   └── AuditLogRepository.java
    ├── entity/
    │   └── AuditLog.java
    ├── aspect/
    │   └── AuditAspect.java
    ├── annotation/
    │   └── Auditable.java
    └── dto/
        └── AuditLogDto.java
```

### 8.2 Key Components

```java
// AuditLog.java - Entity
@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;
    
    @Column(name = "event_action", nullable = false, length = 50)
    private String eventAction;
    
    @Column(name = "entity_type", length = 50)
    private String entityType;
    
    @Column(name = "entity_id", length = 100)
    private String entityId;
    
    @Column(nullable = false, length = 100)
    private String username;
    
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    
    @Column(name = "user_agent", length = 500)
    private String userAgent;
    
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String details;
    
    @Column(name = "old_value", columnDefinition = "NVARCHAR(MAX)")
    private String oldValue;
    
    @Column(name = "new_value", columnDefinition = "NVARCHAR(MAX)")
    private String newValue;
    
    @Column(nullable = false)
    private Instant timestamp;
    
    @Column(nullable = false)
    private boolean success = true;
    
    @Column(name = "error_message", length = 1000)
    private String errorMessage;
    
    @PrePersist
    public void prePersist() {
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }
}

// AuditAspect.java - AOP for automatic auditing
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {
    
    private final AuditService auditService;
    private final ObjectMapper objectMapper;
    
    @Around("@annotation(auditable)")
    public Object audit(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        String username = getCurrentUsername();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        AuditLog.AuditLogBuilder logBuilder = AuditLog.builder()
            .eventType(auditable.eventType())
            .eventAction(auditable.action())
            .entityType(auditable.entityType())
            .username(username)
            .ipAddress(getClientIpAddress())
            .userAgent(getUserAgent())
            .timestamp(Instant.now());
        
        try {
            Object result = joinPoint.proceed();
            
            logBuilder.success(true);
            
            if (auditable.logResult() && result != null) {
                logBuilder.newValue(objectMapper.writeValueAsString(result));
            }
            
            auditService.log(logBuilder.build());
            
            return result;
            
        } catch (Exception e) {
            logBuilder.success(false)
                .errorMessage(e.getMessage());
            
            auditService.log(logBuilder.build());
            
            throw e;
        }
    }
    
    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "anonymous";
    }
    
    private String getClientIpAddress() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            HttpServletRequest request = servletAttrs.getRequest();
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                return xForwardedFor.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return "unknown";
    }
}

// Auditable.java - Annotation
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {
    String eventType();
    String action();
    String entityType() default "";
    boolean logResult() default false;
}

// Usage example
@Service
public class AccountServiceImpl implements AccountService {
    
    @Override
    @Transactional
    @Auditable(eventType = "ACCOUNT", action = "CREATE", entityType = "Account", logResult = true)
    public AccountDto createAccount(CreateAccountRequest request) {
        // Implementation
    }
    
    @Override
    @Transactional
    @Auditable(eventType = "ACCOUNT", action = "CLOSE", entityType = "Account")
    public void closeAccount(UUID accountId) {
        // Implementation
    }
}
```

---

## 9. Module Integration

### 9.1 Event-Driven Communication

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    EVENT-DRIVEN ARCHITECTURE                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Event Flow:
    ───────────
    
    ┌─────────────┐     AccountCreatedEvent     ┌─────────────┐
    │   Account   │ ──────────────────────────▶ │ Notification│
    │   Module    │                             │   Module    │
    └─────────────┘                             └─────────────┘
          │                                           │
          │                                           ▼
          │                                     Send Welcome
          │                                        Email
          │
          │         AccountCreatedEvent     ┌─────────────┐
          └────────────────────────────────▶│   Audit     │
                                            │   Module    │
                                            └─────────────┘
                                                  │
                                                  ▼
                                             Log Account
                                              Creation
    
    
    ┌─────────────┐  TransactionCompletedEvent  ┌─────────────┐
    │ Transaction │ ──────────────────────────▶ │ Notification│
    │   Module    │                             │   Module    │
    └─────────────┘                             └─────────────┘
          │                                           │
          │                                           ▼
          │                                     Send Txn
          │                                   Confirmation
          │
          │      TransactionCompletedEvent  ┌─────────────┐
          └────────────────────────────────▶│   Audit     │
                                            │   Module    │
                                            └─────────────┘
                                                  │
                                                  ▼
                                             Log Transaction
    
    
    Event Configuration:
    ────────────────────
    
    ```java
    @Configuration
    @EnableAsync
    public class AsyncConfig {
        
        @Bean
        public Executor asyncExecutor() {
            ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setCorePoolSize(5);
            executor.setMaxPoolSize(10);
            executor.setQueueCapacity(100);
            executor.setThreadNamePrefix("async-");
            executor.initialize();
            return executor;
        }
    }
    ```
```

### 9.2 Module Testing Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE TESTING STRATEGY                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Test Layers:
    ────────────
    
    1. Unit Tests (per module)
       - Service layer tests with mocked dependencies
       - Repository tests with @DataJpaTest
       - Controller tests with @WebMvcTest
       - Mapper tests
    
    2. Integration Tests (cross-module)
       - Full context tests with @SpringBootTest
       - Database integration with Testcontainers
       - Event publishing/listening tests
    
    3. Contract Tests
       - API contract tests with Spring Cloud Contract
       - Consumer-driven contracts
    
    4. End-to-End Tests
       - Full flow tests (login → create account → deposit → transfer)
       - Performance tests
    
    
    Test Structure:
    ───────────────
    
    src/test/java/com/banking/online/
    ├── auth/
    │   ├── controller/
    │   │   └── AuthControllerTest.java
    │   └── service/
    │       └── AuthenticationServiceTest.java
    ├── account/
    │   ├── controller/
    │   │   └── AccountControllerTest.java
    │   ├── service/
    │   │   └── AccountServiceTest.java
    │   └── repository/
    │       └── AccountRepositoryTest.java
    ├── transaction/
    │   ├── controller/
    │   │   └── TransactionControllerTest.java
    │   └── service/
    │       └── TransactionServiceTest.java
    └── integration/
        ├── AccountTransactionIntegrationTest.java
        └── FullFlowIntegrationTest.java
```

---

## 10. Related Documents

| Document | Purpose |
|----------|---------|
| TARGET_ARCHITECTURE_DETAILED.md | Overall architecture design |
| MIGRATION_PATTERNS.md | Migration patterns and strategies |
| REFACTORING_GUIDELINES.md | Code refactoring guidelines |
| API_COMPATIBILITY_REPORT.md | API compatibility analysis |

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Phase 2 completion  
**Status:** Approved
