package com.tableorder.deposit.dto;

public record DepositResponse(
        Integer tableNumber,
        Integer amount,
        String status,
        String sessionId
) {}
