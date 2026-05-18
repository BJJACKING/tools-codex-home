package com.example.alipaydemo.dto;

public record QueryResponse(
        String outTradeNo,
        String tradeNo,
        String tradeStatus,
        String totalAmount
) {
}
