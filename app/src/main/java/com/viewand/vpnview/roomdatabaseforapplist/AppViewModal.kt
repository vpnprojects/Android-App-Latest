package com.viewand.vpnview.roomdatabaseforapplist

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.viewand.vpnview.ViewVpnApplication
import com.gentlebreeze.vpn.sdk.model.VpnGeoData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel

class AppViewModal @Inject constructor(
    private val appmainRepository: AppMainRepository
) : ViewModel() {
    val appList = MutableLiveData<List<AppCustom>>()
    val selectedapplist = MutableLiveData<List<AppCustom>>()
    val disselectedapplist = MutableLiveData<List<AppCustom>>()

    val isInsertCompleted = MutableLiveData(false)
    fun insertapps(apps: List<AppCustom>) {
        CoroutineScope(Dispatchers.Main).launch {
            CoroutineScope(Dispatchers.IO).launch {
                appmainRepository.insertAllapps(apps)
                Log.e("in app viewmodel", "${apps}")
            }.invokeOnCompletion {
                if (it == null) {
                    isInsertCompleted.postValue(true)
                }
            }
        }
    }

    fun getapps() {

        CoroutineScope(Dispatchers.Main).launch {
            var applist: List<AppCustom>? = null
            CoroutineScope(Dispatchers.IO).launch {
                applist = appmainRepository.getAllApps()
            }.invokeOnCompletion {
                if (it == null && applist != null) {
                    appList.postValue(applist!!)
                }
            }
        }

    }


    fun getSelectedapps() {

        CoroutineScope(Dispatchers.Main).launch {
            var selectedapp: List<AppCustom>? = null
            CoroutineScope(Dispatchers.IO).launch {
                selectedapp = appmainRepository.getSelectedApps()
            }.invokeOnCompletion {
                if (it == null && selectedapp != null) {
                    selectedapplist.postValue(selectedapp!!)
                }
            }
        }

    }

    fun getdiselectedapp(): List<AppCustom> {
        return appmainRepository.getdisSelectedApps()
    }

    fun getdisSelectedapps() {

        CoroutineScope(Dispatchers.Main).launch {
            var disselectedapp: List<AppCustom>? = null
            CoroutineScope(Dispatchers.IO).launch {
                disselectedapp = appmainRepository.getdisSelectedApps()
            }.invokeOnCompletion {
                if (it == null && disselectedapp != null) {
                    disselectedapplist.postValue(disselectedapp!!)
                }
            }
        }

    }

    fun updateapp(app: AppCustom) {
        CoroutineScope(Dispatchers.Main).launch {
            CoroutineScope(Dispatchers.IO).launch {
                appmainRepository.updateapp(app)
            }.invokeOnCompletion { throwable ->
                getSelectedapps()
                getdisSelectedapps()
            }
        }
    }


}