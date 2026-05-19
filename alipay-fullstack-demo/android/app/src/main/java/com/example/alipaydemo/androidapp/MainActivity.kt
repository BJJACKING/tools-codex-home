package com.example.alipaydemo.androidapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.alipaydemo.androidapp.api.AlipayDemoApi
import com.example.alipaydemo.androidapp.api.AlipayDemoApiException
import com.example.alipaydemo.androidapp.api.QueryResult
import com.example.alipaydemo.androidapp.api.toPaymentRequest
import com.example.alipaydemo.androidapp.payment.AlipayPaymentLauncher
import com.example.alipaydemo.androidapp.payment.PayResultData
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private val ioExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private lateinit var api: AlipayDemoApi
    private lateinit var paymentLauncher: AlipayPaymentLauncher

    private lateinit var orderNoInput: EditText
    private lateinit var subjectInput: EditText
    private lateinit var amountInput: EditText
    private lateinit var backendInfoText: TextView
    private lateinit var payResultText: TextView
    private lateinit var queryResultText: TextView
    private lateinit var statusText: TextView
    private lateinit var payButton: Button
    private lateinit var queryButton: Button
    private lateinit var regenerateButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        api = AlipayDemoApi(BuildConfig.API_BASE_URL)
        paymentLauncher = AlipayPaymentLauncher()

        bindViews()
        setDefaults()
        bindActions()
    }

    override fun onDestroy() {
        ioExecutor.shutdownNow()
        super.onDestroy()
    }

    private fun bindViews() {
        orderNoInput = findViewById(R.id.orderNoInput)
        subjectInput = findViewById(R.id.subjectInput)
        amountInput = findViewById(R.id.amountInput)
        backendInfoText = findViewById(R.id.backendInfoText)
        payResultText = findViewById(R.id.payResultText)
        queryResultText = findViewById(R.id.queryResultText)
        statusText = findViewById(R.id.statusText)
        payButton = findViewById(R.id.payButton)
        queryButton = findViewById(R.id.queryButton)
        regenerateButton = findViewById(R.id.regenerateButton)
    }

    private fun setDefaults() {
        backendInfoText.text = getString(R.string.backend_info, BuildConfig.API_BASE_URL)
        subjectInput.setText("Android Alipay Demo Order")
        amountInput.setText("0.01")
        orderNoInput.setText(generateOrderNo())
    }

    private fun bindActions() {
        regenerateButton.setOnClickListener {
            orderNoInput.setText(generateOrderNo())
        }

        payButton.setOnClickListener {
            val request = runCatching { collectRequest() }
                .onFailure { showStatus(it.message ?: "Invalid input") }
                .getOrNull() ?: return@setOnClickListener

            updateLoading(true, "Creating app payment order...")
            payResultText.text = ""

            ioExecutor.execute {
                try {
                    val orderInfo = api.createAppPayOrder(request)
                    runOnUiThread {
                        showStatus("Order created. Launching Alipay SDK...")
                    }
                    val payResult = paymentLauncher.pay(this, orderInfo)
                    runOnUiThread {
                        renderPayResult(payResult)
                        showStatus(payResult.statusSummary)
                    }
                    if (payResult.shouldQueryBackend) {
                        val queryResult = api.queryOrder(request.outTradeNo)
                        runOnUiThread {
                            updateLoading(false, "Payment flow finished.")
                            renderQueryResult(queryResult)
                        }
                    } else {
                        runOnUiThread {
                            updateLoading(false, "Payment flow finished.")
                        }
                    }
                } catch (error: Exception) {
                    runOnUiThread {
                        updateLoading(false, error.message ?: "Payment failed")
                    }
                }
            }
        }

        queryButton.setOnClickListener {
            val outTradeNo = orderNoInput.text.toString().trim()
            if (outTradeNo.isBlank()) {
                showStatus("Order number is required for query.")
                return@setOnClickListener
            }

            updateLoading(true, "Querying order status...")
            ioExecutor.execute {
                try {
                    val queryResult = api.queryOrder(outTradeNo)
                    runOnUiThread {
                        updateLoading(false, "Query finished.")
                        renderQueryResult(queryResult)
                    }
                } catch (error: Exception) {
                    runOnUiThread {
                        updateLoading(false, error.message ?: "Query failed")
                    }
                }
            }
        }
    }

    private fun collectRequest() = toPaymentRequest(
        outTradeNo = orderNoInput.text.toString(),
        subject = subjectInput.text.toString(),
        totalAmount = amountInput.text.toString()
    )

    private fun renderPayResult(result: PayResultData) {
        payResultText.text = when (result.resultStatus) {
            "9000" -> getString(R.string.sdk_payment_accepted)
            else -> getString(
                R.string.pay_result_template,
                result.resultStatus,
                result.memo.ifBlank { "(empty)" }
            )
        }
    }

    private fun renderQueryResult(result: QueryResult) {
        if (result.tradeStatus == "TRADE_SUCCESS" || result.tradeStatus == "TRADE_FINISHED") {
            statusText.text = getString(R.string.payment_success_title)
            payResultText.text = getString(R.string.payment_success_message)
        }
        queryResultText.text = getString(
            R.string.query_result_template,
            result.outTradeNo,
            result.tradeNo,
            result.tradeStatus,
            result.totalAmount
        )
    }

    private fun updateLoading(loading: Boolean, message: String) {
        payButton.isEnabled = !loading
        queryButton.isEnabled = !loading
        regenerateButton.isEnabled = !loading
        statusText.text = message
    }

    private fun showStatus(message: String) {
        statusText.text = message
    }

    private fun generateOrderNo(): String {
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
        val suffix = UUID.randomUUID().toString().replace("-", "").take(12).uppercase()
        return "ANDROID$timestamp$suffix"
    }
}
