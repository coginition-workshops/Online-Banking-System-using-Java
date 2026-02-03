package com.banking.auth.service;

import com.banking.auth.dto.AuthResponse;
import com.banking.auth.dto.LoginRequest;
import com.banking.auth.dto.PasswordChangeRequest;
import com.banking.auth.dto.RegisterRequest;
import com.banking.auth.entity.User;
import com.banking.auth.exception.AuthenticationException;
import com.banking.auth.exception.InvalidPasswordException;
import com.banking.auth.exception.UserAlreadyExistsException;
import com.banking.auth.exception.UserNotFoundException;
import com.banking.auth.repository.UserRepository;
import com.banking.auth.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private Authentication authentication;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtTokenProvider, authenticationManager);
    }

    @Nested
    @DisplayName("Register Tests")
    class RegisterTests {

        @Test
        @DisplayName("Should register user successfully")
        void shouldRegisterUserSuccessfully() {
            RegisterRequest request = new RegisterRequest(
                "newuser", "password123", "password123", "New User", "new@example.com"
            );

            when(userRepository.existsByUsername("newuser")).thenReturn(false);
            when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

            AuthResponse response = authService.register(request);

            assertNotNull(response);
            assertEquals("newuser", response.username());
            assertEquals("New User", response.name());
            assertNull(response.token());
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Should throw exception when passwords do not match")
        void shouldThrowExceptionWhenPasswordsDoNotMatch() {
            RegisterRequest request = new RegisterRequest(
                "newuser", "password123", "differentpassword", "New User", "new@example.com"
            );

            assertThrows(InvalidPasswordException.class, () -> authService.register(request));
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should throw exception when username already exists")
        void shouldThrowExceptionWhenUsernameExists() {
            RegisterRequest request = new RegisterRequest(
                "existinguser", "password123", "password123", "New User", "new@example.com"
            );

            when(userRepository.existsByUsername("existinguser")).thenReturn(true);

            assertThrows(UserAlreadyExistsException.class, () -> authService.register(request));
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should throw exception when email already exists")
        void shouldThrowExceptionWhenEmailExists() {
            RegisterRequest request = new RegisterRequest(
                "newuser", "password123", "password123", "New User", "existing@example.com"
            );

            when(userRepository.existsByUsername("newuser")).thenReturn(false);
            when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

            assertThrows(UserAlreadyExistsException.class, () -> authService.register(request));
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should login successfully with valid credentials")
        void shouldLoginSuccessfully() {
            LoginRequest request = new LoginRequest("testuser", "password123");
            User user = new User("testuser", "encodedPassword", "Test User");

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
            when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token");
            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

            AuthResponse response = authService.login(request);

            assertNotNull(response);
            assertEquals("jwt-token", response.token());
            assertEquals("testuser", response.username());
            assertEquals("Test User", response.name());
        }

        @Test
        @DisplayName("Should throw exception with invalid credentials")
        void shouldThrowExceptionWithInvalidCredentials() {
            LoginRequest request = new LoginRequest("testuser", "wrongpassword");

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

            assertThrows(AuthenticationException.class, () -> authService.login(request));
        }
    }

    @Nested
    @DisplayName("Change Password Tests")
    class ChangePasswordTests {

        @Test
        @DisplayName("Should change password successfully")
        void shouldChangePasswordSuccessfully() {
            PasswordChangeRequest request = new PasswordChangeRequest(
                "oldpassword", "newpassword123", "newpassword123"
            );
            User user = new User("testuser", "encodedOldPassword", "Test User");

            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("oldpassword", "encodedOldPassword")).thenReturn(true);
            when(passwordEncoder.encode("newpassword123")).thenReturn("encodedNewPassword");

            authService.changePassword("testuser", request);

            verify(userRepository).save(user);
            assertEquals("encodedNewPassword", user.getPassword());
        }

        @Test
        @DisplayName("Should throw exception when new passwords do not match")
        void shouldThrowExceptionWhenNewPasswordsDoNotMatch() {
            PasswordChangeRequest request = new PasswordChangeRequest(
                "oldpassword", "newpassword123", "differentpassword"
            );

            assertThrows(InvalidPasswordException.class, 
                () -> authService.changePassword("testuser", request));
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void shouldThrowExceptionWhenUserNotFound() {
            PasswordChangeRequest request = new PasswordChangeRequest(
                "oldpassword", "newpassword123", "newpassword123"
            );

            when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class, 
                () -> authService.changePassword("nonexistent", request));
        }

        @Test
        @DisplayName("Should throw exception when current password is incorrect")
        void shouldThrowExceptionWhenCurrentPasswordIncorrect() {
            PasswordChangeRequest request = new PasswordChangeRequest(
                "wrongpassword", "newpassword123", "newpassword123"
            );
            User user = new User("testuser", "encodedOldPassword", "Test User");

            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("wrongpassword", "encodedOldPassword")).thenReturn(false);

            assertThrows(InvalidPasswordException.class, 
                () -> authService.changePassword("testuser", request));
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("Get User Tests")
    class GetUserTests {

        @Test
        @DisplayName("Should get user by username")
        void shouldGetUserByUsername() {
            User user = new User("testuser", "encodedPassword", "Test User");
            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

            User result = authService.getUserByUsername("testuser");

            assertNotNull(result);
            assertEquals("testuser", result.getUsername());
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void shouldThrowExceptionWhenUserNotFound() {
            when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class, 
                () -> authService.getUserByUsername("nonexistent"));
        }
    }
}
