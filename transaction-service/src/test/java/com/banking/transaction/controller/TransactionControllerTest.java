package com.banking.transaction.controller;

import com.banking.transaction.dto.CreateTransactionRequest;
import com.banking.transaction.dto.PagedResponse;
import com.banking.transaction.dto.TransactionResponse;
import com.banking.transaction.entity.TransactionType;
import com.banking.transaction.exception.InvalidTransactionException;
import com.banking.transaction.exception.TransactionNotFoundException;
import com.banking.transaction.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
@ActiveProfiles("test")
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionService transactionService;

    private TransactionResponse sampleTransactionResponse;
    private CreateTransactionRequest validDepositRequest;
    private CreateTransactionRequest validWithdrawalRequest;
    private CreateTransactionRequest validTransferRequest;

    @BeforeEach
    void setUp() {
        UUID transactionId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        sampleTransactionResponse = new TransactionResponse(
                transactionId,
                "TXN-20240115143000123-ABCD1234",
                TransactionType.DEPOSIT,
                new BigDecimal("100.00"),
                LocalTime.of(14, 30, 0),
                LocalDate.of(2024, 1, 15),
                null,
                "SAV-001",
                "CUST-12345",
                "Monthly deposit",
                now,
                now
        );

        validDepositRequest = new CreateTransactionRequest(
                TransactionType.DEPOSIT,
                new BigDecimal("100.00"),
                null,
                "SAV-001",
                "CUST-12345",
                "Monthly deposit"
        );

        validWithdrawalRequest = new CreateTransactionRequest(
                TransactionType.WITHDRAWAL,
                new BigDecimal("50.00"),
                "CHK-001",
                null,
                "CUST-12345",
                "ATM withdrawal"
        );

        validTransferRequest = new CreateTransactionRequest(
                TransactionType.TRANSFER,
                new BigDecimal("200.00"),
                "CHK-001",
                "SAV-001",
                "CUST-12345",
                "Transfer to savings"
        );
    }

    @Nested
    @DisplayName("POST /api/transactions")
    class CreateTransactionTests {

        @Test
        @DisplayName("Should create deposit transaction successfully")
        void shouldCreateDepositTransaction() throws Exception {
            when(transactionService.createTransaction(any(CreateTransactionRequest.class)))
                    .thenReturn(sampleTransactionResponse);

            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validDepositRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.transactionNumber").value(sampleTransactionResponse.transactionNumber()))
                    .andExpect(jsonPath("$.transactionType").value("DEPOSIT"))
                    .andExpect(jsonPath("$.amount").value(100.00))
                    .andExpect(jsonPath("$.customerId").value("CUST-12345"));
        }

        @Test
        @DisplayName("Should create withdrawal transaction successfully")
        void shouldCreateWithdrawalTransaction() throws Exception {
            TransactionResponse withdrawalResponse = new TransactionResponse(
                    UUID.randomUUID(),
                    "TXN-20240115143000124-EFGH5678",
                    TransactionType.WITHDRAWAL,
                    new BigDecimal("50.00"),
                    LocalTime.now(),
                    LocalDate.now(),
                    "CHK-001",
                    null,
                    "CUST-12345",
                    "ATM withdrawal",
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(transactionService.createTransaction(any(CreateTransactionRequest.class)))
                    .thenReturn(withdrawalResponse);

            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validWithdrawalRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.transactionType").value("WITHDRAWAL"))
                    .andExpect(jsonPath("$.fromAccount").value("CHK-001"));
        }

        @Test
        @DisplayName("Should create transfer transaction successfully")
        void shouldCreateTransferTransaction() throws Exception {
            TransactionResponse transferResponse = new TransactionResponse(
                    UUID.randomUUID(),
                    "TXN-20240115143000125-IJKL9012",
                    TransactionType.TRANSFER,
                    new BigDecimal("200.00"),
                    LocalTime.now(),
                    LocalDate.now(),
                    "CHK-001",
                    "SAV-001",
                    "CUST-12345",
                    "Transfer to savings",
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(transactionService.createTransaction(any(CreateTransactionRequest.class)))
                    .thenReturn(transferResponse);

            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validTransferRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.transactionType").value("TRANSFER"))
                    .andExpect(jsonPath("$.fromAccount").value("CHK-001"))
                    .andExpect(jsonPath("$.toAccount").value("SAV-001"));
        }

        @Test
        @DisplayName("Should return 400 when transaction type is missing")
        void shouldReturn400WhenTransactionTypeIsMissing() throws Exception {
            String invalidRequest = """
                    {
                        "amount": 100.00,
                        "toAccount": "SAV-001",
                        "customerId": "CUST-12345"
                    }
                    """;

            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequest))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.transactionType").exists());
        }

        @Test
        @DisplayName("Should return 400 when amount is missing")
        void shouldReturn400WhenAmountIsMissing() throws Exception {
            String invalidRequest = """
                    {
                        "transactionType": "DEPOSIT",
                        "toAccount": "SAV-001",
                        "customerId": "CUST-12345"
                    }
                    """;

            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequest))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.amount").exists());
        }

        @Test
        @DisplayName("Should return 400 when amount is zero or negative")
        void shouldReturn400WhenAmountIsZeroOrNegative() throws Exception {
            String invalidRequest = """
                    {
                        "transactionType": "DEPOSIT",
                        "amount": 0,
                        "toAccount": "SAV-001",
                        "customerId": "CUST-12345"
                    }
                    """;

            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequest))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.amount").exists());
        }

        @Test
        @DisplayName("Should return 400 when customer ID is missing")
        void shouldReturn400WhenCustomerIdIsMissing() throws Exception {
            String invalidRequest = """
                    {
                        "transactionType": "DEPOSIT",
                        "amount": 100.00,
                        "toAccount": "SAV-001"
                    }
                    """;

            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequest))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.customerId").exists());
        }

        @Test
        @DisplayName("Should return 400 when deposit has no destination account")
        void shouldReturn400WhenDepositHasNoDestinationAccount() throws Exception {
            CreateTransactionRequest invalidRequest = new CreateTransactionRequest(
                    TransactionType.DEPOSIT,
                    new BigDecimal("100.00"),
                    null,
                    null,
                    "CUST-12345",
                    "Invalid deposit"
            );

            when(transactionService.createTransaction(any(CreateTransactionRequest.class)))
                    .thenThrow(new InvalidTransactionException("Deposit requires a destination account (toAccount)"));

            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("INVALID_TRANSACTION"));
        }
    }

    @Nested
    @DisplayName("GET /api/transactions/{customerId}")
    class GetTransactionsByCustomerIdTests {

        @Test
        @DisplayName("Should return transactions for customer")
        void shouldReturnTransactionsForCustomer() throws Exception {
            when(transactionService.getTransactionsByCustomerId("CUST-12345"))
                    .thenReturn(List.of(sampleTransactionResponse));

            mockMvc.perform(get("/api/transactions/CUST-12345"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].transactionNumber").value(sampleTransactionResponse.transactionNumber()))
                    .andExpect(jsonPath("$[0].customerId").value("CUST-12345"));
        }

        @Test
        @DisplayName("Should return empty list when no transactions found")
        void shouldReturnEmptyListWhenNoTransactionsFound() throws Exception {
            when(transactionService.getTransactionsByCustomerId("CUST-99999"))
                    .thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/transactions/CUST-99999"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$").isEmpty());
        }
    }

    @Nested
    @DisplayName("GET /api/transactions/{customerId}/paged")
    class GetTransactionsByCustomerIdPagedTests {

        @Test
        @DisplayName("Should return paginated transactions for customer")
        void shouldReturnPaginatedTransactionsForCustomer() throws Exception {
            PagedResponse<TransactionResponse> pagedResponse = new PagedResponse<>(
                    List.of(sampleTransactionResponse),
                    0,
                    20,
                    1,
                    1,
                    true,
                    true
            );

            when(transactionService.getTransactionsByCustomerId(eq("CUST-12345"), any()))
                    .thenReturn(pagedResponse);

            mockMvc.perform(get("/api/transactions/CUST-12345/paged")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].customerId").value("CUST-12345"))
                    .andExpect(jsonPath("$.pageNumber").value(0))
                    .andExpect(jsonPath("$.pageSize").value(20))
                    .andExpect(jsonPath("$.totalElements").value(1));
        }
    }

    @Nested
    @DisplayName("GET /api/transactions/search")
    class SearchTransactionsTests {

        @Test
        @DisplayName("Should search transactions by date range")
        void shouldSearchTransactionsByDateRange() throws Exception {
            when(transactionService.searchTransactions(
                    eq(LocalDate.of(2024, 1, 1)),
                    eq(LocalDate.of(2024, 1, 31)),
                    eq(null)))
                    .thenReturn(List.of(sampleTransactionResponse));

            mockMvc.perform(get("/api/transactions/search")
                            .param("startDate", "2024-01-01")
                            .param("endDate", "2024-01-31"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].transactionNumber").value(sampleTransactionResponse.transactionNumber()));
        }

        @Test
        @DisplayName("Should search transactions by date range and customer ID")
        void shouldSearchTransactionsByDateRangeAndCustomerId() throws Exception {
            when(transactionService.searchTransactions(
                    eq(LocalDate.of(2024, 1, 1)),
                    eq(LocalDate.of(2024, 1, 31)),
                    eq("CUST-12345")))
                    .thenReturn(List.of(sampleTransactionResponse));

            mockMvc.perform(get("/api/transactions/search")
                            .param("startDate", "2024-01-01")
                            .param("endDate", "2024-01-31")
                            .param("customerId", "CUST-12345"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].customerId").value("CUST-12345"));
        }

        @Test
        @DisplayName("Should return 400 when start date is missing")
        void shouldReturn400WhenStartDateIsMissing() throws Exception {
            mockMvc.perform(get("/api/transactions/search")
                            .param("endDate", "2024-01-31"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when end date is missing")
        void shouldReturn400WhenEndDateIsMissing() throws Exception {
            mockMvc.perform(get("/api/transactions/search")
                            .param("startDate", "2024-01-01"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/transactions/number/{transactionNumber}")
    class GetTransactionByNumberTests {

        @Test
        @DisplayName("Should return transaction by transaction number")
        void shouldReturnTransactionByNumber() throws Exception {
            when(transactionService.getTransactionByNumber("TXN-20240115143000123-ABCD1234"))
                    .thenReturn(sampleTransactionResponse);

            mockMvc.perform(get("/api/transactions/number/TXN-20240115143000123-ABCD1234"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.transactionNumber").value("TXN-20240115143000123-ABCD1234"));
        }

        @Test
        @DisplayName("Should return 404 when transaction not found")
        void shouldReturn404WhenTransactionNotFound() throws Exception {
            when(transactionService.getTransactionByNumber("TXN-NONEXISTENT"))
                    .thenThrow(new TransactionNotFoundException("transactionNumber", "TXN-NONEXISTENT"));

            mockMvc.perform(get("/api/transactions/number/TXN-NONEXISTENT"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("NOT_FOUND"));
        }
    }

    @Nested
    @DisplayName("GET /api/transactions/id/{id}")
    class GetTransactionByIdTests {

        @Test
        @DisplayName("Should return transaction by ID")
        void shouldReturnTransactionById() throws Exception {
            UUID transactionId = sampleTransactionResponse.id();
            when(transactionService.getTransactionById(transactionId))
                    .thenReturn(sampleTransactionResponse);

            mockMvc.perform(get("/api/transactions/id/" + transactionId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(transactionId.toString()));
        }

        @Test
        @DisplayName("Should return 404 when transaction ID not found")
        void shouldReturn404WhenTransactionIdNotFound() throws Exception {
            UUID nonExistentId = UUID.randomUUID();
            when(transactionService.getTransactionById(nonExistentId))
                    .thenThrow(new TransactionNotFoundException("id", nonExistentId.toString()));

            mockMvc.perform(get("/api/transactions/id/" + nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("NOT_FOUND"));
        }
    }
}
