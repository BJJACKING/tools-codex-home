package com.example.alipaydemo.androidapp.payment

import android.app.Activity
import com.example.alipaydemo.androidapp.BuildConfig
import com.alipay.sdk.app.EnvUtils
import com.alipay.sdk.app.PayTask

class AlipayPaymentLauncher {

    init {
        if (BuildConfig.ALIPAY_SANDBOX) {
            EnvUtils.setEnv(EnvUtils.EnvEnum.SANDBOX)
        } else {
            EnvUtils.setEnv(EnvUtils.EnvEnum.ONLINE)
        }
    }

    fun pay(activity: Activity, orderInfo: String): PayResultData {
        val result = PayTask(activity).payV2(orderInfo, false)

        return PayResultData(
            resultStatus = result["resultStatus"].orEmpty(),
            memo = result["memo"].orEmpty(),
            result = result["result"].orEmpty()
        )
    }
}

data class PayResultData(
    val resultStatus: String,
    val memo: String,
    val result: String
) {
    val statusSummary: String
        get() = when (resultStatus) {
            "9000" -> "Payment completed in SDK. Confirming with backend query..."
            "8000" -> "Payment result is processing. Query the backend order status."
            "6004" -> "Payment result is unknown. Query the backend order status."
            "6001" -> "Payment was cancelled by the user."
            "6002" -> "Network error during payment."
            "4000" -> "Payment failed in Alipay SDK."
            else -> "Unhandled Alipay SDK status: $resultStatus"
        }

    val shouldQueryBackend: Boolean
        get() = resultStatus == "9000" || resultStatus == "8000" || resultStatus == "6004"
}
