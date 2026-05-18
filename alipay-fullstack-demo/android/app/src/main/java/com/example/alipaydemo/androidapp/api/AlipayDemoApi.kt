package com.example.alipaydemo.androidapp.api

import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.math.BigDecimal
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

class AlipayDemoApi(private val baseUrl: String) {

    fun createAppPayOrder(request: PaymentRequest): String {
        val payload = JSONObject()
            .put("outTradeNo", request.outTradeNo)
            .put("subject", request.subject)
            .put("totalAmount", request.totalAmount.toPlainString())

        val responseJson = executeJsonRequest(
            path = "/api/alipay/app-pay",
            method = "POST",
            body = payload.toString()
        )
        return responseJson.getString("orderInfo")
    }

    fun queryOrder(outTradeNo: String): QueryResult {
        val responseJson = executeJsonRequest(
            path = "/api/alipay/query/$outTradeNo",
            method = "GET"
        )
        return QueryResult(
            outTradeNo = responseJson.optString("outTradeNo"),
            tradeNo = responseJson.optString("tradeNo"),
            tradeStatus = responseJson.optString("tradeStatus"),
            totalAmount = responseJson.optString("totalAmount")
        )
    }

    private fun executeJsonRequest(path: String, method: String, body: String? = null): JSONObject {
        val url = URL(baseUrl.trimEnd('/') + path)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }

        try {
            if (body != null) {
                connection.outputStream.use { output ->
                    output.write(body.toByteArray(StandardCharsets.UTF_8))
                }
            }

            val statusCode = connection.responseCode
            val responseText = readBody(connection, statusCode in 200..299)
            val responseJson = if (responseText.isBlank()) JSONObject() else JSONObject(responseText)

            if (statusCode !in 200..299) {
                val message = responseJson.optString("message").ifBlank {
                    "Request failed with HTTP $statusCode"
                }
                throw AlipayDemoApiException(message)
            }
            return responseJson
        } finally {
            connection.disconnect()
        }
    }

    private fun readBody(connection: HttpURLConnection, success: Boolean): String {
        val stream = if (success) connection.inputStream else connection.errorStream
        if (stream == null) {
            return ""
        }
        return BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { it.readText() }
    }
}

data class PaymentRequest(
    val outTradeNo: String,
    val subject: String,
    val totalAmount: BigDecimal
)

data class QueryResult(
    val outTradeNo: String,
    val tradeNo: String,
    val tradeStatus: String,
    val totalAmount: String
)

class AlipayDemoApiException(message: String) : RuntimeException(message)

fun toPaymentRequest(outTradeNo: String, subject: String, totalAmount: String): PaymentRequest {
    val normalizedOrderNo = outTradeNo.trim()
    val normalizedSubject = subject.trim()
    val normalizedAmount = totalAmount.trim()

    require(normalizedOrderNo.matches(Regex("^[A-Za-z0-9_-]{6,64}$"))) {
        "Order number must be 6-64 chars using letters, numbers, _ or -."
    }
    require(normalizedSubject.isNotBlank()) { "Subject is required." }

    val amount = normalizedAmount.toBigDecimalOrNull()
        ?: throw IllegalArgumentException("Amount must be a valid decimal.")
    require(amount >= BigDecimal("0.01")) { "Amount must be at least 0.01." }

    return PaymentRequest(
        outTradeNo = normalizedOrderNo,
        subject = normalizedSubject,
        totalAmount = amount
    )
}
