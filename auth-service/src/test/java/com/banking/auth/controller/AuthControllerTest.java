package com.banking.auth.controller;

import com.banking.auth.dto.LoginRequest;
import com.banking.auth.dto.PasswordChangeRequest;
import com.banking.auth.dto.RegisterRequest;
import com.banking.auth.entity.User;
import com.banking.auth.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Nested
    @DisplayName("POST /api/v1/auth/register")
    class RegisterTests {

        @Test
        @DisplayName("Should register a new user successfully")
        void shouldRegisterNewUserSuccessfully() throws Exception {
            RegisterRequest request = new RegisterRequest(
                "testuser",
                "password123",
                "password123",
                "Test User",
                "test@example.com"
            );

            mockMvc.perform(post("/api/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("User registered successfully")))
                .andExpect(jsonPath("$.data.username", is("testuser")))
                .andExpect(jsonPath("$.data.name", is("Test User")));
        }

        @Test
        @DisplayName("Should fail registration when username already exists")
        void shouldFailWhenUsernameExists() throws Exception {
            User existingUser = new User("existinguser", passwordEncoder.encode("password"), "Existing User");
            userRepository.save(existingUser);

            RegisterRequest request = new RegisterRequest(
                "existinguser",
                "password123",
                "password123",
                "New User",
                "new@example.com"
            );

            mockMvc.perform(post("/api/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success", is(false)));
        }

        @Test
        @DisplayName("Should fail registration when passwords do not match")
        void shouldFailWhenPasswordsDoNotMatch() throws Exception {
            RegisterRequest request = new RegisterRequest(
                "testuser",
                "password123",
                "differentpassword",
                "Test User",
                "test@example.com"
            );

            mockMvc.perform(post("/api/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
        }

        @Test
        @DisplayName("Should fail registration with invalid input")
        void shouldFailWithInvalidInput() throws Exception {
            RegisterRequest request = new RegisterRequest(
                "",
                "pass",
                "pass",
                "",
                null
            );

            mockMvc.perform(post("/api/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
        }
    }

    @Nested
    @DisplayName("POST /api/v1/auth/login")
    class LoginTests {

        @Test
        @DisplayName("Should login successfully with valid credentials")
        void shouldLoginSuccessfully() throws Exception {
            User user = new User("loginuser", passwordEncoder.encode("password123"), "Login User");
            userRepository.save(user);

            LoginRequest request = new LoginRequest("loginuser", "password123");

            mockMvc.perform(post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.token", notNullValue()))
                .andExpect(jsonPath("$.data.username", is("loginuser")))
                .andExpect(jsonPath("$.data.name", is("Login User")));
        }

        @Test
        @DisplayName("Should fail login with invalid password")
        void shouldFailWithInvalidPassword() throws Exception {
            User user = new User("loginuser", passwordEncoder.encode("password123"), "Login User");
            userRepository.save(user);

            LoginRequest request = new LoginRequest("loginuser", "wrongpassword");

            mockMvc.perform(post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)));
        }

        @Test
        @DisplayName("Should fail login with non-existent user")
        void shouldFailWithNonExistentUser() throws Exception {
            LoginRequest request = new LoginRequest("nonexistent", "password123");

            mockMvc.perform(post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)));
        }

        @Test
        @DisplayName("Should fail login with empty credentials")
        void shouldFailWithEmptyCredentials() throws Exception {
            LoginRequest request = new LoginRequest("", "");

            mockMvc.perform(post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PUT /api/v1/auth/password")
    class PasswordChangeTests {

        private String getAuthToken(String username, String password) throws Exception {
            LoginRequest loginRequest = new LoginRequest(username, password);
            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn();

            String response = result.getResponse().getContentAsString();
            return objectMapper.readTree(response).get("data").get("token").asText();
        }

        @Test
        @DisplayName("Should change password successfully")
        void shouldChangePasswordSuccessfully() throws Exception {
            User user = new User("passworduser", passwordEncoder.encode("oldpassword"), "Password User");
            userRepository.save(user);

            String token = getAuthToken("passworduser", "oldpassword");

            PasswordChangeRequest request = new PasswordChangeRequest(
                "oldpassword",
                "newpassword123",
                "newpassword123"
            );

            mockMvc.perform(put("/api/v1/auth/password")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Password changed successfully")));

            LoginRequest newLoginRequest = new LoginRequest("passworduser", "newpassword123");
            mockMvc.perform(post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(newLoginRequest)))
                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Should fail password change with incorrect current password")
        void shouldFailWithIncorrectCurrentPassword() throws Exception {
            User user = new User("passworduser2", passwordEncoder.encode("correctpassword"), "Password User");
            userRepository.save(user);

            String token = getAuthToken("passworduser2", "correctpassword");

            PasswordChangeRequest request = new PasswordChangeRequest(
                "wrongpassword",
                "newpassword123",
                "newpassword123"
            );

            mockMvc.perform(put("/api/v1/auth/password")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
        }

        @Test
        @DisplayName("Should fail password change when new passwords do not match")
        void shouldFailWhenNewPasswordsDoNotMatch() throws Exception {
            User user = new User("passworduser3", passwordEncoder.encode("currentpassword"), "Password User");
            userRepository.save(user);

            String token = getAuthToken("passworduser3", "currentpassword");

            PasswordChangeRequest request = new PasswordChangeRequest(
                "currentpassword",
                "newpassword123",
                "differentpassword"
            );

            mockMvc.perform(put("/api/v1/auth/password")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
        }

        @Test
        @DisplayName("Should fail password change without authentication")
        void shouldFailWithoutAuthentication() throws Exception {
            PasswordChangeRequest request = new PasswordChangeRequest(
                "oldpassword",
                "newpassword123",
                "newpassword123"
            );

            mockMvc.perform(put("/api/v1/auth/password")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
        }
    }
}
