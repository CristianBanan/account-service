package com.accountservice.controller;

import com.accountservice.dto.AccountResponse;
import com.accountservice.dto.CreateAccountRequest;
import com.accountservice.dto.FundsRequest;
import com.accountservice.dto.TransactionResponse;
import com.accountservice.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        AccountResponse account = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id) {
        AccountResponse account = accountService.getAccount(id);
        return ResponseEntity.ok(account);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountResponse> depositFunds(
            @PathVariable Long id,
            @Valid @RequestBody FundsRequest request) {
        AccountResponse account = accountService.addFunds(id, request);
        return ResponseEntity.ok(account);
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountResponse> withdrawFunds(
            @PathVariable Long id,
            @Valid @RequestBody FundsRequest request) {
        AccountResponse account = accountService.withdrawFunds(id, request);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<TransactionResponse>> getAccountHistory(@PathVariable Long id) {
        List<TransactionResponse> history = accountService.getAccountHistory(id);
        return ResponseEntity.ok(history);
    }
}
