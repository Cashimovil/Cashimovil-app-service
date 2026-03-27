package com.e22.locker.data.models.jwt

import com.google.gson.annotations.SerializedName

data class JwtData(

    @SerializedName("userId") var userId: String? = null,
    @SerializedName("rolId") var rolId: String? = null,
    @SerializedName("distributorId") var distributorId: String? = null,
    @SerializedName("roleGroup") var roleGroup: String? = null,
    @SerializedName("role") var role: String? = null,
    @SerializedName("fullName") var fullName: String? = null,
    @SerializedName("email") var email: String? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("lastName") var lastName: String? = null,
    @SerializedName("creditActive") var creditActive: String? = null,
    @SerializedName("creditRequest") var creditRequest: String? = null,
    @SerializedName("phone") var phone: String? = "",
    @SerializedName("imei") var imei: String? = null,
    @SerializedName("iat") var iat: Int? = null,
    @SerializedName("exp") var exp: Int? = null,
    @SerializedName("aud") var aud: String? = null,
    @SerializedName("iss") var iss: String? = null,
    @SerializedName("sub") var sub: String? = null

)