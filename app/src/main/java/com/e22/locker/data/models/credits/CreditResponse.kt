package com.e22.locker.data.models.credits

import com.google.gson.annotations.SerializedName

data class CreditResponse(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("amount")
    var amount: Double? = null,
    @SerializedName("commission")
    var commission: String? = null,
    @SerializedName("interests")
    var interests: String? = null,
    @SerializedName("total")
    var total: Double? = null,
    @SerializedName("rate")
    var rate: Double? = null,
    @SerializedName("terms")
    var terms: Int? = null,
    @SerializedName("description")
    var description: String? = null,
    @SerializedName("payment_day")
    var paymentDay: String? = null,
    @SerializedName("start_date")
    var startDate: String? = null,
    @SerializedName("end_date")
    var endDate: String? = null,
    @SerializedName("product_id")
    var productId: String? = null,
    @SerializedName("imei")
    var imei: String? = null,
    @SerializedName("serial_number")
    var serialNumber: String? = null,
    @SerializedName("phone_number")
    var phoneNumber: String? = null,
    @SerializedName("distributor_id")
    var distributorId: String? = null,
    @SerializedName("client_id")
    var clientId: String? = null,
    @SerializedName("url_callback")
    var urlCallback: String? = null,
    @SerializedName("code")
    var code: String? = null,
    @SerializedName("term_type")
    var termType: String? = null,
    @SerializedName("unit_price")
    var unitPrice: Double? = null,
    @SerializedName("status")
    var status: Int? = null,
    @SerializedName("subscription_id")
    var subscriptionId: String? = null,
    @SerializedName("model")
    var model: String? = null,
    @SerializedName("color")
    var color: String? = null,
    @SerializedName("storage_capacity")
    var storageCapacity: String? = null,
    @SerializedName("created_at")
    var createdAt: String? = null,
    @SerializedName("updated_at")
    var updatedAt: String? = null,
    @SerializedName("client")
    var client: Client?,
    @SerializedName("product")
    var product: Product?
)


data class Client(

    @SerializedName("id") var id: String? = null,
    @SerializedName("rol_id") var rolId: String? = null,
    @SerializedName("full_name") var fullName: String? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("last_name") var lastName: String? = null,
    @SerializedName("email") var email: String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("is_blocked") var isBlocked: Int? = null,
    @SerializedName("distributor_id") var distributorId: String? = null,
    @SerializedName("rfc") var rfc: String? = null,
    @SerializedName("curp") var curp: String? = null,
    @SerializedName("ine_id") var ineId: String? = null,
    @SerializedName("phone") var phone: String? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null

)

data class Product(

    @SerializedName("id") var id: String? = null,
    @SerializedName("model") var model: String? = null,
    @SerializedName("color") var color: String? = null,
    @SerializedName("storage_capacity") var storageCapacity: String? = null,
    @SerializedName("plan") var plan: String? = null,
    @SerializedName("payment_termns") var paymentTermns: Int? = null,
    @SerializedName("term_type") var termType: String? = null,
    @SerializedName("payment_amount") var paymentAmount: String? = null,
    @SerializedName("forfeit_amount") var forfeitAmount: String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null,
    @SerializedName("productFile") var productFile: ArrayList<ProductFile> = arrayListOf()

)

data class ProductFile(

    @SerializedName("id") var id: String? = null,
    @SerializedName("file_name") var fileName: String? = null,
    @SerializedName("path") var path: String? = null,
    @SerializedName("type_file") var typeFile: String? = null,
    @SerializedName("product_id") var productId: String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null

)

