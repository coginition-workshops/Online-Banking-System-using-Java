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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        logger.info("Attempting to register user: {}", request.username());

        if (!request.password().equals(request.confirmPassword())) {
            throw new InvalidPasswordException("Passwords do not match");
        }

        if (userRepository.existsByUsername(request.username())) {
            throw new UserAlreadyExistsException("Username already exists: " + request.username());
        }

        if (request.email() != null && !request.email().isBlank() 
                && userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException("Email already exists: " + request.email());
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setName(request.name());
        user.setEmail(request.email());
        user.setEnabled(true);

        userRepository.save(user);
        logger.info("User registered successfully: {}", request.username());

        return AuthResponse.registered(user.getUsername(), user.getName());
    }

    public AuthResponse login(LoginRequest request) {
        logger.info("Attempting to login user: {}", request.username());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );

            String token = jwtTokenProvider.generateToken(authentication);

            User user = userRepository.findByUsername(request.username())
                    .orElseThrow(() -> new UserNotFoundException("User not found: " + request.username()));

            logger.info("User logged in successfully: {}", request.username());
            return AuthResponse.success(token, user.getUsername(), user.getName());

        } catch (BadCredentialsException e) {
            logger.warn("Login failed for user: {}", request.username());
            throw new AuthenticationException("Invalid username or password");
        }
    }

    @Transactional
    public void changePassword(String username, PasswordChangeRequest request) {
        logger.info("Attempting to change password for user: {}", username);

        if (!request.newPassword().equals(request.confirmNewPassword())) {
            throw new InvalidPasswordException("New passwords do not match");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        logger.info("Password changed successfully for user: {}", username);
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
    }
}
