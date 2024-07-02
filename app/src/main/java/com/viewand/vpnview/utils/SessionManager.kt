package com.view.VPNView.utils

import android.content.SharedPreferences
import javax.inject.Inject

class SessionManager @Inject constructor(private val preferences: SharedPreferences) {

    fun getUserName() = preferences.getString("username", "") ?: ""

    fun setUserName(value: String) {
        preferences.edit().putString("username", value).apply()
    }

    fun getconnecting() = preferences.getBoolean("connecting", true)
    fun setconnecting(value: Boolean) {
        preferences.edit().putBoolean("connecting", value).apply()

    }

    fun getconnected() = preferences.getBoolean("vpnconnected", false)
    fun setconnected(value: Boolean) {
        preferences.edit().putBoolean("vpnconnected", value).apply()

    }

    fun getIsConnected() = preferences.getBoolean("IsVPNConnected", false)
    fun setIsConnected(value: Boolean) {
        preferences.edit().putBoolean("IsVPNConnected", value).apply()

    }

    fun getUserPass() = preferences.getString("password", "") ?: ""
    fun setUserPass(value: String) {
        preferences.edit().putString("password", value).apply()
    }


    fun getExpireEpoch() = preferences.getString("expireEpoch", "0") ?: "0"
    fun setExpireEpoch(value: String) {
        preferences.edit().putString("expireEpoch", value).apply()
    }

    fun getCurrentlySelectedProtocol() = preferences.getString("currentlySelectedProtocol", "")
    fun setCurrentlySelectedProtocol(value: String) {
        preferences.edit().putString("currentlySelectedProtocol", value).apply()
    }

    fun getCurrentlySelectedtcpudpProtocol() =
        preferences.getString("currentlySelectedtcpudpProtocol", "")

    fun setCurrentlySelectedtcpudpProtocol(value: String) {
        preferences.edit().putString("currentlySelectedtcpudpProtocol", value).apply()
    }
    fun getSubsPlanName() = preferences.getString("subsPlanName", "")

    fun setSubsPlanName(value: String) {
        preferences.edit().putString("subsPlanName", value).apply()
    }
}