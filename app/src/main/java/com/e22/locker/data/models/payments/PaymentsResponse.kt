package com.e22.locker.data.models.payments

import com.google.gson.annotations.SerializedName

data class PaymentsResponse(
    val data: List<PaymentsResponseList>,
)

data class PaymentsPaginationResponse(
    val data: List<PaymentsResponseList>,
    val total: Int? = 0,
    val enableAdvancePayments: Boolean? = false,
    val limit: Int? = 0,
    val skip: Int? = 0
)

data class PaymentsResponseList(

    @SerializedName("id")
    val id: String,

    @SerializedName("credit_id")
    val creditId: String,

    @SerializedName("monthly_payment")
    val monthlyPayment: Long,

    @SerializedName("description")
    val description: String,

    @SerializedName("amount")
    val amount: Double,

    @SerializedName("date_due")
    val dateDue: String,


    @SerializedName("status")
    val status: Int,

    @SerializedName("paid_at")
    val paidAt: Any?,

    @SerializedName("invoice_pdf")
    val invoicePdf: Any?,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String,

    @SerializedName("enablePayment")
    val enablePayment: Boolean = false
)
