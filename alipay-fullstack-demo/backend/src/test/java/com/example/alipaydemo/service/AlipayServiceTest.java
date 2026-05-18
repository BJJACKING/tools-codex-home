package com.example.alipaydemo.service;

import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayApiException;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.example.alipaydemo.config.AlipayProperties;
import com.example.alipaydemo.dto.PayRequest;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AlipayServiceTest {

    // neverCalledClient() is used for tests that only exercise pure-logic methods
    // (e.g. isPaidTradeStatus) and never reach the Alipay SDK.
    // Note: AlipayProperties is constructed directly here (not via Spring), so its
    // @PostConstruct validation is intentionally bypassed for these unit tests.
    private final AlipayService service = new AlipayService(neverCalledClient(), new AlipayProperties());

    @Test
    void paidTradeStatusesAreAccepted() {
        assertThat(service.isPaidTradeStatus("TRADE_SUCCESS")).isTrue();
        assertThat(service.isPaidTradeStatus("TRADE_FINISHED")).isTrue();
    }

    @Test
    void unpaidTradeStatusesAreRejected() {
        assertThat(service.isPaidTradeStatus("WAIT_BUYER_PAY")).isFalse();
        assertThat(service.isPaidTradeStatus(null)).isFalse();
    }

    @Test
    void createAppPayOrderInfoReturnsSignedOrderWhenSdkExecuteSucceeds() throws AlipayApiException {
        AlipayTradeAppPayResponse response = new AlipayTradeAppPayResponse();
        response.setCode("10000");
        response.setBody("signed-order-info");
        AlipayClient client = clientReturning(response);

        AlipayService service = new AlipayService(client, new AlipayProperties());
        PayRequest request = new PayRequest("ANDROID123456", "Android Demo", new BigDecimal("0.01"));

        assertThat(service.createAppPayOrderInfo(request)).isEqualTo("signed-order-info");
    }

    @Test
    void createAppPayOrderInfoThrowsWhenSdkExecuteFails() throws AlipayApiException {
        AlipayTradeAppPayResponse response = new AlipayTradeAppPayResponse();
        response.setCode("40004");
        response.setSubCode("ACQ.INVALID_PARAMETER");
        response.setSubMsg("parameter error");
        AlipayClient client = clientReturning(response);

        AlipayService service = new AlipayService(client, new AlipayProperties());
        PayRequest request = new PayRequest("ANDROID123456", "Android Demo", new BigDecimal("0.01"));

        assertThatThrownBy(() -> service.createAppPayOrderInfo(request))
                .isInstanceOf(AlipayApiException.class)
                .hasMessageContaining("Alipay app pay failed")
                .hasMessageContaining("ACQ.INVALID_PARAMETER");
    }

    private static AlipayClient neverCalledClient() {
        return (AlipayClient) Proxy.newProxyInstance(
                AlipayClient.class.getClassLoader(),
                new Class<?>[]{AlipayClient.class},
                (proxy, method, args) -> {
                    throw new UnsupportedOperationException(
                            "AlipayClient should not be called in this test: " + method.getName());
                }
        );
    }

    private static AlipayClient clientReturning(AlipayTradeAppPayResponse response) {
        return (AlipayClient) Proxy.newProxyInstance(
                AlipayClient.class.getClassLoader(),
                new Class<?>[]{AlipayClient.class},
                (proxy, method, args) -> {
                    if ("sdkExecute".equals(method.getName())) {
                        return response;
                    }
                    if (method.getReturnType().equals(Void.TYPE)) {
                        return null;
                    }
                    if (method.getReturnType().isPrimitive()) {
                        return primitiveDefault(method.getReturnType());
                    }
                    throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );
    }

    private static Object primitiveDefault(Class<?> primitiveType) {
        if (primitiveType.equals(Boolean.TYPE)) {
            return false;
        }
        if (primitiveType.equals(Character.TYPE)) {
            return '\0';
        }
        return 0;
    }
}
