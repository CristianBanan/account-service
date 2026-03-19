package com.accountservice.exception;

import com.accountservice.config.AppConstants;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super(String.format(AppConstants.DUPLICATE_EMAIL, email));
    }
}
