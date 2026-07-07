package com.banking.exceptions;

public class KycVerificationRequiredException extends RuntimeException {
    public KycVerificationRequiredException(String message) {
        super(message);
    }
}
