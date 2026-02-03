package com.banking.integration;

import com.banking.dto.*;
import com.banking.entity.User;
import com.banking.repository.CheckingAccountRepository;
import com.banking.repository.SavingsAccountRepository;
import com.banking.repository.TransactionRepository;
import com.banking.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BankingIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("test_banking")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CheckingAccountRepository checkingAccountRepository;

    @Autowired
    private SavingsAccountRepository savingsAccountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private static String authToken;
    private static String checkingAccountNumber;
    private static String savingsAccountNumber;

    @BeforeEach
    void setUp() {
    }

    @Test
    @Order(1)
    void shouldRegisterNewUser() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "testuser",
                "password123",
                "Test User",
                "test@example.com"
        );

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.name").value("Test User"))
                .andReturn();

        AuthResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), AuthResponse.class);
        authToken = response.token();
    }

    @Test
    @Order(2)
    void shouldLoginExistingUser() throws Exception {
        AuthRequest request = new AuthRequest("testuser", "password123");

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        AuthResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), AuthResponse.class);
        authToken = response.token();
    }

    @Test
    @Order(3)
    void shouldOpenCheckingAccount() throws Exception {
        AccountRequest request = new AccountRequest(new BigDecimal("1000.00"));

        MvcResult result = mockMvc.perform(post("/api/v1/accounts/checking")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").exists())
                .andExpect(jsonPath("$.balance").value(1000.00))
                .andExpect(jsonPath("$.accountType").value("CHECKING"))
                .andReturn();

        AccountResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), AccountResponse.class);
        checkingAccountNumber = response.accountNumber();
    }

    @Test
    @Order(4)
    void shouldOpenSavingsAccount() throws Exception {
        AccountRequest request = new AccountRequest(new BigDecimal("500.00"));

        MvcResult result = mockMvc.perform(post("/api/v1/accounts/savings")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").exists())
                .andExpect(jsonPath("$.balance").value(500.00))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andReturn();

        AccountResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), AccountResponse.class);
        savingsAccountNumber = response.accountNumber();
    }

    @Test
    @Order(5)
    void shouldDepositToCheckingAccount() throws Exception {
        TransactionRequest request = new TransactionRequest(
                checkingAccountNumber,
                new BigDecimal("250.00"),
                "CHECKING"
        );

        mockMvc.perform(post("/api/v1/transactions/deposit")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(250.00));
    }

    @Test
    @Order(6)
    void shouldWithdrawFromCheckingAccount() throws Exception {
        TransactionRequest request = new TransactionRequest(
                checkingAccountNumber,
                new BigDecimal("100.00"),
                "CHECKING"
        );

        mockMvc.perform(post("/api/v1/transactions/withdraw")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.amount").value(100.00));
    }

    @Test
    @Order(7)
    void shouldTransferBetweenAccounts() throws Exception {
        TransferRequest request = new TransferRequest(
                checkingAccountNumber,
                savingsAccountNumber,
                new BigDecimal("200.00")
        );

        mockMvc.perform(post("/api/v1/transactions/transfer")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("TRANSFER"))
                .andExpect(jsonPath("$.amount").value(200.00));
    }

    @Test
    @Order(8)
    void shouldGetCheckingBalance() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/checking/" + checkingAccountNumber + "/balance")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(checkingAccountNumber))
                .andExpect(jsonPath("$.accountType").value("CHECKING"));
    }

    @Test
    @Order(9)
    void shouldGetSavingsBalance() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/savings/" + savingsAccountNumber + "/balance")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(savingsAccountNumber))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"));
    }

    @Test
    @Order(10)
    void shouldGetAccountOverview() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/overview")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.checking").exists())
                .andExpect(jsonPath("$.savings").exists());
    }

    @Test
    @Order(11)
    void shouldSearchTransactions() throws Exception {
        mockMvc.perform(get("/api/v1/transactions")
                        .header("Authorization", "Bearer " + authToken)
                        .param("startDate", "2020-01-01")
                        .param("endDate", "2030-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(12)
    void shouldRejectWithdrawalWithInsufficientFunds() throws Exception {
        TransactionRequest request = new TransactionRequest(
                checkingAccountNumber,
                new BigDecimal("999999.00"),
                "CHECKING"
        );

        mockMvc.perform(post("/api/v1/transactions/withdraw")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(13)
    void shouldRejectUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/overview"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(14)
    void shouldCheckHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
