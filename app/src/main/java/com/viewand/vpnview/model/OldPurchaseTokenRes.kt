package com.viewand.vpnview.model


import com.google.gson.annotations.SerializedName

data class OldPurchaseTokenRes(
    @SerializedName("message")
    var message: String = "",
    @SerializedName("response_code")
    var responseCode: Int = 0,
    @SerializedName("status_code")
    var statusCode: Int = 0
)