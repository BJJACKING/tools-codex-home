package com.example.alipaydemo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record PayRequest(
        @NotBlank(message = "outTradeNo is required")
        @Pattern(regexp = "^[A-Za-z0-9_-]{6,64}$", message = "outTradeNo must be 6-64 chars using letters, numbers, _ or -")
        String outTradeNo,

        @NotBlank(message = "subject is required")
        String subject,

        @NotNull(message = "totalAmount is required")
        @DecimalMin(value = "0.01", message = "totalAmount must be at least 0.01")
        BigDecimal totalAmount
) {
}
