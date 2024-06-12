package com.viewand.vpnview.model


import com.google.gson.annotations.SerializedName

data class Metadata(
    @SerializedName("email_address") var emailAddress: String = "",
    @SerializedName("subscription_plan_name") var subscriptionPlanName: String = "Free",
    @SerializedName("old_purchase_token") var oldPurchaseToken: String = ""
)