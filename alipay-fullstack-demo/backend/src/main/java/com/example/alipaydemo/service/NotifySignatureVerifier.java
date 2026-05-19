package com.example.alipaydemo.service;

import com.alipay.api.AlipayApiException;

import java.util.Map;

@FunctionalInterface
interface NotifySignatureVerifier {

    boolean verify(Map<String, String> params) throws AlipayApiException;
}
