package com.example.alipaydemo.service;

import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayApiException;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.example.alipaydemo.config.AlipayProperties;
import com.example.alipaydemo.dto.PayRequest;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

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

    @Test
    void verifyNotifyRejectsBadSignature() throws AlipayApiException {
        AlipayService service = serviceWithRegisteredOrder(params -> false);

        assertThat(service.verifyNotify(paidNotify("ANDROID123456", "0.01")).accepted()).isFalse();
    }

    @Test
    void verifyNotifyRejectsUnknownOrder() throws AlipayApiException {
        AlipayService service = new AlipayService(neverCalledClient(), new AlipayProperties(), params -> true);

        assertThat(service.verifyNotify(paidNotify("MISSING123456", "0.01")).accepted()).isFalse();
    }

    @Test
    void verifyNotifyRejectsAmountMismatch() throws AlipayApiException {
        AlipayService service = serviceWithRegisteredOrder(params -> true);

        assertThat(service.verifyNotify(paidNotify("ANDROID123456", "0.02")).accepted()).isFalse();
    }

    @Test
    void verifyNotifyAcceptsValidUnpaidTradeStatusWithoutMarkingPaid() throws AlipayApiException {
        AlipayService service = serviceWithRegisteredOrder(params -> true);
        Map<String, String> notify = paidNotify("ANDROID123456", "0.01");
        notify.put("trade_status", "WAIT_BUYER_PAY");

        var result = service.verifyNotify(notify);

        assertThat(result.accepted()).isTrue();
        assertThat(result.paid()).isFalse();
    }

    @Test
    void verifyNotifyAcceptsPaidStatusWithMatchingOrderAndAmount() throws AlipayApiException {
        AlipayService service = serviceWithRegisteredOrder(params -> true);

        var result = service.verifyNotify(paidNotify("ANDROID123456", "0.010"));

        assertThat(result.accepted()).isTrue();
        assertThat(result.paid()).isTrue();
    }

    @Test
    void verifyNotifyIsIdempotentForRepeatedPaidNotify() throws AlipayApiException {
        AlipayService service = serviceWithRegisteredOrder(params -> true);
        Map<String, String> notify = paidNotify("ANDROID123456", "0.01");

        assertThat(service.verifyNotify(notify).accepted()).isTrue();
        assertThat(service.verifyNotify(notify).accepted()).isTrue();
    }

    @Test
    void staleRegisteredOrdersArePrunedWhenNewOrdersAreCreated() throws AlipayApiException {
        MutableClock clock = new MutableClock(Instant.parse("2026-05-19T00:00:00Z"));
        AlipayTradeAppPayResponse response = new AlipayTradeAppPayResponse();
        response.setCode("10000");
        response.setBody("signed-order-info");
        AlipayService service = new AlipayService(clientReturning(response), new AlipayProperties(), params -> true, clock);

        service.createAppPayOrderInfo(new PayRequest("ANDROID123456", "Android Demo", new BigDecimal("0.01")));
        clock.advance(Duration.ofHours(25));
        service.createAppPayOrderInfo(new PayRequest("ANDROID654321", "Android Demo", new BigDecimal("0.01")));

        assertThat(service.registeredOrderCount()).isEqualTo(1);
    }

    private static AlipayService serviceWithRegisteredOrder(NotifySignatureVerifier verifier) throws AlipayApiException {
        AlipayTradeAppPayResponse response = new AlipayTradeAppPayResponse();
        response.setCode("10000");
        response.setBody("signed-order-info");
        AlipayService service = new AlipayService(clientReturning(response), new AlipayProperties(), verifier);
        service.createAppPayOrderInfo(new PayRequest("ANDROID123456", "Android Demo", new BigDecimal("0.01")));
        return service;
    }

    private static Map<String, String> paidNotify(String outTradeNo, String totalAmount) {
        return new java.util.HashMap<>(Map.of(
                "out_trade_no", outTradeNo,
                "trade_no", "2026051822001401440508282744",
                "trade_status", "TRADE_SUCCESS",
                "total_amount", totalAmount
        ));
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

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }

        private void advance(Duration duration) {
            instant = instant.plus(duration);
        }
    }
}
