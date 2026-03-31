package com.tableorder.deposit.controller;

import com.tableorder.common.dto.ApiResponse;
import com.tableorder.deposit.dto.DepositResponse;
import com.tableorder.deposit.dto.DepositStatusRequest;
import com.tableorder.deposit.service.DepositService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores/{storeId}/deposits")
public class DepositController {

    private final DepositService depositService;

    public DepositController(DepositService depositService) {
        this.depositService = depositService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DepositResponse>>> getAllDeposits(
            @PathVariable String storeId) {
        List<DepositResponse> deposits = depositService.getAllDeposits(storeId);
        return ResponseEntity.ok(ApiResponse.success(deposits));
    }

    @PatchMapping("/{tableNumber}/status")
    public ResponseEntity<ApiResponse<DepositResponse>> updateDepositStatus(
            @PathVariable String storeId,
            @PathVariable Integer tableNumber,
            @Valid @RequestBody DepositStatusRequest request) {
        depositService.updateDepositStatus(storeId, tableNumber, request.status());
        String currentStatus = depositService.getCurrentDepositStatus(storeId, tableNumber);
        return ResponseEntity.ok(ApiResponse.success(
                new DepositResponse(tableNumber, 10000, currentStatus, null)
        ));
    }
}
