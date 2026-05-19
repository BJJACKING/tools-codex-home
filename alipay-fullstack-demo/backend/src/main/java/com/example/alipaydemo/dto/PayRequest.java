package com.example.alipaydemo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PayRequest(
        @NotBlank(message = "outTradeNo is required")
        @Pattern(regexp = "^[A-Za-z0-9_-]{6,64}$", message = "outTradeNo must be 6-64 chars using letters, numbers, _ or -")
        String outTradeNo,

        @NotBlank(message = "subject is required")
        @Size(max = 256, message = "subject must be at most 256 chars")
        String subject,

        @NotNull(message = "totalAmount is required")
        @DecimalMin(value = "0.01", message = "totalAmount must be at least 0.01")
        @DecimalMax(value = "100000000", message = "totalAmount is too large")
        BigDecimal totalAmount
) {
}
