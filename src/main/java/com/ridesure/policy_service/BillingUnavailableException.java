package com.ridesure.policy_service;

public class BillingUnavailableException extends RuntimeException {
    public BillingUnavailableException(String message) {
        super(message);
    }
}