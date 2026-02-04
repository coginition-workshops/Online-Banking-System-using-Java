package com.onlinebanking.banking.service;

import com.onlinebanking.banking.client.TransactionServiceClient;
import com.onlinebanking.banking.dto.DepositRequest;
import com.onlinebanking.banking.dto.OpenAccountRequest;
import com.onlinebanking.banking.dto.WithdrawRequest;
import com.onlinebanking.banking.entity.CheckingAccount;
import com.onlinebanking.banking.repository.CheckingAccountRepository;
import com.onlinebanking.common.dto.AccountDto;
import com.onlinebanking.common.exception.AccountNotFoundException;
import com.onlinebanking.common.exception.DuplicateResourceException;
import com.onlinebanking.common.exception.InsufficientFundsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckingAccountServiceTest {

    @Mock
    private CheckingAccountRepository checkingAccountRepository;

    @Mock
    private TransactionServiceClient transactionServiceClient;

    @InjectMocks
    private CheckingAccountService checkingAccountService;

    private CheckingAccount testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new CheckingAccount();
        testAccount.setId(1L);
        testAccount.setAccountNumber("CHK12345678");
        testAccount.setCustomerName("Test User");
        testAccount.setBalance(new BigDecimal("1000.00"));
        testAccount.setUserId(1L);
        testAccount.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void openAccount_Success() {
        OpenAccountRequest request = new OpenAccountRequest(1L, "Test User", new BigDecimal("500.00"));

        when(checkingAccountRepository.existsByUserId(1L)).thenReturn(false);
        when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> {
            CheckingAccount account = invocation.getArgument(0);
            account.setId(1L);
            account.setCreatedAt(LocalDateTime.now());
            return account;
        });

        AccountDto result = checkingAccountService.openAccount(request);

        assertNotNull(result);
        assertEquals("Test User", result.customerName());
        assertEquals(new BigDecimal("500.00"), result.balance());
        assertEquals("CHECKING", result.accountType());
        verify(checkingAccountRepository).save(any(CheckingAccount.class));
    }

    @Test
    void openAccount_DuplicateUser_ThrowsException() {
        OpenAccountRequest request = new OpenAccountRequest(1L, "Test User", new BigDecimal("500.00"));

        when(checkingAccountRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> checkingAccountService.openAccount(request));
        verify(checkingAccountRepository, never()).save(any(CheckingAccount.class));
    }

    @Test
    void deposit_Success() {
        DepositRequest request = new DepositRequest("CHK12345678", new BigDecimal("200.00"), 1L);

        when(checkingAccountRepository.findByAccountNumber("CHK12345678")).thenReturn(Optional.of(testAccount));
        when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountDto result = checkingAccountService.deposit(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("1200.00"), result.balance());
        verify(checkingAccountRepository).save(any(CheckingAccount.class));
    }

    @Test
    void deposit_AccountNotFound_ThrowsException() {
        DepositRequest request = new DepositRequest("NONEXISTENT", new BigDecimal("200.00"), 1L);

        when(checkingAccountRepository.findByAccountNumber("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> checkingAccountService.deposit(request));
    }

    @Test
    void withdraw_Success() {
        WithdrawRequest request = new WithdrawRequest("CHK12345678", new BigDecimal("200.00"), 1L);

        when(checkingAccountRepository.findByAccountNumber("CHK12345678")).thenReturn(Optional.of(testAccount));
        when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountDto result = checkingAccountService.withdraw(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("800.00"), result.balance());
        verify(checkingAccountRepository).save(any(CheckingAccount.class));
    }

    @Test
    void withdraw_InsufficientFunds_ThrowsException() {
        WithdrawRequest request = new WithdrawRequest("CHK12345678", new BigDecimal("2000.00"), 1L);

        when(checkingAccountRepository.findByAccountNumber("CHK12345678")).thenReturn(Optional.of(testAccount));

        assertThrows(InsufficientFundsException.class, () -> checkingAccountService.withdraw(request));
        verify(checkingAccountRepository, never()).save(any(CheckingAccount.class));
    }

    @Test
    void withdraw_AccountNotFound_ThrowsException() {
        WithdrawRequest request = new WithdrawRequest("NONEXISTENT", new BigDecimal("200.00"), 1L);

        when(checkingAccountRepository.findByAccountNumber("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> checkingAccountService.withdraw(request));
    }

    @Test
    void getBalance_Success() {
        when(checkingAccountRepository.findByAccountNumber("CHK12345678")).thenReturn(Optional.of(testAccount));

        AccountDto result = checkingAccountService.getBalance("CHK12345678");

        assertNotNull(result);
        assertEquals(new BigDecimal("1000.00"), result.balance());
        assertEquals("CHK12345678", result.accountNumber());
    }

    @Test
    void getBalance_AccountNotFound_ThrowsException() {
        when(checkingAccountRepository.findByAccountNumber("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> checkingAccountService.getBalance("NONEXISTENT"));
    }
}
