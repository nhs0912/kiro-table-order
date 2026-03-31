package com.tableorder.table.dto;

public record TableAssignResponse(
        Integer tableNumber,
        String sessionId,
        String depositStatus
) {}
