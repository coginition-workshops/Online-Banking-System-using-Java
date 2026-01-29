package com.onlinebanking.account.service;

import com.onlinebanking.account.dto.*;
import com.onlinebanking.account.entity.User;
import com.onlinebanking.account.repository.UserRepository;
import com.onlinebanking.account.security.JwtTokenProvider;
import com.onlinebanking.common.dto.UserDto;
import com.onlinebanking.common.exception.BusinessException;
import com.onlinebanking.common.exception.DuplicateResourceException;
import com.onlinebanking.common.exception.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setEnabled(true);
        testUser.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void signUp_Success() {
        RegisterRequest request = new RegisterRequest(
            "newuser", "password123", "password123", "New User", "new@example.com"
        );

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            user.setCreatedAt(LocalDateTime.now());
            return user;
        });

        UserDto result = userService.signUp(request);

        assertNotNull(result);
        assertEquals("newuser", result.username());
        assertEquals("New User", result.name());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void signUp_PasswordMismatch_ThrowsException() {
        RegisterRequest request = new RegisterRequest(
            "newuser", "password123", "differentPassword", "New User", "new@example.com"
        );

        assertThrows(BusinessException.class, () -> userService.signUp(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void signUp_DuplicateUsername_ThrowsException() {
        RegisterRequest request = new RegisterRequest(
            "existinguser", "password123", "password123", "New User", "new@example.com"
        );

        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.signUp(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void signIn_Success() {
        LoginRequest request = new LoginRequest("testuser", "password123");
        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        AuthResponse result = userService.signIn(request);

        assertNotNull(result);
        assertEquals("jwt-token", result.token());
        assertEquals("testuser", result.username());
        assertEquals("Test User", result.name());
    }

    @Test
    void changePassword_Success() {
        ChangePasswordRequest request = new ChangePasswordRequest(
            "oldPassword", "newPassword123", "newPassword123"
        );

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("oldPassword", "encodedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPassword123")).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        boolean result = userService.changePassword("testuser", request);

        assertTrue(result);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void changePassword_WrongCurrentPassword_ThrowsException() {
        ChangePasswordRequest request = new ChangePasswordRequest(
            "wrongPassword", "newPassword123", "newPassword123"
        );

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        assertThrows(BusinessException.class, () -> userService.changePassword("testuser", request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePassword_PasswordMismatch_ThrowsException() {
        ChangePasswordRequest request = new ChangePasswordRequest(
            "oldPassword", "newPassword123", "differentPassword"
        );

        assertThrows(BusinessException.class, () -> userService.changePassword("testuser", request));
    }

    @Test
    void getUserByUsername_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        UserDto result = userService.getUserByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.username());
        assertEquals("Test User", result.name());
    }

    @Test
    void getUserByUsername_NotFound_ThrowsException() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserByUsername("nonexistent"));
    }

    @Test
    void updateProfile_Success() {
        UpdateProfileRequest request = new UpdateProfileRequest("Updated Name", "updated@example.com");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDto result = userService.updateProfile("testuser", request);

        assertNotNull(result);
        assertEquals("Updated Name", result.name());
        assertEquals("updated@example.com", result.email());
    }

    @Test
    void validateUser_Exists() {
        when(userRepository.existsById(1L)).thenReturn(true);

        assertTrue(userService.validateUser(1L));
    }

    @Test
    void validateUser_NotExists() {
        when(userRepository.existsById(999L)).thenReturn(false);

        assertFalse(userService.validateUser(999L));
    }
}
