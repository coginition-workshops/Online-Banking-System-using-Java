package com.onlinebanking.banking.dto;

import com.onlinebanking.common.dto.AccountDto;
import java.util.List;

public record AccountOverviewResponse(
    List<AccountDto> checkingAccounts,
    List<AccountDto> savingsAccounts
) {}
