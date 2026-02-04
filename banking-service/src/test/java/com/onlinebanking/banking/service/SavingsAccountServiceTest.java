package com.onlinebanking.banking.service;

import com.onlinebanking.banking.client.TransactionServiceClient;
import com.onlinebanking.banking.dto.DepositRequest;
import com.onlinebanking.banking.dto.OpenAccountRequest;
import com.onlinebanking.banking.dto.WithdrawRequest;
import com.onlinebanking.banking.entity.SavingsAccount;
import com.onlinebanking.banking.repository.SavingsAccountRepository;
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
class SavingsAccountServiceTest {

    @Mock
    private SavingsAccountRepository savingsAccountRepository;

    @Mock
    private TransactionServiceClient transactionServiceClient;

    @InjectMocks
    private SavingsAccountService savingsAccountService;

    private SavingsAccount testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new SavingsAccount();
        testAccount.setId(1L);
        testAccount.setAccountNumber("SAV12345678");
        testAccount.setCustomerName("Test User");
        testAccount.setBalance(new BigDecimal("1000.00"));
        testAccount.setInterestRate(new BigDecimal("0.0250"));
        testAccount.setUserId(1L);
        testAccount.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void openAccount_Success() {
        OpenAccountRequest request = new OpenAccountRequest(1L, "Test User", new BigDecimal("500.00"));

        when(savingsAccountRepository.existsByUserId(1L)).thenReturn(false);
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(invocation -> {
            SavingsAccount account = invocation.getArgument(0);
            account.setId(1L);
            account.setCreatedAt(LocalDateTime.now());
            return account;
        });

        AccountDto result = savingsAccountService.openAccount(request);

        assertNotNull(result);
        assertEquals("Test User", result.customerName());
        assertEquals(new BigDecimal("500.00"), result.balance());
        assertEquals("SAVINGS", result.accountType());
        verify(savingsAccountRepository).save(any(SavingsAccount.class));
    }

    @Test
    void openAccount_DuplicateUser_ThrowsException() {
        OpenAccountRequest request = new OpenAccountRequest(1L, "Test User", new BigDecimal("500.00"));

        when(savingsAccountRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> savingsAccountService.openAccount(request));
        verify(savingsAccountRepository, never()).save(any(SavingsAccount.class));
    }

    @Test
    void deposit_Success() {
        DepositRequest request = new DepositRequest("SAV12345678", new BigDecimal("200.00"), 1L);

        when(savingsAccountRepository.findByAccountNumber("SAV12345678")).thenReturn(Optional.of(testAccount));
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountDto result = savingsAccountService.deposit(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("1200.00"), result.balance());
        verify(savingsAccountRepository).save(any(SavingsAccount.class));
    }

    @Test
    void withdraw_Success() {
        WithdrawRequest request = new WithdrawRequest("SAV12345678", new BigDecimal("200.00"), 1L);

        when(savingsAccountRepository.findByAccountNumber("SAV12345678")).thenReturn(Optional.of(testAccount));
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountDto result = savingsAccountService.withdraw(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("800.00"), result.balance());
        verify(savingsAccountRepository).save(any(SavingsAccount.class));
    }

    @Test
    void withdraw_InsufficientFunds_ThrowsException() {
        WithdrawRequest request = new WithdrawRequest("SAV12345678", new BigDecimal("2000.00"), 1L);

        when(savingsAccountRepository.findByAccountNumber("SAV12345678")).thenReturn(Optional.of(testAccount));

        assertThrows(InsufficientFundsException.class, () -> savingsAccountService.withdraw(request));
        verify(savingsAccountRepository, never()).save(any(SavingsAccount.class));
    }

    @Test
    void calculateInterest_Success() {
        when(savingsAccountRepository.findByAccountNumber("SAV12345678")).thenReturn(Optional.of(testAccount));

        BigDecimal interest = savingsAccountService.calculateInterest("SAV12345678");

        assertNotNull(interest);
        assertEquals(0, new BigDecimal("25").compareTo(interest));
    }

    @Test
    void getBalance_Success() {
        when(savingsAccountRepository.findByAccountNumber("SAV12345678")).thenReturn(Optional.of(testAccount));

        AccountDto result = savingsAccountService.getBalance("SAV12345678");

        assertNotNull(result);
        assertEquals(new BigDecimal("1000.00"), result.balance());
        assertEquals("SAV12345678", result.accountNumber());
        assertNotNull(result.interestRate());
    }
}
