package com.viewand.vpnview.model


import com.google.gson.annotations.SerializedName

data class CustDetailsRes(
    @SerializedName("api_status")
    var apiStatus: Int = 0,
    @SerializedName("customer")
    var customer: Customer = Customer()
)