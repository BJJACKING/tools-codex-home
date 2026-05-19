package com.example.alipaydemo.controller;

import com.alipay.api.AlipayApiException;
import com.example.alipaydemo.dto.AppPayResponse;
import com.example.alipaydemo.dto.NotifyResult;
import com.example.alipaydemo.dto.PayRequest;
import com.example.alipaydemo.dto.PayResponse;
import com.example.alipaydemo.dto.QueryResponse;
import com.example.alipaydemo.service.AlipayService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Set;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/api/alipay")
public class AlipayController {

    private static final Set<String> RETURN_PARAM_ALLOWLIST = Set.of(
            "out_trade_no",
            "trade_no",
            "total_amount",
            "trade_status"
    );

    private final AlipayService alipayService;
    private final String frontendBaseUrl;

    public AlipayController(AlipayService alipayService,
                            @Value("${app.frontend-base-url:http://localhost:5173}") String frontendBaseUrl) {
        this.alipayService = alipayService;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @PostMapping("/pay")
    public PayResponse pay(@Valid @RequestBody PayRequest request) throws AlipayApiException {
        return new PayResponse(alipayService.createPagePayForm(request));
    }

    @PostMapping("/app-pay")
    public AppPayResponse appPay(@Valid @RequestBody PayRequest request) throws AlipayApiException {
        return new AppPayResponse(alipayService.createAppPayOrderInfo(request));
    }

    @PostMapping(value = "/notify", produces = MediaType.TEXT_PLAIN_VALUE)
    public String notify(HttpServletRequest request) throws AlipayApiException {
        Map<String, String> params = extractSingleValueParams(request);
        NotifyResult result = alipayService.verifyNotify(params);
        return result.accepted() ? "success" : "failure";
    }

    @GetMapping("/return")
    public RedirectView returnUrl(HttpServletRequest request) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl(frontendBaseUrl)
                .path("/payment-result");

        extractSingleValueParams(request).forEach((key, value) -> {
            if (RETURN_PARAM_ALLOWLIST.contains(key)) {
                builder.queryParam(key, value);
            }
        });
        return new RedirectView(builder.encode().build().toUriString());
    }

    @GetMapping("/query/{outTradeNo}")
    public QueryResponse query(@PathVariable
                               @Pattern(regexp = "^[A-Za-z0-9_-]{6,64}$", message = "outTradeNo must be 6-64 chars using letters, numbers, _ or -")
                               String outTradeNo) throws AlipayApiException {
        return alipayService.query(outTradeNo);
    }

    private static Map<String, String> extractSingleValueParams(HttpServletRequest request) {
        Map<String, String> result = new HashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values != null && values.length > 0) {
                result.put(key, values[0]);
            }
        });
        return result;
    }
}
