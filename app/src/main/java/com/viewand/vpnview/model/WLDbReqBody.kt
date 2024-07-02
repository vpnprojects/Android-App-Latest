package com.viewand.vpnview.model


import com.google.gson.annotations.SerializedName

data class WLDbReqBody(
    @SerializedName("acct_group_id") var acctGroupId: Int = 0,
    @SerializedName("cust_password") var custPassword: String = "",
    @SerializedName("cust_user_id") var custUserId: String = "",
    @SerializedName("close_date") var closeDate: String = "",
    @SerializedName("metadata") var metadata: Map<String, Any> = mapOf(),
    @SerializedName("plans_info") var plansInfo: Any? = null
)