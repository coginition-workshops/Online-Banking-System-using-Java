package com.onlinebanking.account.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebanking.account.dto.AccountOverviewResponse;
import com.onlinebanking.account.dto.BalanceResponse;
import com.onlinebanking.account.dto.CheckingAccountResponse;
import com.onlinebanking.account.dto.DepositRequest;
import com.onlinebanking.account.dto.OpenCheckingAccountRequest;
import com.onlinebanking.account.dto.OpenSavingsAccountRequest;
import com.onlinebanking.account.dto.SavingsAccountResponse;
import com.onlinebanking.account.dto.TransactionResponse;
import com.onlinebanking.account.dto.TransferRequest;
import com.onlinebanking.account.dto.WithdrawRequest;
import com.onlinebanking.account.exception.AccountNotFoundException;
import com.onlinebanking.account.exception.InsufficientFundsException;
import com.onlinebanking.account.service.AccountService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountService accountService;

    private static final String CUSTOMER_ID = "CUST001";
    private static final String CUSTOMER_NAME = "John Doe";

    @Nested
    @DisplayName("POST /api/accounts/checking")
    class OpenCheckingAccountEndpoint {

        @Test
        @DisplayName("Should create checking account successfully")
        void shouldCreateCheckingAccountSuccessfully() throws Exception {
            OpenCheckingAccountRequest request = new OpenCheckingAccountRequest(
                    CUSTOMER_ID, CUSTOMER_NAME, new BigDecimal("1000.00")
            );

            CheckingAccountResponse response = new CheckingAccountResponse(
                    1L, "CHK-1234567890", CUSTOMER_NAME, CUSTOMER_ID,
                    new BigDecimal("1000.00"), LocalDateTime.now(), LocalDateTime.now()
            );

            when(accountService.openCheckingAccount(any(OpenCheckingAccountRequest.class))).thenReturn(response);

            mockMvc.perform(post("/api/accounts/checking")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.accountNumber").value("CHK-1234567890"))
                    .andExpect(jsonPath("$.customerName").value(CUSTOMER_NAME))
                    .andExpect(jsonPath("$.customerId").value(CUSTOMER_ID))
                    .andExpect(jsonPath("$.balance").value(1000.00));
        }

        @Test
        @DisplayName("Should return 400 when customer ID is missing")
        void shouldReturn400WhenCustomerIdMissing() throws Exception {
            String invalidRequest = """
                    {
                        "customerName": "John Doe",
                        "initialDeposit": 1000.00
                    }
                    """;

            mockMvc.perform(post("/api/accounts/checking")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequest))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when initial deposit is negative")
        void shouldReturn400WhenInitialDepositNegative() throws Exception {
            String invalidRequest = """
                    {
                        "customerId": "CUST001",
                        "customerName": "John Doe",
                        "initialDeposit": -100.00
                    }
                    """;

            mockMvc.perform(post("/api/accounts/checking")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequest))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /api/accounts/savings")
    class OpenSavingsAccountEndpoint {

        @Test
        @DisplayName("Should create savings account successfully")
        void shouldCreateSavingsAccountSuccessfully() throws Exception {
            OpenSavingsAccountRequest request = new OpenSavingsAccountRequest(
                    CUSTOMER_ID, CUSTOMER_NAME, new BigDecimal("2000.00"), new BigDecimal("0.03")
            );

            SavingsAccountResponse response = new SavingsAccountResponse(
                    1L, "SAV-1234567890", CUSTOMER_NAME, CUSTOMER_ID,
                    new BigDecimal("2000.00"), new BigDecimal("0.03"),
                    LocalDateTime.now(), LocalDateTime.now()
            );

            when(accountService.openSavingsAccount(any(OpenSavingsAccountRequest.class))).thenReturn(response);

            mockMvc.perform(post("/api/accounts/savings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.accountNumber").value("SAV-1234567890"))
                    .andExpect(jsonPath("$.interestRate").value(0.03));
        }
    }

    @Nested
    @DisplayName("GET /api/accounts/{customerId}/overview")
    class GetAccountOverviewEndpoint {

        @Test
        @DisplayName("Should return account overview successfully")
        void shouldReturnAccountOverviewSuccessfully() throws Exception {
            CheckingAccountResponse checkingAccount = new CheckingAccountResponse(
                    1L, "CHK-1234567890", CUSTOMER_NAME, CUSTOMER_ID,
                    new BigDecimal("1000.00"), LocalDateTime.now(), LocalDateTime.now()
            );

            SavingsAccountResponse savingsAccount = new SavingsAccountResponse(
                    2L, "SAV-1234567890", CUSTOMER_NAME, CUSTOMER_ID,
                    new BigDecimal("2000.00"), new BigDecimal("0.025"),
                    LocalDateTime.now(), LocalDateTime.now()
            );

            AccountOverviewResponse response = new AccountOverviewResponse(
                    CUSTOMER_ID, List.of(checkingAccount), List.of(savingsAccount)
            );

            when(accountService.getAccountOverview(CUSTOMER_ID)).thenReturn(response);

            mockMvc.perform(get("/api/accounts/{customerId}/overview", CUSTOMER_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.customerId").value(CUSTOMER_ID))
                    .andExpect(jsonPath("$.checkingAccounts").isArray())
                    .andExpect(jsonPath("$.checkingAccounts[0].accountNumber").value("CHK-1234567890"))
                    .andExpect(jsonPath("$.savingsAccounts").isArray())
                    .andExpect(jsonPath("$.savingsAccounts[0].accountNumber").value("SAV-1234567890"));
        }
    }

    @Nested
    @DisplayName("GET /api/accounts/{accountNumber}/balance")
    class GetBalanceEndpoint {

        @Test
        @DisplayName("Should return balance successfully")
        void shouldReturnBalanceSuccessfully() throws Exception {
            String accountNumber = "CHK-1234567890";
            BalanceResponse response = new BalanceResponse(accountNumber, "CHECKING", new BigDecimal("1500.00"));

            when(accountService.getBalance(accountNumber)).thenReturn(response);

            mockMvc.perform(get("/api/accounts/{accountNumber}/balance", accountNumber))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accountNumber").value(accountNumber))
                    .andExpect(jsonPath("$.accountType").value("CHECKING"))
                    .andExpect(jsonPath("$.balance").value(1500.00));
        }

        @Test
        @DisplayName("Should return 404 when account not found")
        void shouldReturn404WhenAccountNotFound() throws Exception {
            String accountNumber = "CHK-NONEXISTENT";

            when(accountService.getBalance(accountNumber))
                    .thenThrow(new AccountNotFoundException("Account not found"));

            mockMvc.perform(get("/api/accounts/{accountNumber}/balance", accountNumber))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("POST /api/accounts/{accountNumber}/deposit")
    class DepositEndpoint {

        @Test
        @DisplayName("Should deposit successfully")
        void shouldDepositSuccessfully() throws Exception {
            String accountNumber = "CHK-1234567890";
            DepositRequest request = new DepositRequest(CUSTOMER_ID, new BigDecimal("500.00"));

            TransactionResponse response = new TransactionResponse(
                    "TXN-123456789012", "DEPOSIT", new BigDecimal("500.00"),
                    null, accountNumber, CUSTOMER_ID, LocalDate.now(), LocalTime.now()
            );

            when(accountService.deposit(eq(accountNumber), any(DepositRequest.class))).thenReturn(response);

            mockMvc.perform(post("/api/accounts/{accountNumber}/deposit", accountNumber)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.transactionType").value("DEPOSIT"))
                    .andExpect(jsonPath("$.amount").value(500.00));
        }

        @Test
        @DisplayName("Should return 400 when amount is zero or negative")
        void shouldReturn400WhenAmountInvalid() throws Exception {
            String accountNumber = "CHK-1234567890";
            String invalidRequest = """
                    {
                        "customerId": "CUST001",
                        "amount": 0
                    }
                    """;

            mockMvc.perform(post("/api/accounts/{accountNumber}/deposit", accountNumber)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequest))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /api/accounts/{accountNumber}/withdraw")
    class WithdrawEndpoint {

        @Test
        @DisplayName("Should withdraw successfully")
        void shouldWithdrawSuccessfully() throws Exception {
            String accountNumber = "CHK-1234567890";
            WithdrawRequest request = new WithdrawRequest(CUSTOMER_ID, new BigDecimal("200.00"));

            TransactionResponse response = new TransactionResponse(
                    "TXN-123456789012", "WITHDRAWAL", new BigDecimal("200.00"),
                    accountNumber, null, CUSTOMER_ID, LocalDate.now(), LocalTime.now()
            );

            when(accountService.withdraw(eq(accountNumber), any(WithdrawRequest.class))).thenReturn(response);

            mockMvc.perform(post("/api/accounts/{accountNumber}/withdraw", accountNumber)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.transactionType").value("WITHDRAWAL"))
                    .andExpect(jsonPath("$.amount").value(200.00));
        }

        @Test
        @DisplayName("Should return 400 when insufficient funds")
        void shouldReturn400WhenInsufficientFunds() throws Exception {
            String accountNumber = "CHK-1234567890";
            WithdrawRequest request = new WithdrawRequest(CUSTOMER_ID, new BigDecimal("10000.00"));

            when(accountService.withdraw(eq(accountNumber), any(WithdrawRequest.class)))
                    .thenThrow(new InsufficientFundsException("Insufficient funds"));

            mockMvc.perform(post("/api/accounts/{accountNumber}/withdraw", accountNumber)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /api/accounts/transfer")
    class TransferEndpoint {

        @Test
        @DisplayName("Should transfer successfully")
        void shouldTransferSuccessfully() throws Exception {
            TransferRequest request = new TransferRequest(
                    CUSTOMER_ID, "CHK-1111111111", "CHECKING",
                    "SAV-2222222222", "SAVINGS", new BigDecimal("300.00")
            );

            TransactionResponse response = new TransactionResponse(
                    "TXN-123456789012", "TRANSFER", new BigDecimal("300.00"),
                    "CHK-1111111111", "SAV-2222222222", CUSTOMER_ID, LocalDate.now(), LocalTime.now()
            );

            when(accountService.transfer(any(TransferRequest.class))).thenReturn(response);

            mockMvc.perform(post("/api/accounts/transfer")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.transactionType").value("TRANSFER"))
                    .andExpect(jsonPath("$.amount").value(300.00))
                    .andExpect(jsonPath("$.fromAccount").value("CHK-1111111111"))
                    .andExpect(jsonPath("$.toAccount").value("SAV-2222222222"));
        }

        @Test
        @DisplayName("Should return 400 when transfer request is invalid")
        void shouldReturn400WhenTransferRequestInvalid() throws Exception {
            String invalidRequest = """
                    {
                        "customerId": "CUST001",
                        "fromAccountNumber": "CHK-1111111111",
                        "fromAccountType": "CHECKING",
                        "toAccountType": "SAVINGS",
                        "amount": 300.00
                    }
                    """;

            mockMvc.perform(post("/api/accounts/transfer")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequest))
                    .andExpect(status().isBadRequest());
        }
    }
}
