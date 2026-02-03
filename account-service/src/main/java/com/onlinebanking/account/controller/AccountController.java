package com.onlinebanking.account.controller;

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
import com.onlinebanking.account.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Account Management", description = "APIs for managing bank accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/checking")
    @Operation(summary = "Open a new checking account", description = "Creates a new checking account with an optional initial deposit")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Checking account created successfully",
                    content = @Content(schema = @Schema(implementation = CheckingAccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "409", description = "Account already exists")
    })
    public ResponseEntity<CheckingAccountResponse> openCheckingAccount(
            @Valid @RequestBody OpenCheckingAccountRequest request) {
        CheckingAccountResponse response = accountService.openCheckingAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/savings")
    @Operation(summary = "Open a new savings account", description = "Creates a new savings account with an optional initial deposit and interest rate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Savings account created successfully",
                    content = @Content(schema = @Schema(implementation = SavingsAccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "409", description = "Account already exists")
    })
    public ResponseEntity<SavingsAccountResponse> openSavingsAccount(
            @Valid @RequestBody OpenSavingsAccountRequest request) {
        SavingsAccountResponse response = accountService.openSavingsAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{customerId}/overview")
    @Operation(summary = "Get account overview", description = "Retrieves all accounts for a specific customer")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account overview retrieved successfully",
                    content = @Content(schema = @Schema(implementation = AccountOverviewResponse.class))),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    public ResponseEntity<AccountOverviewResponse> getAccountOverview(
            @Parameter(description = "Customer ID", required = true)
            @PathVariable String customerId) {
        AccountOverviewResponse response = accountService.getAccountOverview(customerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{accountNumber}/balance")
    @Operation(summary = "Get account balance", description = "Retrieves the current balance for a specific account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Balance retrieved successfully",
                    content = @Content(schema = @Schema(implementation = BalanceResponse.class))),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<BalanceResponse> getBalance(
            @Parameter(description = "Account number", required = true)
            @PathVariable String accountNumber) {
        BalanceResponse response = accountService.getBalance(accountNumber);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{accountNumber}/deposit")
    @Operation(summary = "Deposit funds", description = "Deposits funds into a specific account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Deposit successful",
                    content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<TransactionResponse> deposit(
            @Parameter(description = "Account number", required = true)
            @PathVariable String accountNumber,
            @Valid @RequestBody DepositRequest request) {
        TransactionResponse response = accountService.deposit(accountNumber, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{accountNumber}/withdraw")
    @Operation(summary = "Withdraw funds", description = "Withdraws funds from a specific account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Withdrawal successful",
                    content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data or insufficient funds"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<TransactionResponse> withdraw(
            @Parameter(description = "Account number", required = true)
            @PathVariable String accountNumber,
            @Valid @RequestBody WithdrawRequest request) {
        TransactionResponse response = accountService.withdraw(accountNumber, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer funds", description = "Transfers funds between accounts")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transfer successful",
                    content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data or insufficient funds"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<TransactionResponse> transfer(
            @Valid @RequestBody TransferRequest request) {
        TransactionResponse response = accountService.transfer(request);
        return ResponseEntity.ok(response);
    }
}
