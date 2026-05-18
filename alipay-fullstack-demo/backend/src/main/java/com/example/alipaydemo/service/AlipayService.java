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
import com.example.alipaydemo.dto.PayRequest;
import com.example.alipaydemo.dto.QueryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.RoundingMode;
import java.util.Map;

@Service
public class AlipayService {

    private static final Logger log = LoggerFactory.getLogger(AlipayService.class);
    private static final String PAGE_PRODUCT_CODE = "FAST_INSTANT_TRADE_PAY";
    private static final String APP_PRODUCT_CODE = "QUICK_MSECURITY_PAY";

    private final AlipayClient alipayClient;
    private final AlipayProperties properties;

    public AlipayService(AlipayClient alipayClient, AlipayProperties properties) {
        this.alipayClient = alipayClient;
        this.properties = properties;
    }

    public String createPagePayForm(PayRequest payRequest) throws AlipayApiException {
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
        return response.getBody();
    }

    public String createAppPayOrderInfo(PayRequest payRequest) throws AlipayApiException {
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
        return response.getBody();
    }

    public boolean verifyNotify(Map<String, String> params) throws AlipayApiException {
        boolean verified = AlipaySignature.rsaCheckV1(
                params,
                properties.getAlipayPublicKey(),
                properties.getCharset(),
                properties.getSignType()
        );
        if (!verified) {
            log.warn("Alipay notify signature verification failed. out_trade_no={}", params.get("out_trade_no"));
            return false;
        }

        String tradeStatus = params.get("trade_status");
        boolean paid = isPaidTradeStatus(tradeStatus);
        log.info(
                "Alipay notify verified. paid={}, trade_status={}, out_trade_no={}, trade_no={}, total_amount={}",
                paid,
                tradeStatus,
                params.get("out_trade_no"),
                params.get("trade_no"),
                params.get("total_amount")
        );
        return paid;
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
}
