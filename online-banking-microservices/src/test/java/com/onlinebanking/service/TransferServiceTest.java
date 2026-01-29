package com.onlinebanking.service;

import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.entity.CheckingAccount;
import com.onlinebanking.entity.SavingsAccount;
import com.onlinebanking.entity.Transaction;
import com.onlinebanking.entity.User;
import com.onlinebanking.exception.InsufficientFundsException;
import com.onlinebanking.exception.ResourceNotFoundException;
import com.onlinebanking.repository.CheckingAccountRepository;
import com.onlinebanking.repository.SavingsAccountRepository;
import com.onlinebanking.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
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
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class TransferServiceTest {

    @Mock
    private CheckingAccountRepository checkingAccountRepository;

    @Mock
    private SavingsAccountRepository savingsAccountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserService userService;

    private TransferService transferService;

    private User testUser;

    @BeforeEach
    void setUp() {
        transferService = new TransferService(
                checkingAccountRepository, savingsAccountRepository, 
                transactionRepository, userService);
        
        testUser = new User("testuser", "encodedPassword", "Test User");
        testUser.setId(1L);
    }

    @Test
    void transfer_BetweenCheckingAccounts_ShouldTransferFunds() {
        BigDecimal transferAmount = new BigDecimal("500.00");
        CheckingAccount fromAccount = new CheckingAccount("CHK123", "Test User", 
                new BigDecimal("1000.00"), testUser);
        fromAccount.setId(1L);
        CheckingAccount toAccount = new CheckingAccount("CHK456", "Test User", 
                new BigDecimal("500.00"), testUser);
        toAccount.setId(2L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK123"))
                .thenReturn(Optional.of(fromAccount));
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK456"))
                .thenReturn(Optional.of(toAccount));
        when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(i -> i.getArgument(0));
        when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            return transaction;
        });

        TransactionResponse response = transferService.transfer(
                "testuser", "CHK123", "CHK456", transferAmount);

        assertNotNull(response);
        assertEquals("TRANSFER", response.transactionType());
        assertEquals(transferAmount, response.amount());
        assertEquals("CHK123", response.fromAccount());
        assertEquals("CHK456", response.toAccount());
        assertEquals(new BigDecimal("500.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("1000.00"), toAccount.getBalance());
    }

    @Test
    void transfer_FromCheckingToSavings_ShouldTransferFunds() {
        BigDecimal transferAmount = new BigDecimal("300.00");
        CheckingAccount fromAccount = new CheckingAccount("CHK123", "Test User", 
                new BigDecimal("1000.00"), testUser);
        fromAccount.setId(1L);
        SavingsAccount toAccount = new SavingsAccount("SAV456", "Test User", 
                new BigDecimal("500.00"), new BigDecimal("0.0250"), testUser);
        toAccount.setId(2L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK123"))
                .thenReturn(Optional.of(fromAccount));
        when(savingsAccountRepository.findByUserAndAccountNumber(testUser, "SAV456"))
                .thenReturn(Optional.of(toAccount));
        when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(i -> i.getArgument(0));
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(i -> i.getArgument(0));
        when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            return transaction;
        });

        TransactionResponse response = transferService.transfer(
                "testuser", "CHK123", "SAV456", transferAmount);

        assertNotNull(response);
        assertEquals("TRANSFER", response.transactionType());
        assertEquals(new BigDecimal("700.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("800.00"), toAccount.getBalance());
    }

    @Test
    void transfer_FromSavingsToChecking_ShouldTransferFunds() {
        BigDecimal transferAmount = new BigDecimal("200.00");
        SavingsAccount fromAccount = new SavingsAccount("SAV123", "Test User", 
                new BigDecimal("1000.00"), new BigDecimal("0.0250"), testUser);
        fromAccount.setId(1L);
        CheckingAccount toAccount = new CheckingAccount("CHK456", "Test User", 
                new BigDecimal("500.00"), testUser);
        toAccount.setId(2L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(savingsAccountRepository.findByUserAndAccountNumber(testUser, "SAV123"))
                .thenReturn(Optional.of(fromAccount));
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK456"))
                .thenReturn(Optional.of(toAccount));
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(i -> i.getArgument(0));
        when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(i -> i.getArgument(0));
        when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            return transaction;
        });

        TransactionResponse response = transferService.transfer(
                "testuser", "SAV123", "CHK456", transferAmount);

        assertNotNull(response);
        assertEquals("TRANSFER", response.transactionType());
        assertEquals(new BigDecimal("800.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("700.00"), toAccount.getBalance());
    }

    @Test
    void transfer_WithInsufficientFunds_ShouldThrowInsufficientFundsException() {
        BigDecimal transferAmount = new BigDecimal("1500.00");
        CheckingAccount fromAccount = new CheckingAccount("CHK123", "Test User", 
                new BigDecimal("1000.00"), testUser);
        fromAccount.setId(1L);
        CheckingAccount toAccount = new CheckingAccount("CHK456", "Test User", 
                new BigDecimal("500.00"), testUser);
        toAccount.setId(2L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK123"))
                .thenReturn(Optional.of(fromAccount));
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK456"))
                .thenReturn(Optional.of(toAccount));

        assertThrows(InsufficientFundsException.class, 
                () -> transferService.transfer("testuser", "CHK123", "CHK456", transferAmount));
        verify(checkingAccountRepository, never()).save(any(CheckingAccount.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void transfer_WithNonExistingFromAccount_ShouldThrowResourceNotFoundException() {
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK999"))
                .thenReturn(Optional.empty());
        when(savingsAccountRepository.findByUserAndAccountNumber(testUser, "CHK999"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
                () -> transferService.transfer("testuser", "CHK999", "CHK456", new BigDecimal("100.00")));
    }

    @Test
    void transfer_WithNonExistingToAccount_ShouldThrowResourceNotFoundException() {
        CheckingAccount fromAccount = new CheckingAccount("CHK123", "Test User", 
                new BigDecimal("1000.00"), testUser);
        fromAccount.setId(1L);

        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK123"))
                .thenReturn(Optional.of(fromAccount));
        when(checkingAccountRepository.findByUserAndAccountNumber(testUser, "CHK999"))
                .thenReturn(Optional.empty());
        when(savingsAccountRepository.findByUserAndAccountNumber(testUser, "CHK999"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
                () -> transferService.transfer("testuser", "CHK123", "CHK999", new BigDecimal("100.00")));
    }
}
