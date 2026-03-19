package com.accountservice.service;

import com.accountservice.dto.TransactionResponse;
import com.accountservice.exception.AccountNotFoundException;
import com.accountservice.model.Transaction;
import com.accountservice.repository.AccountRepository;
import com.accountservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    /**
     * Records a transaction
     */
    @Override
    public Transaction recordTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    /**
     * Retrieves all transactions for an account
     */
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAccountTransactions(Long accountId) {
        validateAccountExists(accountId);

        List<Transaction> transactions = transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
        return transactions.stream()
                .map(this::mapTransactionToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves transactions by type
     */
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByType(Long accountId, Transaction.TransactionType type) {
        validateAccountExists(accountId);

        List<Transaction> transactions = transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
        return transactions.stream()
                .filter(t -> t.getType() == type)
                .map(this::mapTransactionToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Validates that an account exists by its ID
     * @param accountId the account ID to validate
     * @throws AccountNotFoundException if the account does not exist
     */
    private void validateAccountExists(Long accountId) {
        if (accountId == null || !accountRepository.findById(accountId).isPresent()) {
            throw new AccountNotFoundException(accountId);
        }
    }

    private TransactionResponse mapTransactionToResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .type(transaction.getType().toString())
                .amount(transaction.getAmount())
                .balanceBefore(transaction.getBalanceBefore())
                .balanceAfter(transaction.getBalanceAfter())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
