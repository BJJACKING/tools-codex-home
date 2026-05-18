package com.example.alipaydemo.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AlipayPropertiesTest {

    @Test
    void validateFailsWhenRequiredPropertiesAreMissing() {
        AlipayProperties properties = new AlipayProperties();
        properties.setGatewayUrl("https://openapi-sandbox.dl.alipaydev.com/gateway.do");

        assertThatThrownBy(properties::validate)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("alipay.app-id");
    }
}
