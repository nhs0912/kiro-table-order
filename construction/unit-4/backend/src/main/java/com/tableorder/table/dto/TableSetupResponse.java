package com.tableorder.table.dto;

public record TableSetupResponse(
        Integer tableNumber,
        String sessionId,
        String pin
) {}
