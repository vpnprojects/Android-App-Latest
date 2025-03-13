package com.viewand.vpnview.core

import com.view.VPNView.roomdatabase.Maindatabse
import com.view.VPNView.roomdatabase.VpnPopCustom
import com.viewand.vpnview.api.ApiService
import com.viewand.vpnview.model.CustomerDbReqBody
import com.viewand.vpnview.model.WLDbReqBody
import com.viewand.vpnview.model.WLDbUpdateReqBody
import javax.inject.Inject

class MainRepository @Inject constructor(
    private val network: ApiService, private val database: Maindatabse
) {

    fun getPops(): List<VpnPopCustom> = database.PopDao().getAll()
    fun getfavPops(): List<VpnPopCustom> = database.PopDao().getFavserver()
    fun getcountryFavserver(): List<VpnPopCustom> = database.PopDao().getcountryFavserver()

    fun getselectedpop() = database.PopDao().getselectedserver()
    suspend fun getQCServer(
        geoLatitude: Double, geoLongitude: Double, geoCountryCode: String, geoCity: String
    ) = database.PopDao().getQCServer(
        geoLatitude, geoLongitude, geoCountryCode, geoCity
    )

    suspend fun insertAll(pops: List<com.view.VPNView.roomdatabase.VpnPopCustom>) =
        database.PopDao().insertAll(pops)

    suspend fun updatepop(pop: VpnPopCustom) = database.PopDao().update(pop)
    suspend fun selectARandomServer(pop: VpnPopCustom) = database.PopDao().selectARandomServer(pop)
    suspend fun updateallpoptofalse() = database.PopDao().updateAllToFalse()
     fun signUpSaveToWLDB(
        loginRequestBody: WLDbReqBody, url: String, credentials: String
    ) = network.signUpSaveToWLDB(credentials, loginRequestBody, url)
    fun updateToWLDB(
        loginRequestBody: WLDbUpdateReqBody, url: String, credentials: String
    ) = network.updateToWLDB(credentials, loginRequestBody, url)

    fun getCustomerDetails(url: String, credentials: String) =
        network.getCustomerDetails(credentials, url)

     fun signUpSaveToCustomerDb(
        xAuthToken: String, loginRequestBody: CustomerDbReqBody, url: String
    ) = network.signUpSaveToCustomerDb(xAuthToken, loginRequestBody, url)


    fun updateOldPurchaseToken(userName: String, oldPurchaseToken: String, url: String) =
        network.updateOldPurchaseToken(userName, oldPurchaseToken, url)
}