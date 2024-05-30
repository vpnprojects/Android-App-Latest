package com.viewand.vpnview.model

import com.google.gson.annotations.SerializedName


data class WLSbRes(
    @SerializedName("api_status") var apiStatus: Int = 0,
    @SerializedName("cust_id") var custId: Int = 0,
    @SerializedName("error") var error: String = ""
)