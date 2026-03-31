package com.tableorder.table.dto;

public record TableHistoryResponse(
        String orderId,
        String orderedMenuName,
        String receivedMenuName,
        Integer totalAmount,
        String status,
        String createdAt
) {}
