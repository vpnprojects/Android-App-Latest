package com.viewand.vpnview.model


import com.google.gson.annotations.SerializedName

data class CusDbRes(
    @SerializedName("code") var code: String? = null,
    @SerializedName("data") var metaData: Data? = null,
    @SerializedName("message") var message: String = ""
)