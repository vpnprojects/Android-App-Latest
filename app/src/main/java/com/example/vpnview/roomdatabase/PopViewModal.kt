package com.example.vpnview.roomdatabase

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.vpnview.ViewVpnApplication
import com.gentlebreeze.vpn.sdk.model.VpnGeoData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel

class PopViewModal @Inject constructor(
    private val mainRepository: MainRepository
) : ViewModel() {
    val serverList = MutableLiveData<List<VpnPopCustom>>()
    val favserverlist = MutableLiveData<List<VpnPopCustom>>()
    val vpnGeoData=MutableLiveData<VpnGeoData>()
    val selectedpop = MutableLiveData<VpnPopCustom>()
    val isInsertCompleted = MutableLiveData(false)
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

    fun getPops() {

        CoroutineScope(Dispatchers.Main).launch {
            var poplist: List<VpnPopCustom>? = null
            CoroutineScope(Dispatchers.IO).launch {
                poplist = mainRepository.getPops()
            }.invokeOnCompletion {
                if (it == null && poplist != null) {
                    serverList.postValue(poplist!!)
                }
            }
        }

    }
    fun getgeodata(){
        CoroutineScope(Dispatchers.Main).launch {
            var geodata:VpnGeoData?=null
            CoroutineScope(Dispatchers.IO).launch {
                ViewVpnApplication.vpnSdk?.fetchGeoInfo()?.subscribe({vpnGeoData ->
                    geodata=vpnGeoData

                })
                {

                }
            }.invokeOnCompletion {

                if (it==null&& geodata!=null){
                  vpnGeoData.postValue(geodata!!)

                }
                Log.e("ipgeo", "${geodata}")

            }
        }
    }

    fun getLastSelectedServer(): VpnPopCustom {
        return mainRepository.getselectedpop()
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

    fun updatepop(pop: VpnPopCustom) {
        CoroutineScope(Dispatchers.Main).launch {
            CoroutineScope(Dispatchers.IO).launch {
                mainRepository.updatepop(pop)
            }.invokeOnCompletion { throwable ->

            }
        }
    }

    fun updateallpoptofalse() {
        CoroutineScope(Dispatchers.Main).launch {
            CoroutineScope(Dispatchers.IO).launch {
                mainRepository.updateallpoptofalse()
            }.invokeOnCompletion { throwable ->

            }
        }
    }


}