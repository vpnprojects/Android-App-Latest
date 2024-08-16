package com.viewand.vpnview.api


import com.viewand.vpnview.model.CusDbRes
import com.viewand.vpnview.model.CustDetailsRes
import com.viewand.vpnview.model.CustomerDbReqBody
import com.viewand.vpnview.model.OldPurchaseTokenRes
import com.viewand.vpnview.model.WLDbReqBody
import com.viewand.vpnview.model.WLDbUpdateReqBody
import com.viewand.vpnview.model.WLSbRes
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Url


interface ApiService {

    @POST
    fun signUpSaveToWLDB(
        @Header("Authorization") credentials: String,
        @Body loginRequestBody: WLDbReqBody,
        @Url url: String
    ): Call<WLSbRes>

    @PUT
    fun updateToWLDB(
        @Header("Authorization") credentials: String,
        @Body loginRequestBody: WLDbUpdateReqBody,
        @Url url: String
    ): Call<WLSbRes>
    @GET
    fun getCustomerDetails(
        @Header("Authorization") credentials: String, @Url url: String
    ): Call<CustDetailsRes>

    @POST
    fun signUpSaveToCustomerDb(
        @Header("X-AUTH-TOKEN") xAuthToken: String,
        @Body params: CustomerDbReqBody,
        @Url url: String
    ): Call<CusDbRes>

    @FormUrlEncoded
    @POST
    fun updateOldPurchaseToken(
        @Field("username") userName: String,
        @Field("old_purchase_token") oldPurchaseToken: String,
        @Url url: String
    ): Call<OldPurchaseTokenRes>

/*    @GET
    fun getCurrentIPInfo(@Url url: String): Call<IpInfoRes>*/


}