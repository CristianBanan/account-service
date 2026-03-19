package com.accountservice.service;

import com.accountservice.dto.AccountResponse;
import com.accountservice.dto.CreateAccountRequest;
import com.accountservice.dto.FundsRequest;
import com.accountservice.exception.AccountNotFoundException;
import com.accountservice.exception.DuplicateEmailException;
import com.accountservice.exception.InsufficientFundsException;
import com.accountservice.model.Account;
import com.accountservice.model.Transaction;
import com.accountservice.repository.AccountRepository;
import com.accountservice.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private AccountServiceImpl accountService;

    private Account testAccount;
    private CreateAccountRequest createRequest;
    private FundsRequest fundsRequest;

    @BeforeEach
    void setUp() {
        testAccount = Account.builder()
                .id(1L)
                .name("Vasile Dan")
                .email("vasile.dan@gmail.com")
                .balance(BigDecimal.valueOf(100.00))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        createRequest = CreateAccountRequest.builder()
                .name("Ioana Popescu")
                .email("ioana.popescu@yahoo.com")
                .build();

        fundsRequest = FundsRequest.builder()
                .amount(BigDecimal.valueOf(50.00))
                .description("Test transfer")
                .build();
    }

    @Test
    void testCreateAccountSuccess() {
        when(accountRepository.findByEmail(createRequest.getEmail())).thenReturn(Optional.empty());
        when(accountRepository.save(any(Account.class))).thenReturn(Account.builder()
                .id(2L)
                .name(createRequest.getName())
                .email(createRequest.getEmail())
                .balance(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());
        AccountResponse response = accountService.createAccount(createRequest);

        assertNotNull(response);
        assertEquals(createRequest.getName(), response.getName());
        assertEquals(createRequest.getEmail(), response.getEmail());
        assertEquals(BigDecimal.ZERO, response.getBalance());
        verify(accountRepository).findByEmail(createRequest.getEmail());
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void testCreateAccountDuplicateEmail() {
        when(accountRepository.findByEmail(createRequest.getEmail())).thenReturn(Optional.of(testAccount));
        assertThrows(DuplicateEmailException.class, () -> accountService.createAccount(createRequest));
        verify(accountRepository).findByEmail(createRequest.getEmail());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testGetAccountSuccess() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        AccountResponse response = accountService.getAccount(1L);

        assertNotNull(response);
        assertEquals(testAccount.getName(), response.getName());
        assertEquals(testAccount.getEmail(), response.getEmail());
        assertEquals(testAccount.getBalance(), response.getBalance());
    }

    @Test
    void testGetAccountNotFound() {
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(AccountNotFoundException.class, () -> accountService.getAccount(999L));
    }

    @Test
    void testAddFundsSuccess() {
        Account updatedAccount = testAccount.toBuilder()
                .balance(BigDecimal.valueOf(150.00))
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(updatedAccount);

        AccountResponse response = accountService.addFunds(1L, fundsRequest);

        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(150.00), response.getBalance());
        verify(accountRepository).save(any(Account.class));
        verify(transactionService).recordTransaction(any(Transaction.class));
    }

    @Test
    void testWithdrawFundsSuccess() {
        Account updatedAccount = testAccount.toBuilder()
                .balance(BigDecimal.valueOf(50.00))
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(updatedAccount);

        AccountResponse response = accountService.withdrawFunds(1L, fundsRequest);
        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(50.00), response.getBalance());
        verify(accountRepository).save(any(Account.class));
        verify(transactionService).recordTransaction(any(Transaction.class));
    }

    @Test
    void testWithdrawFundsInsufficientFunds() {
        FundsRequest largeWithdrawal = FundsRequest.builder()
                .amount(BigDecimal.valueOf(200.00))
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        assertThrows(InsufficientFundsException.class, 
                () -> accountService.withdrawFunds(1L, largeWithdrawal));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testWithdrawFundsExactBalance() {
        FundsRequest exactWithdrawal = FundsRequest.builder()
                .amount(BigDecimal.valueOf(100.00))
                .build();

        Account updatedAccount = testAccount.toBuilder()
                .balance(BigDecimal.ZERO)
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(updatedAccount);

        AccountResponse response = accountService.withdrawFunds(1L, exactWithdrawal);

        assertNotNull(response);
        assertEquals(BigDecimal.ZERO, response.getBalance());
        verify(accountRepository).save(any(Account.class));
        verify(transactionService).recordTransaction(any(Transaction.class));
    }
}
