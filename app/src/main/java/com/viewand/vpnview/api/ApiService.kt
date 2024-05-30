package com.viewand.vpnview.api


import com.viewand.vpnview.model.CusDbRes
import com.viewand.vpnview.model.CustomerDbReqBody
import com.viewand.vpnview.model.WLDbReqBody
import com.viewand.vpnview.model.WLSbRes
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Url


interface ApiService {

    @POST
    fun signUpSaveToWLDB(
        @Header("Authorization") credentials: String,
        @Body loginRequestBody: WLDbReqBody,
        @Url url: String
    ): Call<WLSbRes>

    @POST
    fun signUpSaveToCustomerDb(
        @Header("X-AUTH-TOKEN") xAuthToken: String,
        @Body params: CustomerDbReqBody,
        @Url url: String
    ): Call<CusDbRes>


}