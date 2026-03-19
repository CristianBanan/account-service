package com.accountservice.exception;

import com.accountservice.config.AppConstants;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(Long id) {
        super(String.format(AppConstants.ACCOUNT_NOT_FOUND, id));
    }

    public AccountNotFoundException(String message) {
        super(message);
    }
}
