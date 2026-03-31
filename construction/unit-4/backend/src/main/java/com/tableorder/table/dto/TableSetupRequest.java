package com.tableorder.table.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record TableSetupRequest(
        @NotBlank(message = "PIN은 필수입니다")
        @Pattern(regexp = "^\\d{4,6}$", message = "PIN은 4~6자리 숫자여야 합니다")
        String pin
) {}
