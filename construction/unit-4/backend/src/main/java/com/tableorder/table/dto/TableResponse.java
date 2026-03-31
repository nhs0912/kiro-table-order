package com.tableorder.table.dto;

public record TableResponse(
        Integer tableNumber,
        String status,
        String currentSessionId,
        String depositStatus
) {}
