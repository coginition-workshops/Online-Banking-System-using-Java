package com.onlinebanking.banking.controller;

import com.onlinebanking.banking.dto.AccountOverviewResponse;
import com.onlinebanking.banking.service.CheckingAccountService;
import com.onlinebanking.banking.service.SavingsAccountService;
import com.onlinebanking.common.dto.AccountDto;
import com.onlinebanking.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@Tag(name = "Account Overview", description = "Account overview operations")
public class AccountOverviewController {

    private final CheckingAccountService checkingAccountService;
    private final SavingsAccountService savingsAccountService;

    public AccountOverviewController(CheckingAccountService checkingAccountService,
                                      SavingsAccountService savingsAccountService) {
        this.checkingAccountService = checkingAccountService;
        this.savingsAccountService = savingsAccountService;
    }

    @GetMapping("/overview/{userId}")
    @Operation(summary = "Get account overview for a user")
    public ResponseEntity<ApiResponse<AccountOverviewResponse>> getAccountOverview(@PathVariable Long userId) {
        List<AccountDto> checkingAccounts = checkingAccountService.getAllAccountsByUserId(userId);
        List<AccountDto> savingsAccounts = savingsAccountService.getAllAccountsByUserId(userId);
        
        AccountOverviewResponse overview = new AccountOverviewResponse(checkingAccounts, savingsAccounts);
        return ResponseEntity.ok(ApiResponse.success(overview));
    }
}
