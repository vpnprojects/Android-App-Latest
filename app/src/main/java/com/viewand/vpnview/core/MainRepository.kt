package com.viewand.vpnview.core

import com.viewand.vpnview.api.ApiService
import com.viewand.vpnview.model.CustomerDbReqBody
import com.viewand.vpnview.model.WLDbReqBody
import javax.inject.Inject

class MainRepository @Inject constructor(private val network: ApiService) {
     fun signUpSaveToWLDB(
        loginRequestBody: WLDbReqBody, url: String, credentials: String
    ) = network.signUpSaveToWLDB(credentials, loginRequestBody, url)

     fun signUpSaveToCustomerDb(
        xAuthToken: String, loginRequestBody: CustomerDbReqBody, url: String
    ) = network.signUpSaveToCustomerDb(xAuthToken, loginRequestBody, url)
}