package com.accountservice.service;

import com.accountservice.dto.AccountResponse;
import com.accountservice.dto.CreateAccountRequest;
import com.accountservice.dto.FundsRequest;
import com.accountservice.dto.TransactionResponse;

import java.util.List;

public interface AccountService {

    AccountResponse createAccount(CreateAccountRequest request);
    AccountResponse getAccount(Long accountId);
    AccountResponse addFunds(Long accountId, FundsRequest request);
    AccountResponse withdrawFunds(Long accountId, FundsRequest request);
    List<TransactionResponse> getAccountHistory(Long accountId);
}