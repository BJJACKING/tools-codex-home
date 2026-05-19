package com.example.alipaydemo.controller;

import com.example.alipaydemo.config.AlipayProperties;
import com.example.alipaydemo.service.AlipayService;
import com.alipay.api.AlipayClient;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.view.RedirectView;

import java.lang.reflect.Proxy;

import static org.assertj.core.api.Assertions.assertThat;

class AlipayControllerTest {

    @Test
    void returnUrlOnlyForwardsAllowlistedParams() {
        AlipayController controller = new AlipayController(
                new AlipayService(neverCalledClient(), new AlipayProperties()),
                "http://localhost:5173"
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("out_trade_no", "DEMO123456");
        request.addParameter("trade_no", "2026051822001401440508282744");
        request.addParameter("total_amount", "0.01");
        request.addParameter("trade_status", "TRADE_SUCCESS");
        request.addParameter("sign", "secret-signature");
        request.addParameter("buyer_id", "buyer");

        RedirectView redirectView = controller.returnUrl(request);

        assertThat(redirectView.getUrl()).contains("out_trade_no=DEMO123456");
        assertThat(redirectView.getUrl()).contains("trade_no=2026051822001401440508282744");
        assertThat(redirectView.getUrl()).contains("total_amount=0.01");
        assertThat(redirectView.getUrl()).contains("trade_status=TRADE_SUCCESS");
        assertThat(redirectView.getUrl()).doesNotContain("sign=");
        assertThat(redirectView.getUrl()).doesNotContain("buyer_id=");
    }

    private static AlipayClient neverCalledClient() {
        return (AlipayClient) Proxy.newProxyInstance(
                AlipayClient.class.getClassLoader(),
                new Class<?>[]{AlipayClient.class},
                (proxy, method, args) -> {
                    throw new UnsupportedOperationException("AlipayClient should not be called");
                }
        );
    }
}
