package com.example.alipaydemo.dto;

public record NotifyResult(
        boolean accepted,
        boolean paid
) {
}
