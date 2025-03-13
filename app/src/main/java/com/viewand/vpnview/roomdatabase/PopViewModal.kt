package com.view.VPNView.roomdatabase

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gentlebreeze.vpn.sdk.model.VpnGeoData
import com.view.VPNView.ViewVpnApplication
import com.viewand.vpnview.core.MainRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel

class PopViewModal @Inject constructor(
    private val mainRepository: MainRepository
) : ViewModel() {
    val vpnconnectionstate: MutableLiveData<com.view.VPNView.ConnectionState> =
        MutableLiveData(com.view.VPNView.ConnectionState.Disconnected)
    val serverList = MutableLiveData<List<VpnPopCustom>>()
    val favserverlist = MutableLiveData<List<VpnPopCustom>>()
    val favservercountrylist = MutableLiveData<List<VpnPopCustom>>()

    val vpnGeoData = MutableLiveData<VpnGeoData>()
    val selectedpop = MutableLiveData<VpnPopCustom>()
    val isInsertCompleted = MutableLiveData(false)
    val latestGeoData = MutableLiveData<VpnGeoData>()

    fun insert(pops: List<VpnPopCustom>) {
        CoroutineScope(Dispatchers.Main).launch {
            CoroutineScope(Dispatchers.IO).launch {
                mainRepository.insertAll(pops)
            }.invokeOnCompletion {
                if (it == null) {
                    isInsertCompleted.postValue(true)
                }
            }
        }
    }

    fun getPops(): LiveData<List<VpnPopCustom>> {
        var popCustom = MutableLiveData<List<VpnPopCustom>>()
        CoroutineScope(Dispatchers.Main).launch {
            var poplist: List<VpnPopCustom>? = null
            CoroutineScope(Dispatchers.IO).launch {
                poplist = mainRepository.getPops()
            }.invokeOnCompletion {
                if (it == null && poplist != null) {
                    serverList.postValue(poplist!!)
                    popCustom.postValue(poplist!!)
                }
            }
        }
        return popCustom
    }

    fun getgeodata() {
        CoroutineScope(Dispatchers.Main).launch {
            var geodata: VpnGeoData? = null
            CoroutineScope(Dispatchers.IO).launch {
                ViewVpnApplication.vpnSdk?.fetchGeoInfo()?.subscribe({ vpnGeoData ->
                    geodata = vpnGeoData

                }) {

                }
            }.invokeOnCompletion {

                if (it == null && geodata != null) {
                    vpnGeoData.postValue(geodata!!)

                }

            }
        }
    }

    fun getLastSelectedServer(): VpnPopCustom? {
        return mainRepository.getselectedpop()
    }

    fun updateQCServer(
        geoLatitude: Double, geoLongitude: Double, geoCountryCode: String, geoCity: String
    ) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val qcData =
                    mainRepository.getQCServer(geoLatitude, geoLongitude, geoCountryCode, geoCity)
                if (qcData != null) {
                    val tempServer = VpnPopCustom(
                        name = qcData.name,
                        city = qcData.city,
                        country = qcData.country,
                        countryCode = qcData.countryCode,
                        latitude = qcData.latitude,
                        longitude = qcData.longitude,
                        serverCount = qcData.serverCount,
                        isFav = false,
                        iscountryFav = false,
                        isserverconnected = true
                    )
                    mainRepository.updateallpoptofalse()
                    mainRepository.updatepop(tempServer)
                }
            }
        }

    }

    fun getfavPops() {

        CoroutineScope(Dispatchers.Main).launch {
            var favpoplist: List<VpnPopCustom>? = null
            CoroutineScope(Dispatchers.IO).launch {
                favpoplist = mainRepository.getfavPops()
            }.invokeOnCompletion {
                if (it == null && favpoplist != null) {
                    favserverlist.postValue(favpoplist!!)
                }
            }
        }

    }

    fun getfavcountryPops() {

        CoroutineScope(Dispatchers.Main).launch {
            var favpoplist: List<VpnPopCustom>? = null
            CoroutineScope(Dispatchers.IO).launch {
                favpoplist = mainRepository.getcountryFavserver()
            }.invokeOnCompletion {
                if (it == null && favpoplist != null) {
                    favservercountrylist.postValue(favpoplist!!)
                }
            }
        }

    }

    fun updatepop(pop: VpnPopCustom): LiveData<Boolean> {
        val tempIsComplete = MutableLiveData(false)
        viewModelScope.launch {
            CoroutineScope(Dispatchers.IO).launch {
                mainRepository.updatepop(pop)
            }.invokeOnCompletion {
                tempIsComplete.postValue(true)
            }
        }
        return tempIsComplete
    }

    fun updateallpoptofalse(): LiveData<Boolean> {
        val tempIsComplete = MutableLiveData(false)
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                mainRepository.updateallpoptofalse()
                tempIsComplete.postValue(true)
            }
        }
        return tempIsComplete

    }


    fun selectARandomServer(vpnPopCustom: VpnPopCustom) {
        viewModelScope.launch {
            CoroutineScope(Dispatchers.IO).launch {
                mainRepository.selectARandomServer(vpnPopCustom)
            }
        }
    }


}