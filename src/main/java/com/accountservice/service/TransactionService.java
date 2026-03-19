package com.accountservice.service;

import com.accountservice.dto.TransactionResponse;
import com.accountservice.model.Transaction;

import java.util.List;

public interface TransactionService {

    Transaction recordTransaction(Transaction transaction);
    List<TransactionResponse> getAccountTransactions(Long accountId);
    List<TransactionResponse> getTransactionsByType(Long accountId, Transaction.TransactionType type);
}
