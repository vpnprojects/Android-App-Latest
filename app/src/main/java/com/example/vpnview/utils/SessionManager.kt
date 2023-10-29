package com.example.vpnview.utils

import android.content.SharedPreferences
import javax.inject.Inject

class SessionManager @Inject constructor(private val preferences: SharedPreferences) {

    fun getUserName() = preferences.getString("username", "")

    fun setUserName(value: String) {
        preferences.edit().putString("username", value).apply()
    }

    fun getLogout() = preferences.getBoolean("logout", true)
    fun setLastselectedsServer(value: Boolean) {
        preferences.edit().putBoolean("lastselectedserver", value).apply()

    }

    fun getUserPass() = preferences.getString("password", "")
    fun setUserPass(value: String) {
        preferences.edit().putString("password", value).apply()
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
}