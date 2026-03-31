package com.tableorder.deposit.service;

public class InvalidDepositTransitionException extends RuntimeException {
    public InvalidDepositTransitionException(String message) {
        super(message);
    }
}
