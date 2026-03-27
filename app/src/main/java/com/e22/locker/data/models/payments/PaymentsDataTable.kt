package com.e22.locker.data.models.payments

import com.google.gson.annotations.SerializedName

data class PaymentsDataTable(

    @SerializedName("id")
    val id: String,

    @SerializedName("date_due")
    val dateDue: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("amount")
    val amount: String,

    @SerializedName("status")
    val status: PaymentDataDraw,

    @SerializedName("enablePayment")
    val enablePayment: Boolean = false

)