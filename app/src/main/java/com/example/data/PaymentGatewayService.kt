package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class CredentialStatus(
    val keyName: String,
    val label: String,
    val purpose: String,
    val isConfigured: Boolean
)

sealed interface PaymentInitResult {
    data class NotConfigured(
        val missingKeys: List<String>,
        val orderId: Long,
        val reason: String
    ) : PaymentInitResult

    data class CheckoutUrlReady(
        val checkoutUrl: String,
        val providerOrderId: String
    ) : PaymentInitResult

    data class Error(val message: String) : PaymentInitResult
}

/**
 * Payment & Storage gateway client.
 * Reads real credentials exclusively from BuildConfig (populated from .env via AI Studio Secrets).
 * NEVER fakes a successful payment when backend/gateway credentials are absent.
 */
class PaymentGatewayService {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    fun razorpayKeyId(): String = BuildConfig.RAZORPAY_KEY_ID.trim()
    fun paymentBackendUrl(): String = BuildConfig.PAYMENT_BACKEND_URL.trim()
    fun videoCdnBaseUrl(): String = BuildConfig.VIDEO_CDN_BASE_URL.trim()
    fun whatsappSupportNumber(): String = BuildConfig.WHATSAPP_SUPPORT_NUMBER.trim()

    private fun isRealValue(value: String): Boolean =
        value.isNotBlank() && !value.startsWith("YOUR_", ignoreCase = true)

    fun isPaymentReady(): Boolean =
        isRealValue(razorpayKeyId()) &&
            SecurityUtils.isValidHttpsUrl(paymentBackendUrl())

    fun isCloudStorageReady(): Boolean =
        isRealValue(videoCdnBaseUrl()) && SecurityUtils.isValidHttpsUrl(videoCdnBaseUrl())

    fun inspectCredentials(adminWhatsappOverride: String = ""): List<CredentialStatus> {
        val envWhatsapp = whatsappSupportNumber().takeIf { isRealValue(it) }.orEmpty()
        val effectiveWhatsapp = adminWhatsappOverride.ifBlank { envWhatsapp }
        return listOf(
            CredentialStatus(
                keyName = "RAZORPAY_KEY_ID",
                label = "Razorpay Payment Gateway",
                purpose = "Live UPI, Cards, Netbanking & Wallet checkout in INR",
                isConfigured = isRealValue(razorpayKeyId())
            ),
            CredentialStatus(
                keyName = "PAYMENT_BACKEND_URL",
                label = "Order & Webhook Verification API",
                purpose = "Creates signed orders and verifies payment signatures server-side",
                isConfigured = isRealValue(paymentBackendUrl()) && SecurityUtils.isValidHttpsUrl(paymentBackendUrl())
            ),
            CredentialStatus(
                keyName = "VIDEO_CDN_BASE_URL",
                label = "Secure Video Storage / CDN",
                purpose = "Hosts original full-res videos & generates expiring download URLs",
                isConfigured = isCloudStorageReady()
            ),
            CredentialStatus(
                keyName = "WHATSAPP_SUPPORT_NUMBER",
                label = "WhatsApp Business Support",
                purpose = "Connects buyers & sellers directly to customer support chat",
                isConfigured = SecurityUtils.sanitizeDigits(effectiveWhatsapp).length >= 8
            ),
            CredentialStatus(
                keyName = "Firebase Cloud Sync",
                label = "Cloud Auth & Database (Optional)",
                purpose = "Declined during setup — currently using local on-device Room storage",
                isConfigured = false
            )
        )
    }

    suspend fun createServerOrder(order: OrderEntity): PaymentInitResult {
        val missing = mutableListOf<String>()
        if (razorpayKeyId().isBlank() || razorpayKeyId().startsWith("YOUR_")) {
            missing.add("RAZORPAY_KEY_ID")
        }
        if (!SecurityUtils.isValidHttpsUrl(paymentBackendUrl())) {
            missing.add("PAYMENT_BACKEND_URL")
        }
        if (missing.isNotEmpty()) {
            return PaymentInitResult.NotConfigured(
                missingKeys = missing,
                orderId = order.id,
                reason = "Order #${order.id} is saved as PENDING_PAYMENT. Live payment verification requires backend credentials so no payment is ever faked."
            )
        }

        return withContext(Dispatchers.IO) {
            try {
                val endpoint = paymentBackendUrl().trimEnd('/') + "/create-order"
                val payload = JSONObject().apply {
                    put("orderId", order.id)
                    put("videoId", order.videoId)
                    put("amountInr", order.grossAmountInr)
                    put("commissionAmountInr", order.commissionAmountInr)
                    put("sellerEarningInr", order.sellerEarningInr)
                    put("currency", "INR")
                }
                val request = Request.Builder()
                    .url(endpoint)
                    .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext PaymentInitResult.Error(
                            "Payment server returned HTTP ${response.code}. Order stays pending."
                        )
                    }
                    val json = JSONObject(bodyStr)
                    val checkoutUrl = json.optString("checkoutUrl")
                    val providerOrderId = json.optString("providerOrderId")
                    if (!SecurityUtils.isValidHttpsUrl(checkoutUrl)) {
                        return@withContext PaymentInitResult.Error(
                            "Payment server did not return a valid HTTPS checkoutUrl."
                        )
                    }
                    PaymentInitResult.CheckoutUrlReady(
                        checkoutUrl = checkoutUrl,
                        providerOrderId = providerOrderId.ifBlank { "pending" }
                    )
                }
            } catch (e: Exception) {
                PaymentInitResult.Error(
                    e.localizedMessage ?: "Unable to reach payment backend. Order remains pending."
                )
            }
        }
    }
}
