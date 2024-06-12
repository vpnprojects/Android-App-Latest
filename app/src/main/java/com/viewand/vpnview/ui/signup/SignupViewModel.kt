package com.viewand.vpnview.ui.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.view.VPNView.utils.SessionManager
import com.viewand.vpnview.core.MainRepository
import com.viewand.vpnview.model.CusDbRes
import com.viewand.vpnview.model.CustDetailsRes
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
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class SignupViewModel @Inject constructor(
    private val mainRepository: MainRepository, private val sessionManager: SessionManager
) :
    ViewModel() {

    val signUpResponseWlDb = MutableLiveData(WLSbRes(apiStatus = -1))
    val signUpResponseCusDb = MutableLiveData(CusDbRes(message = ""))
    val customerExistence = MutableLiveData(WLSbRes(apiStatus = -1))
    var tempUserName = ""
    var tempPass = ""
    var tempPurchaseToken = ""

    var isFromSignUp = false
    var isInSignUp = false
    fun callBothSignUpApi(wlDbReqBody: WLDbReqBody, planCode: String, oldPurchaseToken: String) {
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
                        val monthCount = if (planCode == "1month") 1 else 12
                        val cal = Calendar.getInstance().apply { add(Calendar.MONTH, monthCount) }
                        val closeDa = SimpleDateFormat("yyyy-MM-dd").format(cal.time)
                        signUpResponseWlDb.postValue(res)
                        if (res.apiStatus == 1) {
                            callSignUpApiCustomerDb(
                                CustomerDbReqBody(
                                    acctGroupId = wlDbReqBody.acctGroupId,
                                    acctStatusId = 1,
                                    closeDate = closeDa,
                                    custId = res.custId,
                                    custPassword = wlDbReqBody.custPassword,
                                    custUserId = wlDbReqBody.custUserId,
                                    metadata = Metadata(
                                        emailAddress = wlDbReqBody.custUserId,
                                        subscriptionPlanName = planCode,
                                        oldPurchaseToken = oldPurchaseToken
                                    ),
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


    fun checkIfUserExists(userName: String): LiveData<WLSbRes> {
        val mainRes = MutableLiveData<WLSbRes>()
        val credentials = Credentials.basic("api-key", "7521d970c842c3efd60adbe83b62275d")
        CoroutineScope(Dispatchers.IO).launch {
            mainRepository.getCustomerDetails(
                url = "https://api.wlvpn.com/v2/customers/username/${userName}",
                credentials = credentials
            ).enqueue(object : Callback<CustDetailsRes> {
                override fun onResponse(
                    call: Call<CustDetailsRes>, response: Response<CustDetailsRes>
                ) {
                    val apiRes = response.body()
                    if (apiRes != null) {
                            customerExistence.postValue(
                                WLSbRes(
                                    apiStatus = apiRes.apiStatus,
                                    error = if (apiRes.apiStatus == 1) "User already exists with $userName" else "User does not exist"
                                )
                            )
                        if (apiRes.apiStatus == 1) {
                            tempPurchaseToken = apiRes.customer.metadata.oldPurchaseToken
                            sessionManager.setSubsPlanName(apiRes.customer.metadata.subscriptionPlanName)
                        }
                        mainRes.postValue(WLSbRes(apiStatus = 1))
                    }
                }

                override fun onFailure(call: Call<CustDetailsRes>, t: Throwable) {
                    customerExistence.postValue(
                        WLSbRes(apiStatus = -1, error = "Failed to check user")
                    )
                }
            })
        }
        return mainRes
    }
}