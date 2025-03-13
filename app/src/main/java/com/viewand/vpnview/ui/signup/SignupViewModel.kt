package com.viewand.vpnview.ui.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.view.VPNView.utils.SessionManager
import com.viewand.vpnview.core.MainRepository
import com.viewand.vpnview.model.CusDbRes
import com.viewand.vpnview.model.CustDetailsRes
import com.viewand.vpnview.model.CustomerDbReqBody
import com.viewand.vpnview.model.OldPurchaseTokenRes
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
import java.net.SocketTimeoutException
import java.text.SimpleDateFormat
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class SignupViewModel @Inject constructor(
    private val mainRepository: MainRepository, private val sessionManager: SessionManager
) :
    ViewModel() {

    val signUpResponseWlDb = MutableLiveData(WLSbRes(apiStatus = 0))
    val signUpResponseCusDb = MutableLiveData(CusDbRes(message = ""))
    val oldPurchaseTokenRes = MutableLiveData(OldPurchaseTokenRes(message = ""))
    val customerExistence = MutableLiveData(WLSbRes(apiStatus = -1))
    val updateCusRes = MutableLiveData(WLSbRes(apiStatus = -1))
    var tempUserName = ""
    var tempPass = ""
    var tempPurchaseToken = ""
    var tempCustomerId = ""
    var tempMetadata = hashMapOf<String, Any>()

    var isFromSignUp = false
    var isInSignUp = false
    var unrechable404HitCount = 0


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
                        if (res.apiStatus == 1) {
                            callSignUpApiCustomerDb(
                                CustomerDbReqBody(
                                    acctGroupId = wlDbReqBody.acctGroupId,
                                    acctStatusId = 1,
                                    closeDate = closeDa,
                                    custId = res.custId,
                                    custPassword = wlDbReqBody.custPassword,
                                    custUserId = wlDbReqBody.custUserId,
                                    metadata = mapOf(
                                        Pair("email_address", wlDbReqBody.custUserId),
                                        Pair("subscription_plan_name", planCode),
                                        Pair("old_purchase_token", oldPurchaseToken),
                                    ),
                                    openDate = SimpleDateFormat("yyyy-MM-dd").format(System.currentTimeMillis()),
                                    plansInfo = ""
                                )
                            )
                        } else {
                            signUpResponseWlDb.postValue(
                                WLSbRes(
                                    apiStatus = -1,
                                    error = "signUpSaveToWLDB: " + res.toString()
                                )
                            )
                        }
                    } else {
                        signUpResponseWlDb.postValue(
                            WLSbRes(apiStatus = -1, error = "signUpSaveToWLDB: Null Response")
                        )
                    }
                }

                override fun onFailure(call: Call<WLSbRes>, t: Throwable) {
                    signUpResponseWlDb.postValue(
                        WLSbRes(apiStatus = -1, error = "signUpSaveToWLDB: " + t.message.toString())
                    )
                }
            })
        }
    }

    fun callSignUpApiCustomerDb(loginRequestBody: CustomerDbReqBody) {
        CoroutineScope(Dispatchers.IO).launch {
            mainRepository.signUpSaveToCustomerDb(
                xAuthToken = "pU23AhR3LeiuVUwmvVgkWR8XRapbFTi5",
                loginRequestBody = loginRequestBody,
                url = "https://staging.vpnview.com/wp-json/vpn/v1/user/insert/"
            ).enqueue(object : Callback<CusDbRes> {
                override fun onResponse(call: Call<CusDbRes>, response: Response<CusDbRes>) {
                    val res = response.body()
                    if (res != null) {
                        if (res.message.contains("success")) {
                            signUpResponseCusDb.postValue(res)
                        } else if (res.message.contains("fail")) {
                            signUpResponseCusDb.postValue(CusDbRes(message = "callSignUpApiCustomerDb : User creation failed"))
                        }
                    } else {
                        signUpResponseCusDb.postValue(CusDbRes(message = "callSignUpApiCustomerDb : Null Response"))
                    }
                }

                override fun onFailure(call: Call<CusDbRes>, t: Throwable) {
                    signUpResponseCusDb.postValue(CusDbRes(message = "callSignUpApiCustomerDb : User creation failed"))

                }
            })
        }
    }

    fun updateOldPurchaseToken(userName: String, oldPurchaseToken: String) {
        CoroutineScope(Dispatchers.IO).launch {
            mainRepository.updateOldPurchaseToken(
                userName,
                oldPurchaseToken,
                url = "https://appapi.vpnview.com/update-old-purchase-token"
            ).enqueue(object : Callback<OldPurchaseTokenRes> {
                override fun onResponse(
                    call: Call<OldPurchaseTokenRes>, response: Response<OldPurchaseTokenRes>
                ) {
                    val res = response.body()
                    if (res != null) {
                        if (res.responseCode == 1) {
                            oldPurchaseTokenRes.postValue(res)
                        } else {
                            oldPurchaseTokenRes.postValue(
                                OldPurchaseTokenRes(
                                    responseCode = -1,
                                    message = "updateOldPurchaseToken: " + res.toString()
                                )
                            )
                        }
                    } else {
                        oldPurchaseTokenRes.postValue(
                            OldPurchaseTokenRes(
                                responseCode = -1,
                                message = "updateOldPurchaseToken: response null"
                            )
                        )
                    }
                }

                override fun onFailure(call: Call<OldPurchaseTokenRes>, t: Throwable) {
                    oldPurchaseTokenRes.postValue(
                        OldPurchaseTokenRes(
                            responseCode = -1,
                            message = "updateOldPurchaseToken: " + t.message.toString()
                        )
                    )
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
                            tempCustomerId = apiRes.customer.custUserId
                            tempPurchaseToken =
                                if (apiRes.customer.metadata["old_purchase_token"].toString() == "") "none" else apiRes.customer.metadata["old_purchase_token"].toString()
                            sessionManager.setSubsPlanName(apiRes.customer.metadata["subscription_plan_name"].toString())
                            tempMetadata.putAll(apiRes.customer.metadata)
                        } else {
                            mainRes.postValue(
                                WLSbRes(
                                    apiStatus = -1,
                                    error = "Failed to check user : " + apiRes.toString()
                                )
                            )
                        }
                        mainRes.postValue(WLSbRes(apiStatus = 1))
                    } else {
                        mainRes.postValue(
                            WLSbRes(apiStatus = -1, error = "Failed to check user : Null Response")
                        )
                    }
                }

                override fun onFailure(call: Call<CustDetailsRes>, t: Throwable) {
                    if (t is SocketTimeoutException) {
                        mainRes.postValue(
                            WLSbRes(apiStatus = 222, error = "Failed to check user")
                        )
                    }
                    customerExistence.postValue(
                        WLSbRes(apiStatus = -1, error = "Failed to check user")
                    )
                }
            })
        }
        return mainRes
    }
}