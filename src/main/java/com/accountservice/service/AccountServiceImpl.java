package com.accountservice.service;

import com.accountservice.config.AppConstants;
import com.accountservice.dto.AccountResponse;
import com.accountservice.dto.CreateAccountRequest;
import com.accountservice.dto.FundsRequest;
import com.accountservice.dto.TransactionResponse;
import com.accountservice.exception.AccountNotFoundException;
import com.accountservice.exception.DuplicateEmailException;
import com.accountservice.exception.InsufficientFundsException;
import com.accountservice.model.Account;
import com.accountservice.model.Transaction;
import com.accountservice.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;
    private final TransactionService transactionService;

    @Override
    public AccountResponse createAccount(CreateAccountRequest request) {
        validateEmailNotExists(request.getEmail());

        Account account = Account.builder()
                .name(request.getName())
                .email(request.getEmail())
                .balance(BigDecimal.ZERO)
                .build();

        Account savedAccount = accountRepository.save(account);
        return mapToResponse(savedAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long accountId) {
        Account account = validateAccountExists(accountId);
        return mapToResponse(account);
    }

    @Override
    public AccountResponse addFunds(Long accountId, FundsRequest request) {
        Account account = validateAccountExists(accountId);

        BigDecimal balanceBefore = account.getBalance();
        BigDecimal newBalance = balanceBefore.add(request.getAmount());

        account.setBalance(newBalance);
        Account updatedAccount = accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(updatedAccount)
                .type(Transaction.TransactionType.DEPOSIT)
                .amount(request.getAmount())
                .balanceBefore(balanceBefore)
                .balanceAfter(newBalance)
                .description(request.getDescription() != null ? request.getDescription() : AppConstants.TRANSACTION_DEPOSIT)
                .build();

        transactionService.recordTransaction(transaction);
        return mapToResponse(updatedAccount);
    }

    @Override
    public AccountResponse withdrawFunds(Long accountId, FundsRequest request) {
        Account account = validateAccountExists(accountId);

        BigDecimal balanceBefore = account.getBalance();
        BigDecimal newBalance = balanceBefore.subtract(request.getAmount());

        validateSufficientFunds(balanceBefore, newBalance, request.getAmount());

        account.setBalance(newBalance);
        Account updatedAccount = accountRepository.save(account);
        Transaction transaction = Transaction.builder()
                .account(updatedAccount)
                .type(Transaction.TransactionType.WITHDRAWAL)
                .amount(request.getAmount())
                .balanceBefore(balanceBefore)
                .balanceAfter(newBalance)
                .description(request.getDescription() != null ? request.getDescription() : AppConstants.TRANSACTION_WITHDRAWAL)
                .build();

        transactionService.recordTransaction(transaction);
        return mapToResponse(updatedAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAccountHistory(Long accountId) {
        return transactionService.getAccountTransactions(accountId);
    }

    private Account validateAccountExists(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    private void validateEmailNotExists(String email) {
        if (accountRepository.findByEmail(email).isPresent()) {
            throw new DuplicateEmailException(email);
        }
    }

    private void validateSufficientFunds(BigDecimal balanceBefore, BigDecimal newBalance, BigDecimal withdrawalAmount) {
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException(
                    String.format(AppConstants.INSUFFICIENT_FUNDS, balanceBefore, withdrawalAmount)
            );
        }
    }

    private AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .name(account.getName())
                .email(account.getEmail())
                .balance(account.getBalance())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}
