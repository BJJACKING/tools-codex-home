package com.example.alipaydemo.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PayRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void rejectsSubjectLongerThanAlipayLimit() {
        PayRequest request = new PayRequest("DEMO123456", "x".repeat(257), new BigDecimal("0.01"));

        assertThat(validator.validate(request))
                .anyMatch(violation -> "subject must be at most 256 chars".equals(violation.getMessage()));
    }

    @Test
    void rejectsNegativeOrZeroAmount() {
        PayRequest request = new PayRequest("DEMO123456", "Demo", BigDecimal.ZERO);

        assertThat(validator.validate(request))
                .anyMatch(violation -> "totalAmount must be at least 0.01".equals(violation.getMessage()));
    }

    @Test
    void rejectsExcessiveAmount() {
        PayRequest request = new PayRequest("DEMO123456", "Demo", new BigDecimal("100000001"));

        assertThat(validator.validate(request))
                .anyMatch(violation -> "totalAmount is too large".equals(violation.getMessage()));
    }
}
