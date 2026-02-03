package com.banking.service;

import com.banking.model.*;
import com.banking.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    public AuthResponse signUp(SignUpRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return AuthResponse.failure("Passwords do not match");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            return AuthResponse.failure("Username already exists");
        }

        User user = new User(request.getUsername(), request.getPassword(), request.getName());
        userRepository.save(user);

        String token = jwtService.generateToken(user.getUsername(), user.getName());
        return AuthResponse.success(token, user.getUsername(), user.getName());
    }

    public AuthResponse signIn(AuthRequest request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        
        if (userOpt.isEmpty()) {
            return AuthResponse.failure("Invalid username or password");
        }

        User user = userOpt.get();
        if (!user.getPassword().equals(request.getPassword())) {
            return AuthResponse.failure("Invalid username or password");
        }

        String token = jwtService.generateToken(user.getUsername(), user.getName());
        return AuthResponse.success(token, user.getUsername(), user.getName());
    }

    public AuthResponse changePassword(ChangePasswordRequest request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        
        if (userOpt.isEmpty()) {
            return AuthResponse.failure("User not found");
        }

        User user = userOpt.get();
        if (!user.getPassword().equals(request.getCurrentPassword())) {
            return AuthResponse.failure("Current password is incorrect");
        }

        user.setPassword(request.getNewPassword());
        userRepository.save(user);

        return AuthResponse.success(null, user.getUsername(), user.getName());
    }

    public AuthResponse validateToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            if (jwtService.isTokenExpired(token)) {
                return AuthResponse.failure("Token has expired");
            }
            
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isEmpty()) {
                return AuthResponse.failure("User not found");
            }
            
            User user = userOpt.get();
            return AuthResponse.success(token, user.getUsername(), user.getName());
        } catch (Exception e) {
            return AuthResponse.failure("Invalid token");
        }
    }
}
