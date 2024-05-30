package com.viewand.vpnview.ui.signup

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.viewand.vpnview.core.MainRepository
import com.viewand.vpnview.model.CusDbRes
import com.viewand.vpnview.model.CustomerDbReqBody
import com.viewand.vpnview.model.Metadata
import com.viewand.vpnview.model.WLDbReqBody
import com.viewand.vpnview.model.WLSbRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Credentials
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import javax.inject.Inject

@HiltViewModel
class SignupViewModel @Inject constructor(private val mainRepository: MainRepository) :
    ViewModel() {

    val signUpResponseWlDb = MutableLiveData(WLSbRes(apiStatus = -1))
    val signUpResponseCusDb = MutableLiveData(CusDbRes())

    fun callSignUpApiWLDb(wlDbReqBody: WLDbReqBody) {
        val credentials = Credentials.basic("api-key", "7521d970c842c3efd60adbe83b62275d")
        CoroutineScope(Dispatchers.IO).launch {
            mainRepository.signUpSaveToWLDB(
                loginRequestBody = wlDbReqBody,
                url = "https://api.wlvpn.com/v2/customers/",
                credentials = credentials
            ).enqueue(object : Callback<WLSbRes> {
                override fun onResponse(call: Call<WLSbRes>, response: Response<WLSbRes>) {
                    val res = response.body()
                    if (res != null) {
                        signUpResponseWlDb.postValue(res)
                        if (res.apiStatus == 1) {
                            callSignUpApiCustomerDb(
                                CustomerDbReqBody(
                                    acctGroupId = wlDbReqBody.acctGroupId,
                                    acctStatusId = 5,
                                    closeDate = "0000-00-00",
                                    custId = res.custId,
                                    custPassword = wlDbReqBody.custPassword,
                                    custUserId = wlDbReqBody.custUserId,
                                    metadata = Metadata(emailAddress = wlDbReqBody.custUserId),
                                    openDate = SimpleDateFormat("yyyy-MM-dd").format(System.currentTimeMillis()),
                                    plansInfo = ""
                                )
                            )
                        }
                    }
                }

                override fun onFailure(call: Call<WLSbRes>, t: Throwable) {
                    signUpResponseWlDb.postValue(WLSbRes(apiStatus = -1))
                }
            })
        }
    }

    fun callSignUpApiCustomerDb(loginRequestBody: CustomerDbReqBody) {
        CoroutineScope(Dispatchers.IO).launch {
            mainRepository.signUpSaveToCustomerDb(
                xAuthToken = "pU23AhR3LeiuVUwmvVgkWR8XRapbFTi5",
                loginRequestBody = loginRequestBody,
                url = "https://staging.vpnview.com/wp-json/vpn/v1/user/"
            ).enqueue(object : Callback<CusDbRes> {
                override fun onResponse(call: Call<CusDbRes>, response: Response<CusDbRes>) {
                    val res = response.body()
                    if (res != null) {
                        if (res.message.contains("success")) {
                            signUpResponseCusDb.postValue(res)
                        } else if (res.message.contains("fail")) {
                            signUpResponseCusDb.postValue(CusDbRes(message = "User creation failed"))
                        }
                    }
                }

                override fun onFailure(call: Call<CusDbRes>, t: Throwable) {
                    signUpResponseCusDb.postValue(CusDbRes(message = "User creation failed"))
                }
            })
        }
    }
}