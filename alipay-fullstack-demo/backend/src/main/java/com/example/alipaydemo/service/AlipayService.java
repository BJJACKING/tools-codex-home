package com.example.alipaydemo.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.example.alipaydemo.config.AlipayProperties;
import com.example.alipaydemo.dto.NotifyResult;
import com.example.alipaydemo.dto.PayRequest;
import com.example.alipaydemo.dto.QueryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class AlipayService {

    private static final Logger log = LoggerFactory.getLogger(AlipayService.class);
    private static final String PAGE_PRODUCT_CODE = "FAST_INSTANT_TRADE_PAY";
    private static final String APP_PRODUCT_CODE = "QUICK_MSECURITY_PAY";
    private static final Duration ORDER_TTL = Duration.ofHours(24);

    private final AlipayClient alipayClient;
    private final AlipayProperties properties;
    private final NotifySignatureVerifier notifySignatureVerifier;
    private final Clock clock;
    private final ConcurrentMap<String, PaymentOrder> orders = new ConcurrentHashMap<>();

    @Autowired
    public AlipayService(AlipayClient alipayClient, AlipayProperties properties) {
        this(alipayClient, properties, params -> AlipaySignature.rsaCheckV1(
                params,
                properties.getAlipayPublicKey(),
                  properties.getCharset(),
                  properties.getSignType()
        ), Clock.systemUTC());
    }

    AlipayService(AlipayClient alipayClient,
                  AlipayProperties properties,
                  NotifySignatureVerifier notifySignatureVerifier) {
        this(alipayClient, properties, notifySignatureVerifier, Clock.systemUTC());
    }

    AlipayService(AlipayClient alipayClient,
                  AlipayProperties properties,
                  NotifySignatureVerifier notifySignatureVerifier,
                  Clock clock) {
        this.alipayClient = alipayClient;
        this.properties = properties;
        this.notifySignatureVerifier = notifySignatureVerifier;
        this.clock = clock;
    }

    public String createPagePayForm(PayRequest payRequest) throws AlipayApiException {
        pruneExpiredOrders();
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(properties.getReturnUrl());
        if (StringUtils.hasText(properties.getNotifyUrl())) {
            request.setNotifyUrl(properties.getNotifyUrl());
        }

        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(payRequest.outTradeNo());
        model.setSubject(payRequest.subject());
        model.setTotalAmount(payRequest.totalAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
        model.setProductCode(PAGE_PRODUCT_CODE);
        request.setBizModel(model);

        AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
        if (!response.isSuccess()) {
            throw new AlipayApiException("Alipay pay failed: " + response.getSubCode() + " " + response.getSubMsg());
        }
        registerOrder(payRequest);
        return response.getBody();
    }

    public String createAppPayOrderInfo(PayRequest payRequest) throws AlipayApiException {
        pruneExpiredOrders();
        AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
        if (StringUtils.hasText(properties.getNotifyUrl())) {
            request.setNotifyUrl(properties.getNotifyUrl());
        }

        AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
        model.setOutTradeNo(payRequest.outTradeNo());
        model.setSubject(payRequest.subject());
        model.setTotalAmount(payRequest.totalAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
        model.setProductCode(APP_PRODUCT_CODE);
        request.setBizModel(model);

        AlipayTradeAppPayResponse response = alipayClient.sdkExecute(request);
        if (!response.isSuccess()) {
            throw new AlipayApiException("Alipay app pay failed: " + response.getSubCode() + " " + response.getSubMsg());
        }
        registerOrder(payRequest);
        return response.getBody();
    }

    public NotifyResult verifyNotify(Map<String, String> params) throws AlipayApiException {
        pruneExpiredOrders();
        boolean verified = notifySignatureVerifier.verify(params);
        if (!verified) {
            log.warn("Alipay notify signature verification failed. out_trade_no={}", params.get("out_trade_no"));
            return new NotifyResult(false, false);
        }

        String outTradeNo = params.get("out_trade_no");
        PaymentOrder order = orders.get(outTradeNo);
        if (order == null) {
            log.warn("Alipay notify references an unknown order. out_trade_no={}", outTradeNo);
            return new NotifyResult(false, false);
        }

        String notifiedAmount = normalizeAmount(params.get("total_amount"));
        if (!Objects.equals(order.totalAmount(), notifiedAmount)) {
            log.warn(
                    "Alipay notify amount mismatch. out_trade_no={}, expected={}, actual={}",
                    outTradeNo,
                    order.totalAmount(),
                    params.get("total_amount")
            );
            return new NotifyResult(false, false);
        }

        String tradeStatus = params.get("trade_status");
        boolean paid = isPaidTradeStatus(tradeStatus);
        if (paid) {
            order.markPaid(params.get("trade_no"));
        }
        log.info(
                "Alipay notify verified. paid={}, trade_status={}, out_trade_no={}, trade_no={}, total_amount={}",
                paid,
                tradeStatus,
                params.get("out_trade_no"),
                params.get("trade_no"),
                params.get("total_amount")
        );
        return new NotifyResult(true, paid);
    }

    public QueryResponse query(String outTradeNo) throws AlipayApiException {
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        AlipayTradeQueryModel model = new AlipayTradeQueryModel();
        model.setOutTradeNo(outTradeNo);
        request.setBizModel(model);

        AlipayTradeQueryResponse response = alipayClient.execute(request);
        if (!response.isSuccess()) {
            throw new AlipayApiException("Alipay query failed: " + response.getSubCode() + " " + response.getSubMsg());
        }

        return new QueryResponse(
                response.getOutTradeNo(),
                response.getTradeNo(),
                response.getTradeStatus(),
                response.getTotalAmount()
        );
    }

    public boolean isPaidTradeStatus(String tradeStatus) {
        return "TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus);
    }

    private void registerOrder(PayRequest payRequest) {
        orders.put(payRequest.outTradeNo(), new PaymentOrder(
                payRequest.outTradeNo(),
                payRequest.subject(),
                payRequest.totalAmount().setScale(2, RoundingMode.HALF_UP).toPlainString(),
                clock.instant()
        ));
    }

    int registeredOrderCount() {
        return orders.size();
    }

    private String normalizeAmount(String totalAmount) {
        if (!StringUtils.hasText(totalAmount)) {
            return null;
        }
        try {
            return new java.math.BigDecimal(totalAmount).setScale(2, RoundingMode.HALF_UP).toPlainString();
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void pruneExpiredOrders() {
        Instant expiresBefore = clock.instant().minus(ORDER_TTL);
        orders.entrySet().removeIf(entry -> entry.getValue().createdAt().isBefore(expiresBefore));
    }

    private static final class PaymentOrder {
        private final String outTradeNo;
        private final String subject;
        private final String totalAmount;
        private final Instant createdAt;
        private boolean paid;

        private PaymentOrder(String outTradeNo, String subject, String totalAmount, Instant createdAt) {
            this.outTradeNo = outTradeNo;
            this.subject = subject;
            this.totalAmount = totalAmount;
            this.createdAt = createdAt;
        }

        private String totalAmount() {
            return totalAmount;
        }

        private Instant createdAt() {
            return createdAt;
        }

        private synchronized void markPaid(String tradeNo) {
            if (paid) {
                return;
            }
            paid = true;
            log.info("Marked order paid. out_trade_no={}, subject={}, trade_no={}", outTradeNo, subject, tradeNo);
        }
    }
}
