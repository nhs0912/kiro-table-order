package com.tableorder.deposit.dto;

import jakarta.validation.constraints.NotBlank;

public record DepositStatusRequest(
        @NotBlank(message = "상태값은 필수입니다")
        String status
) {}
