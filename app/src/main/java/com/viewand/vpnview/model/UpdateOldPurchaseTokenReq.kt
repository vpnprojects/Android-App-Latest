package com.viewand.vpnview.model


import com.google.gson.annotations.SerializedName

data class UpdateOldPurchaseTokenReq(
    @SerializedName("old_purchase_token")
    var oldPurchaseToken: String = "",
    @SerializedName("username:")
    var username: String = ""
)