package com.viewand.vpnview.model


import com.google.gson.annotations.SerializedName

data class Customer(
    @SerializedName("acct_group_id")
    var acctGroupId: Int = 0,
    @SerializedName("acct_status_id")
    var acctStatusId: Int = 0,
    @SerializedName("close_date")
    var closeDate: String = "",
    @SerializedName("cust_id")
    var custId: Int = 0,
    @SerializedName("cust_user_id")
    var custUserId: String = "",
    @SerializedName("metadata") var metadata: Map<String, Any> = mapOf(),
    @SerializedName("open_date")
    var openDate: String = "",
    @SerializedName("plans_info")
    var plansInfo: Any = Any(),
    @SerializedName("used_service")
    var usedService: Int = 0,
    @SerializedName("user_throttled")
    var userThrottled: Int = 0
)