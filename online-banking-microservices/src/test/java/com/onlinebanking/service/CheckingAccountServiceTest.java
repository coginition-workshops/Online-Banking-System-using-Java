package com.onlinebanking.service;

import com.onlinebanking.dto.AccountResponse;
import com.onlinebanking.dto.BalanceResponse;
import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.entity.CheckingAccount;
import com.onlinebanking.entity.Transaction;
import com.onlinebanking.entity.User;
import com.onlinebanking.exception.InsufficientFundsException;
import com.onlinebanking.exception.ResourceNotFoundException;
import com.onlinebanking.repository.CheckingAccountRepository;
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
class CheckingAccountServiceTest {

    @Mock
    private CheckingAccountRepository checkingAccountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserService userService;

    private CheckingAccountService checkingAccountService;

    private User testUser;

    @BeforeEach
    void setUp() {
        checkingAccountService = new CheckingAccountService(
                checkingAccountRepository, transactionRepository, userService);
        
        testUser = new User("testuser", "encodedPassword", "Test User");
        testUser.setId(1L);
    }

    @Test
    void openAccount_WithInitialDeposit_ShouldCreateAccountAndRecordTransaction() {
        BigDecimal initialDeposit = new BigDecimal("1000.00");
        
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> {
            CheckingAccount account = invocation.getArgument(0);
            account.setId(1L);
            return account;
        });
        when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            return transaction;
        });

        AccountResponse response = checkingAccountService.openAccount("testuser", initialDeposit);

        assertNotNull(response);
        assertEquals("Test User", response.customerName());
        assertEquals(initialDeposit, response.balance());
        verify(checkingAccountRepository).save(any(CheckingAccount.class));
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void openAccount_WithZeroDeposit_ShouldCreateAccountWithoutTransaction() {
        BigDecimal initialDeposit = BigDecimal.ZERO;
        
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> {
            CheckingAccount account = invocation.getArgument(0);
            account.setId(1L);
            return account;
        });

        AccountResponse response = checkingAccountService.openAccount("testuser", initialDeposit);

        assertNotNull(response);
        assertEquals(BigDecimal.ZERO, response.balance());
        verify(checkingAccountRepository).save(any(CheckingAccount.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void deposit_WithValidAccount_ShouldIncreaseBalanceAndRecordTransaction() {
        BigDecimal depositAmount = new BigDecimal("500.00");
        CheckingAccount account = new CheckingAccount("CHK123", "Test User", new BigDecimal("1000.00"), testUser);
        account.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK123"))
                .thenReturn(Optional.of(account));
        when(checkingAccountRepository.save(any(CheckingAccount.class))).thenReturn(account);
        when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            return transaction;
        });

        TransactionResponse response = checkingAccountService.deposit("testuser", "CHK123", depositAmount);

        assertNotNull(response);
        assertEquals("DEPOSIT", response.transactionType());
        assertEquals(depositAmount, response.amount());
        assertEquals(new BigDecimal("1500.00"), account.getBalance());
    }

    @Test
    void deposit_WithNonExistingAccount_ShouldThrowResourceNotFoundException() {
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "INVALID"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
                () -> checkingAccountService.deposit("testuser", "INVALID", new BigDecimal("100.00")));
    }

    @Test
    void withdraw_WithSufficientFunds_ShouldDecreaseBalanceAndRecordTransaction() {
        BigDecimal withdrawAmount = new BigDecimal("300.00");
        CheckingAccount account = new CheckingAccount("CHK123", "Test User", new BigDecimal("1000.00"), testUser);
        account.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK123"))
                .thenReturn(Optional.of(account));
        when(checkingAccountRepository.save(any(CheckingAccount.class))).thenReturn(account);
        when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            return transaction;
        });

        TransactionResponse response = checkingAccountService.withdraw("testuser", "CHK123", withdrawAmount);

        assertNotNull(response);
        assertEquals("WITHDRAW", response.transactionType());
        assertEquals(withdrawAmount, response.amount());
        assertEquals(new BigDecimal("700.00"), account.getBalance());
    }

    @Test
    void withdraw_WithInsufficientFunds_ShouldThrowInsufficientFundsException() {
        BigDecimal withdrawAmount = new BigDecimal("1500.00");
        CheckingAccount account = new CheckingAccount("CHK123", "Test User", new BigDecimal("1000.00"), testUser);
        account.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK123"))
                .thenReturn(Optional.of(account));

        assertThrows(InsufficientFundsException.class, 
                () -> checkingAccountService.withdraw("testuser", "CHK123", withdrawAmount));
        verify(checkingAccountRepository, never()).save(any(CheckingAccount.class));
    }

    @Test
    void getBalance_WithValidAccount_ShouldReturnBalance() {
        CheckingAccount account = new CheckingAccount("CHK123", "Test User", new BigDecimal("1000.00"), testUser);
        account.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK123"))
                .thenReturn(Optional.of(account));

        BalanceResponse response = checkingAccountService.getBalance("testuser", "CHK123");

        assertNotNull(response);
        assertEquals("CHK123", response.accountNumber());
        assertEquals(new BigDecimal("1000.00"), response.balance());
    }

    @Test
    void getAccounts_ShouldReturnAllUserAccounts() {
        CheckingAccount account1 = new CheckingAccount("CHK123", "Test User", new BigDecimal("1000.00"), testUser);
        account1.setId(1L);
        CheckingAccount account2 = new CheckingAccount("CHK456", "Test User", new BigDecimal("2000.00"), testUser);
        account2.setId(2L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUser(testUser)).thenReturn(Arrays.asList(account1, account2));

        List<AccountResponse> accounts = checkingAccountService.getAccounts("testuser");

        assertNotNull(accounts);
        assertEquals(2, accounts.size());
    }

    @Test
    void getAccount_WithValidAccountNumber_ShouldReturnAccount() {
        CheckingAccount account = new CheckingAccount("CHK123", "Test User", new BigDecimal("1000.00"), testUser);
        account.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK123"))
                .thenReturn(Optional.of(account));

        AccountResponse response = checkingAccountService.getAccount("testuser", "CHK123");

        assertNotNull(response);
        assertEquals("CHK123", response.accountNumber());
        assertEquals(new BigDecimal("1000.00"), response.balance());
    }

    @Test
    void getAccount_WithNonExistingAccount_ShouldThrowResourceNotFoundException() {
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "INVALID"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
                () -> checkingAccountService.getAccount("testuser", "INVALID"));
    }
}
