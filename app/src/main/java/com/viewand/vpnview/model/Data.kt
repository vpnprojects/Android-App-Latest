package com.viewand.vpnview.model


import com.google.gson.annotations.SerializedName

data class Data(
    @SerializedName("status")
    var status: Int = 0
)