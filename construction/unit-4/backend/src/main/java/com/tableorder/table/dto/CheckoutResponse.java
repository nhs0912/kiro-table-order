package com.tableorder.table.dto;

public record CheckoutResponse(
        Integer tableNumber,
        String previousSessionId,
        String depositStatus
) {}
