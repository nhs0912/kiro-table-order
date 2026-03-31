package com.tableorder.table.controller;

import com.tableorder.common.dto.ApiResponse;
import com.tableorder.table.dto.*;
import com.tableorder.table.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores/{storeId}/tables")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TableResponse>>> getAllTables(
            @PathVariable String storeId) {
        List<TableResponse> tables = tableService.getAllTables(storeId);
        return ResponseEntity.ok(ApiResponse.success(tables));
    }

    @PostMapping("/assign")
    public ResponseEntity<ApiResponse<TableAssignResponse>> assignTable(
            @PathVariable String storeId) {
        TableAssignResponse response = tableService.assignTable(storeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{tableNumber}/setup")
    public ResponseEntity<ApiResponse<TableSetupResponse>> setupTable(
            @PathVariable String storeId,
            @PathVariable Integer tableNumber,
            @Valid @RequestBody TableSetupRequest request) {
        TableSetupResponse response = tableService.setupTable(storeId, tableNumber, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{tableNumber}/checkout")
    public ResponseEntity<ApiResponse<CheckoutResponse>> checkout(
            @PathVariable String storeId,
            @PathVariable Integer tableNumber) {
        CheckoutResponse response = tableService.checkout(storeId, tableNumber);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{tableNumber}/history")
    public ResponseEntity<ApiResponse<List<TableHistoryResponse>>> getHistory(
            @PathVariable String storeId,
            @PathVariable Integer tableNumber,
            @RequestParam(required = false) String date) {
        // Unit 3 인터페이스를 통해 주문 이력 조회 (추후 연동)
        return ResponseEntity.ok(ApiResponse.success(List.of()));
    }
}
