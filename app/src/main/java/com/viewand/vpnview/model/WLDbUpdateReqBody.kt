package com.viewand.vpnview.model


import com.google.gson.annotations.SerializedName

data class WLDbUpdateReqBody(
    @SerializedName("acct_group_id") var acctGroupId: Int = 0,
    @SerializedName("acct_status_id") var accoutStatusId: Int = 0,
    @SerializedName("metadata") var metadata: Map<String, Any> = mapOf(),
)