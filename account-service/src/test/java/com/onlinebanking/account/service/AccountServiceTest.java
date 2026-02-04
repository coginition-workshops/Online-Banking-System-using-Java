package com.onlinebanking.account.service;

import com.onlinebanking.account.dto.CheckingAccountResponse;
import com.onlinebanking.account.dto.DepositRequest;
import com.onlinebanking.account.dto.OpenCheckingAccountRequest;
import com.onlinebanking.account.dto.OpenSavingsAccountRequest;
import com.onlinebanking.account.dto.SavingsAccountResponse;
import com.onlinebanking.account.dto.TransactionResponse;
import com.onlinebanking.account.dto.TransferRequest;
import com.onlinebanking.account.dto.WithdrawRequest;
import com.onlinebanking.account.entity.CheckingAccount;
import com.onlinebanking.account.entity.SavingsAccount;
import com.onlinebanking.account.entity.Transaction;
import com.onlinebanking.account.exception.AccountNotFoundException;
import com.onlinebanking.account.exception.InsufficientFundsException;
import com.onlinebanking.account.exception.InvalidTransactionException;
import com.onlinebanking.account.repository.CheckingAccountRepository;
import com.onlinebanking.account.repository.SavingsAccountRepository;
import com.onlinebanking.account.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private CheckingAccountRepository checkingAccountRepository;

    @Mock
    private SavingsAccountRepository savingsAccountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountService accountService;

    private static final String CUSTOMER_ID = "CUST001";
    private static final String CUSTOMER_NAME = "John Doe";

    @Nested
    @DisplayName("Open Checking Account Tests")
    class OpenCheckingAccountTests {

        @Test
        @DisplayName("Should successfully open a checking account with initial deposit")
        void shouldOpenCheckingAccountWithInitialDeposit() {
            OpenCheckingAccountRequest request = new OpenCheckingAccountRequest(
                    CUSTOMER_ID, CUSTOMER_NAME, new BigDecimal("1000.00")
            );

            when(checkingAccountRepository.existsByAccountNumber(anyString())).thenReturn(false);
            when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> {
                CheckingAccount account = invocation.getArgument(0);
                account.setId(1L);
                return account;
            });
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

            CheckingAccountResponse response = accountService.openCheckingAccount(request);

            assertThat(response).isNotNull();
            assertThat(response.customerName()).isEqualTo(CUSTOMER_NAME);
            assertThat(response.customerId()).isEqualTo(CUSTOMER_ID);
            assertThat(response.balance()).isEqualByComparingTo(new BigDecimal("1000.00"));
            assertThat(response.accountNumber()).startsWith("CHK-");

            verify(checkingAccountRepository).save(any(CheckingAccount.class));
            verify(transactionRepository).save(any(Transaction.class));
        }

        @Test
        @DisplayName("Should open checking account with zero initial deposit without creating transaction")
        void shouldOpenCheckingAccountWithZeroDeposit() {
            OpenCheckingAccountRequest request = new OpenCheckingAccountRequest(
                    CUSTOMER_ID, CUSTOMER_NAME, BigDecimal.ZERO
            );

            when(checkingAccountRepository.existsByAccountNumber(anyString())).thenReturn(false);
            when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> {
                CheckingAccount account = invocation.getArgument(0);
                account.setId(1L);
                return account;
            });

            CheckingAccountResponse response = accountService.openCheckingAccount(request);

            assertThat(response).isNotNull();
            assertThat(response.balance()).isEqualByComparingTo(BigDecimal.ZERO);

            verify(checkingAccountRepository).save(any(CheckingAccount.class));
            verify(transactionRepository, never()).save(any(Transaction.class));
        }
    }

    @Nested
    @DisplayName("Open Savings Account Tests")
    class OpenSavingsAccountTests {

        @Test
        @DisplayName("Should successfully open a savings account with initial deposit")
        void shouldOpenSavingsAccountWithInitialDeposit() {
            OpenSavingsAccountRequest request = new OpenSavingsAccountRequest(
                    CUSTOMER_ID, CUSTOMER_NAME, new BigDecimal("2000.00"), new BigDecimal("0.03")
            );

            when(savingsAccountRepository.existsByAccountNumber(anyString())).thenReturn(false);
            when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(invocation -> {
                SavingsAccount account = invocation.getArgument(0);
                account.setId(1L);
                return account;
            });
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

            SavingsAccountResponse response = accountService.openSavingsAccount(request);

            assertThat(response).isNotNull();
            assertThat(response.customerName()).isEqualTo(CUSTOMER_NAME);
            assertThat(response.customerId()).isEqualTo(CUSTOMER_ID);
            assertThat(response.balance()).isEqualByComparingTo(new BigDecimal("2000.00"));
            assertThat(response.interestRate()).isEqualByComparingTo(new BigDecimal("0.03"));
            assertThat(response.accountNumber()).startsWith("SAV-");

            verify(savingsAccountRepository).save(any(SavingsAccount.class));
            verify(transactionRepository).save(any(Transaction.class));
        }

        @Test
        @DisplayName("Should open savings account with default interest rate when not provided")
        void shouldOpenSavingsAccountWithDefaultInterestRate() {
            OpenSavingsAccountRequest request = new OpenSavingsAccountRequest(
                    CUSTOMER_ID, CUSTOMER_NAME, new BigDecimal("1000.00"), null
            );

            when(savingsAccountRepository.existsByAccountNumber(anyString())).thenReturn(false);
            when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(invocation -> {
                SavingsAccount account = invocation.getArgument(0);
                account.setId(1L);
                return account;
            });
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

            SavingsAccountResponse response = accountService.openSavingsAccount(request);

            assertThat(response).isNotNull();
            assertThat(response.interestRate()).isEqualByComparingTo(new BigDecimal("0.0250"));
        }
    }

    @Nested
    @DisplayName("Deposit Tests")
    class DepositTests {

        @Test
        @DisplayName("Should successfully deposit to checking account")
        void shouldDepositToCheckingAccount() {
            String accountNumber = "CHK-1234567890";
            CheckingAccount account = CheckingAccount.builder()
                    .id(1L)
                    .accountNumber(accountNumber)
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("500.00"))
                    .build();

            DepositRequest request = new DepositRequest(CUSTOMER_ID, new BigDecimal("200.00"));

            when(checkingAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.of(account));
            when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

            TransactionResponse response = accountService.deposit(accountNumber, request);

            assertThat(response).isNotNull();
            assertThat(response.transactionType()).isEqualTo("DEPOSIT");
            assertThat(response.amount()).isEqualByComparingTo(new BigDecimal("200.00"));

            ArgumentCaptor<CheckingAccount> accountCaptor = ArgumentCaptor.forClass(CheckingAccount.class);
            verify(checkingAccountRepository).save(accountCaptor.capture());
            assertThat(accountCaptor.getValue().getBalance()).isEqualByComparingTo(new BigDecimal("700.00"));
        }

        @Test
        @DisplayName("Should successfully deposit to savings account")
        void shouldDepositToSavingsAccount() {
            String accountNumber = "SAV-1234567890";
            SavingsAccount account = SavingsAccount.builder()
                    .id(1L)
                    .accountNumber(accountNumber)
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("1000.00"))
                    .build();

            DepositRequest request = new DepositRequest(CUSTOMER_ID, new BigDecimal("500.00"));

            when(checkingAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.empty());
            when(savingsAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.of(account));
            when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

            TransactionResponse response = accountService.deposit(accountNumber, request);

            assertThat(response).isNotNull();
            assertThat(response.transactionType()).isEqualTo("DEPOSIT");

            ArgumentCaptor<SavingsAccount> accountCaptor = ArgumentCaptor.forClass(SavingsAccount.class);
            verify(savingsAccountRepository).save(accountCaptor.capture());
            assertThat(accountCaptor.getValue().getBalance()).isEqualByComparingTo(new BigDecimal("1500.00"));
        }

        @Test
        @DisplayName("Should throw AccountNotFoundException when account does not exist")
        void shouldThrowExceptionWhenAccountNotFound() {
            String accountNumber = "CHK-NONEXISTENT";
            DepositRequest request = new DepositRequest(CUSTOMER_ID, new BigDecimal("100.00"));

            when(checkingAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.empty());
            when(savingsAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> accountService.deposit(accountNumber, request))
                    .isInstanceOf(AccountNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Withdraw Tests")
    class WithdrawTests {

        @Test
        @DisplayName("Should successfully withdraw from checking account")
        void shouldWithdrawFromCheckingAccount() {
            String accountNumber = "CHK-1234567890";
            CheckingAccount account = CheckingAccount.builder()
                    .id(1L)
                    .accountNumber(accountNumber)
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("1000.00"))
                    .build();

            WithdrawRequest request = new WithdrawRequest(CUSTOMER_ID, new BigDecimal("300.00"));

            when(checkingAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.of(account));
            when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

            TransactionResponse response = accountService.withdraw(accountNumber, request);

            assertThat(response).isNotNull();
            assertThat(response.transactionType()).isEqualTo("WITHDRAWAL");
            assertThat(response.amount()).isEqualByComparingTo(new BigDecimal("300.00"));

            ArgumentCaptor<CheckingAccount> accountCaptor = ArgumentCaptor.forClass(CheckingAccount.class);
            verify(checkingAccountRepository).save(accountCaptor.capture());
            assertThat(accountCaptor.getValue().getBalance()).isEqualByComparingTo(new BigDecimal("700.00"));
        }

        @Test
        @DisplayName("Should throw InsufficientFundsException when balance is insufficient")
        void shouldThrowExceptionWhenInsufficientFunds() {
            String accountNumber = "CHK-1234567890";
            CheckingAccount account = CheckingAccount.builder()
                    .id(1L)
                    .accountNumber(accountNumber)
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("100.00"))
                    .build();

            WithdrawRequest request = new WithdrawRequest(CUSTOMER_ID, new BigDecimal("500.00"));

            when(checkingAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.of(account));

            assertThatThrownBy(() -> accountService.withdraw(accountNumber, request))
                    .isInstanceOf(InsufficientFundsException.class)
                    .hasMessageContaining("Insufficient funds");
        }
    }

    @Nested
    @DisplayName("Transfer Tests")
    class TransferTests {

        @Test
        @DisplayName("Should successfully transfer between checking accounts")
        void shouldTransferBetweenCheckingAccounts() {
            String fromAccountNumber = "CHK-1111111111";
            String toAccountNumber = "CHK-2222222222";

            CheckingAccount fromAccount = CheckingAccount.builder()
                    .id(1L)
                    .accountNumber(fromAccountNumber)
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("1000.00"))
                    .build();

            CheckingAccount toAccount = CheckingAccount.builder()
                    .id(2L)
                    .accountNumber(toAccountNumber)
                    .customerId("CUST002")
                    .customerName("Jane Doe")
                    .balance(new BigDecimal("500.00"))
                    .build();

            TransferRequest request = new TransferRequest(
                    CUSTOMER_ID, fromAccountNumber, "CHECKING",
                    toAccountNumber, "CHECKING", new BigDecimal("300.00")
            );

            when(checkingAccountRepository.findByAccountNumber(fromAccountNumber)).thenReturn(Optional.of(fromAccount));
            when(checkingAccountRepository.findByAccountNumber(toAccountNumber)).thenReturn(Optional.of(toAccount));
            when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

            TransactionResponse response = accountService.transfer(request);

            assertThat(response).isNotNull();
            assertThat(response.transactionType()).isEqualTo("TRANSFER");
            assertThat(response.amount()).isEqualByComparingTo(new BigDecimal("300.00"));
            assertThat(response.fromAccount()).isEqualTo(fromAccountNumber);
            assertThat(response.toAccount()).isEqualTo(toAccountNumber);

            verify(checkingAccountRepository, times(3)).findByAccountNumber(anyString());
            verify(checkingAccountRepository, times(2)).save(any(CheckingAccount.class));
        }

        @Test
        @DisplayName("Should successfully transfer from checking to savings")
        void shouldTransferFromCheckingToSavings() {
            String fromAccountNumber = "CHK-1111111111";
            String toAccountNumber = "SAV-2222222222";

            CheckingAccount fromAccount = CheckingAccount.builder()
                    .id(1L)
                    .accountNumber(fromAccountNumber)
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("1000.00"))
                    .build();

            SavingsAccount toAccount = SavingsAccount.builder()
                    .id(2L)
                    .accountNumber(toAccountNumber)
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("500.00"))
                    .build();

            TransferRequest request = new TransferRequest(
                    CUSTOMER_ID, fromAccountNumber, "CHECKING",
                    toAccountNumber, "SAVINGS", new BigDecimal("200.00")
            );

            when(checkingAccountRepository.findByAccountNumber(fromAccountNumber)).thenReturn(Optional.of(fromAccount));
            when(savingsAccountRepository.findByAccountNumber(toAccountNumber)).thenReturn(Optional.of(toAccount));
            when(checkingAccountRepository.save(any(CheckingAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(savingsAccountRepository.save(any(SavingsAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

            TransactionResponse response = accountService.transfer(request);

            assertThat(response).isNotNull();
            assertThat(response.transactionType()).isEqualTo("TRANSFER");
        }

        @Test
        @DisplayName("Should throw InvalidTransactionException when transferring to same account")
        void shouldThrowExceptionWhenTransferringToSameAccount() {
            String accountNumber = "CHK-1111111111";

            TransferRequest request = new TransferRequest(
                    CUSTOMER_ID, accountNumber, "CHECKING",
                    accountNumber, "CHECKING", new BigDecimal("100.00")
            );

            assertThatThrownBy(() -> accountService.transfer(request))
                    .isInstanceOf(InvalidTransactionException.class)
                    .hasMessageContaining("Cannot transfer to the same account");
        }

        @Test
        @DisplayName("Should throw InsufficientFundsException when source account has insufficient funds")
        void shouldThrowExceptionWhenSourceHasInsufficientFunds() {
            String fromAccountNumber = "CHK-1111111111";
            String toAccountNumber = "CHK-2222222222";

            CheckingAccount fromAccount = CheckingAccount.builder()
                    .id(1L)
                    .accountNumber(fromAccountNumber)
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("100.00"))
                    .build();

            TransferRequest request = new TransferRequest(
                    CUSTOMER_ID, fromAccountNumber, "CHECKING",
                    toAccountNumber, "CHECKING", new BigDecimal("500.00")
            );

            when(checkingAccountRepository.findByAccountNumber(fromAccountNumber)).thenReturn(Optional.of(fromAccount));

            assertThatThrownBy(() -> accountService.transfer(request))
                    .isInstanceOf(InsufficientFundsException.class);
        }
    }

    @Nested
    @DisplayName("Account Overview Tests")
    class AccountOverviewTests {

        @Test
        @DisplayName("Should return account overview with all accounts")
        void shouldReturnAccountOverview() {
            CheckingAccount checkingAccount = CheckingAccount.builder()
                    .id(1L)
                    .accountNumber("CHK-1234567890")
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("1000.00"))
                    .build();

            SavingsAccount savingsAccount = SavingsAccount.builder()
                    .id(2L)
                    .accountNumber("SAV-1234567890")
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("2000.00"))
                    .interestRate(new BigDecimal("0.025"))
                    .build();

            when(checkingAccountRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(List.of(checkingAccount));
            when(savingsAccountRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(List.of(savingsAccount));

            var response = accountService.getAccountOverview(CUSTOMER_ID);

            assertThat(response).isNotNull();
            assertThat(response.customerId()).isEqualTo(CUSTOMER_ID);
            assertThat(response.checkingAccounts()).hasSize(1);
            assertThat(response.savingsAccounts()).hasSize(1);
        }

        @Test
        @DisplayName("Should return empty lists when customer has no accounts")
        void shouldReturnEmptyListsWhenNoAccounts() {
            when(checkingAccountRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(List.of());
            when(savingsAccountRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(List.of());

            var response = accountService.getAccountOverview(CUSTOMER_ID);

            assertThat(response).isNotNull();
            assertThat(response.checkingAccounts()).isEmpty();
            assertThat(response.savingsAccounts()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Get Balance Tests")
    class GetBalanceTests {

        @Test
        @DisplayName("Should return balance for checking account")
        void shouldReturnBalanceForCheckingAccount() {
            String accountNumber = "CHK-1234567890";
            CheckingAccount account = CheckingAccount.builder()
                    .id(1L)
                    .accountNumber(accountNumber)
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("1500.00"))
                    .build();

            when(checkingAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.of(account));

            var response = accountService.getBalance(accountNumber);

            assertThat(response).isNotNull();
            assertThat(response.accountNumber()).isEqualTo(accountNumber);
            assertThat(response.accountType()).isEqualTo("CHECKING");
            assertThat(response.balance()).isEqualByComparingTo(new BigDecimal("1500.00"));
        }

        @Test
        @DisplayName("Should return balance for savings account")
        void shouldReturnBalanceForSavingsAccount() {
            String accountNumber = "SAV-1234567890";
            SavingsAccount account = SavingsAccount.builder()
                    .id(1L)
                    .accountNumber(accountNumber)
                    .customerId(CUSTOMER_ID)
                    .customerName(CUSTOMER_NAME)
                    .balance(new BigDecimal("2500.00"))
                    .build();

            when(checkingAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.empty());
            when(savingsAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.of(account));

            var response = accountService.getBalance(accountNumber);

            assertThat(response).isNotNull();
            assertThat(response.accountNumber()).isEqualTo(accountNumber);
            assertThat(response.accountType()).isEqualTo("SAVINGS");
            assertThat(response.balance()).isEqualByComparingTo(new BigDecimal("2500.00"));
        }

        @Test
        @DisplayName("Should throw AccountNotFoundException when account does not exist")
        void shouldThrowExceptionWhenAccountNotFoundForBalance() {
            String accountNumber = "CHK-NONEXISTENT";

            when(checkingAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.empty());
            when(savingsAccountRepository.findByAccountNumber(accountNumber)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> accountService.getBalance(accountNumber))
                    .isInstanceOf(AccountNotFoundException.class);
        }
    }
}
