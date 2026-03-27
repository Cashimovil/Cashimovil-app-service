package com.e22.locker.data.models.payments

import com.google.gson.annotations.SerializedName

data class OxxoPayCreateResponse(
    val livemode: Boolean,
    val amount: Long,
    val currency: String,
    @SerializedName("payment_status")
    val paymentStatus: String,
    @SerializedName("amount_refunded")
    val amountRefunded: Long,
    @SerializedName("customer_info")
    val customerInfo: CustomerInfo,
    @SerializedName("shipping_contact")
    val shippingContact: Any?,
    val channel: Any?,
    @SerializedName("fiscal_entity")
    val fiscalEntity: Any?,
    @SerializedName("object")
    val object_field: String,
    val id: String,
    val metadata: Metadata,
    @SerializedName("is_refundable")
    val isRefundable: Boolean,
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("updated_at")
    val updatedAt: Long,
    @SerializedName("line_items")
    val lineItems: LineItems,
    @SerializedName("shipping_lines")
    val shippingLines: Any?,
    @SerializedName("tax_lines")
    val taxLines: Any?,
    @SerializedName("discount_lines")
    val discountLines: Any?,
    val charges: Charges,
    @SerializedName("partial_reference")
    val partialReference: Any?,
    @SerializedName("payments_info")
    val paymentsInfo: Any?,
)

data class CustomerInfo(
    val email: String,
    val phone: String,
    val name: String,
    val corporate: Boolean,
    @SerializedName("customer_id")
    val customerId: Any?,
    @SerializedName("object")
    val object_field: String,
)

data class Metadata(
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("payment_id")
    val paymentId: String,
)

data class LineItems(
    @SerializedName("object")
    val object_field: String,
    @SerializedName("has_more")
    val hasMore: Boolean,
    val total: Long,
    val data: List<Daum>,
)

data class Daum(
    val name: String,
    val description: Any?,
    @SerializedName("unit_price")
    val unitPrice: Long,
    val quantity: Long,
    val sku: Any?,
    val tags: Any?,
    val brand: Any?,
    val type: Any?,
    @SerializedName("object")
    val object_field: String,
    val id: String,
    @SerializedName("parent_id")
    val parentId: String,
    val metadata: Map<String, Any>,
    @SerializedName("antifraud_info")
    val antifraudInfo: Map<String, Any>,
)

data class Charges(
    @SerializedName("object")
    val object_field: String,
    @SerializedName("has_more")
    val hasMore: Boolean,
    val total: Long,
    val data: List<Daum2>,
)

data class Daum2(
    val id: String,
    val livemode: Boolean,
    @SerializedName("created_at")
    val createdAt: Long,
    val currency: String,
    @SerializedName("failure_code")
    val failureCode: Any?,
    @SerializedName("failure_message")
    val failureMessage: Any?,
    val channel: Any?,
    @SerializedName("payment_method")
    val paymentMethod: PaymentMethod,
    @SerializedName("object")
    val object_field: String,
    @SerializedName("device_fingerprint")
    val deviceFingerprint: String,
    val description: String,
    @SerializedName("is_refundable")
    val isRefundable: Boolean,
    @SerializedName("reference_id")
    val referenceId: Any?,
    val status: String,
    val amount: Long,
    @SerializedName("paid_at")
    val paidAt: Any?,
    @SerializedName("customer_id")
    val customerId: String,
    @SerializedName("order_id")
    val orderId: String,
    val refunds: Any?,
)

data class PaymentMethod(
    @SerializedName("service_name")
    val serviceName: String,
    @SerializedName("barcode_url")
    val barcodeUrl: String,
    val store: Any?,
    @SerializedName("auth_code")
    val authCode: Any?,
    @SerializedName("object")
    val object_field: String,
    val type: String,
    @SerializedName("expires_at")
    val expiresAt: Long,
    @SerializedName("store_name")
    val storeName: String,
    val reference: String,
    @SerializedName("cashier_id")
    val cashierId: Any?,
)
