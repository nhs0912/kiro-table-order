package com.tableorder.table.service;

public class NoAvailableTableException extends RuntimeException {
    public NoAvailableTableException(String message) {
        super(message);
    }
}
