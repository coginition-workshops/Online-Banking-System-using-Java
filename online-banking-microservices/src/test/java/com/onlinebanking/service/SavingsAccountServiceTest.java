package com.onlinebanking.service;

import com.onlinebanking.dto.BalanceResponse;
import com.onlinebanking.dto.InterestResponse;
import com.onlinebanking.dto.SavingsAccountResponse;
import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.entity.SavingsAccount;
import com.onlinebanking.entity.Transaction;
import com.onlinebanking.entity.User;
import com.onlinebanking.exception.InsufficientFundsException;
import com.onlinebanking.exception.ResourceNotFoundException;
import com.onlinebanking.repository.SavingsAccountRepository;
import com.onlinebanking.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SavingsAccountServiceTest {

    @Mock
    private SavingsAccountRepository savingsAccountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserService userService;

    private SavingsAccountService savingsAccountService;

    private User testUser;

    @BeforeEach
    void setUp() {
        savingsAccountService = new SavingsAccountService(
                savingsAccountRepository, transactionRepository, userService);
        
        testUser = new User("testuser", "encodedPassword", "Test User");
        testUser.setId(1L);
    }

    @Test
    void openAccount_WithInitialDeposit_ShouldCreateAccountAndRecordTransaction() {
        BigDecimal initialDeposit = new BigDecimal("1000.00");
        BigDecimal interestRate = new BigDecimal("0.0300");
        
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(savingsAccountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(invocation -> {
            SavingsAccount account = invocation.getArgument(0);
            account.setId(1L);
            return account;
        });
        when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            return transaction;
        });

        SavingsAccountResponse response = savingsAccountService.openAccount("testuser", initialDeposit, interestRate);

        assertNotNull(response);
        assertEquals("Test User", response.customerName());
        assertEquals(initialDeposit, response.balance());
        assertEquals(interestRate, response.interestRate());
        verify(savingsAccountRepository).save(any(SavingsAccount.class));
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void openAccount_WithZeroDeposit_ShouldCreateAccountWithoutTransaction() {
        BigDecimal initialDeposit = BigDecimal.ZERO;
        
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(savingsAccountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(invocation -> {
            SavingsAccount account = invocation.getArgument(0);
            account.setId(1L);
            return account;
        });

        SavingsAccountResponse response = savingsAccountService.openAccount("testuser", initialDeposit, null);

        assertNotNull(response);
        assertEquals(BigDecimal.ZERO, response.balance());
        verify(savingsAccountRepository).save(any(SavingsAccount.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void deposit_WithValidAccount_ShouldIncreaseBalanceAndRecordTransaction() {
        BigDecimal depositAmount = new BigDecimal("500.00");
        SavingsAccount account = new SavingsAccount("SAV123", "Test User", 
                new BigDecimal("1000.00"), new BigDecimal("0.0250"), testUser);
        account.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(savingsAccountRepository.findByUserAndAccountNumber(testUser, "SAV123"))
                .thenReturn(Optional.of(account));
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenReturn(account);
        when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            return transaction;
        });

        TransactionResponse response = savingsAccountService.deposit("testuser", "SAV123", depositAmount);

        assertNotNull(response);
        assertEquals("DEPOSIT", response.transactionType());
        assertEquals(depositAmount, response.amount());
        assertEquals(new BigDecimal("1500.00"), account.getBalance());
    }

    @Test
    void withdraw_WithSufficientFunds_ShouldDecreaseBalanceAndRecordTransaction() {
        BigDecimal withdrawAmount = new BigDecimal("300.00");
        SavingsAccount account = new SavingsAccount("SAV123", "Test User", 
                new BigDecimal("1000.00"), new BigDecimal("0.0250"), testUser);
        account.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(savingsAccountRepository.findByUserAndAccountNumber(testUser, "SAV123"))
                .thenReturn(Optional.of(account));
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenReturn(account);
        when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            return transaction;
        });

        TransactionResponse response = savingsAccountService.withdraw("testuser", "SAV123", withdrawAmount);

        assertNotNull(response);
        assertEquals("WITHDRAW", response.transactionType());
        assertEquals(withdrawAmount, response.amount());
        assertEquals(new BigDecimal("700.00"), account.getBalance());
    }

    @Test
    void withdraw_WithInsufficientFunds_ShouldThrowInsufficientFundsException() {
        BigDecimal withdrawAmount = new BigDecimal("1500.00");
        SavingsAccount account = new SavingsAccount("SAV123", "Test User", 
                new BigDecimal("1000.00"), new BigDecimal("0.0250"), testUser);
        account.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(savingsAccountRepository.findByUserAndAccountNumber(testUser, "SAV123"))
                .thenReturn(Optional.of(account));

        assertThrows(InsufficientFundsException.class, 
                () -> savingsAccountService.withdraw("testuser", "SAV123", withdrawAmount));
        verify(savingsAccountRepository, never()).save(any(SavingsAccount.class));
    }

    @Test
    void getBalance_WithValidAccount_ShouldReturnBalance() {
        SavingsAccount account = new SavingsAccount("SAV123", "Test User", 
                new BigDecimal("1000.00"), new BigDecimal("0.0250"), testUser);
        account.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(savingsAccountRepository.findByUserAndAccountNumber(testUser, "SAV123"))
                .thenReturn(Optional.of(account));

        BalanceResponse response = savingsAccountService.getBalance("testuser", "SAV123");

        assertNotNull(response);
        assertEquals("SAV123", response.accountNumber());
        assertEquals(new BigDecimal("1000.00"), response.balance());
    }

    @Test
    void calculateAndApplyInterest_ShouldApplyInterestAndRecordTransaction() {
        SavingsAccount account = new SavingsAccount("SAV123", "Test User", 
                new BigDecimal("1000.00"), new BigDecimal("0.0250"), testUser);
        account.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(savingsAccountRepository.findByUserAndAccountNumber(testUser, "SAV123"))
                .thenReturn(Optional.of(account));
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenReturn(account);
        when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            return transaction;
        });

        InterestResponse response = savingsAccountService.calculateAndApplyInterest("testuser", "SAV123");

        assertNotNull(response);
        assertEquals("SAV123", response.accountNumber());
        assertEquals(new BigDecimal("1000.00"), response.previousBalance());
        assertEquals(new BigDecimal("25.0000"), response.interestEarned());
        assertEquals(new BigDecimal("1025.0000"), response.newBalance());
        assertEquals(new BigDecimal("0.0250"), response.interestRate());
    }

    @Test
    void getAccounts_ShouldReturnAllUserAccounts() {
        SavingsAccount account1 = new SavingsAccount("SAV123", "Test User", 
                new BigDecimal("1000.00"), new BigDecimal("0.0250"), testUser);
        account1.setId(1L);
        SavingsAccount account2 = new SavingsAccount("SAV456", "Test User", 
                new BigDecimal("2000.00"), new BigDecimal("0.0300"), testUser);
        account2.setId(2L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(savingsAccountRepository.findByUser(testUser)).thenReturn(Arrays.asList(account1, account2));

        List<SavingsAccountResponse> accounts = savingsAccountService.getAccounts("testuser");

        assertNotNull(accounts);
        assertEquals(2, accounts.size());
    }

    @Test
    void getAccount_WithNonExistingAccount_ShouldThrowResourceNotFoundException() {
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(savingsAccountRepository.findByUserAndAccountNumber(testUser, "INVALID"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
                () -> savingsAccountService.getAccount("testuser", "INVALID"));
    }
}
