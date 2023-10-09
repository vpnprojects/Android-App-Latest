package com.example.vpnview

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import com.gentlebreeze.http.api.MirrorsConfiguration
import com.gentlebreeze.vpn.sdk.IVpnSdk
import com.gentlebreeze.vpn.sdk.VpnSdk
import com.gentlebreeze.vpn.sdk.config.SdkConfig
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp

class ViewVpnApplication : Application() {
    override fun onCreate() {

        super.onCreate()

//    public constructor(accountName: kotlin.String, apiKey: kotlin.String,
//    authSuffix: kotlin.String, client: kotlin.String, apiHost: kotlin.String,
//    apiHostMirrorConfiguration: com.gentlebreeze.http.api.MirrorsConfiguration,
//    ipGeoUrl: kotlin.String, apiLoginEndpoint: kotlin.String,
//    apiLogoutEndpoint: kotlin.String, apiTokenRefreshEndpoint: kotlin.String,
//    apiProtocolListEndpoint: kotlin.String, apiServerListEndpoint: kotlin.String,
//    apiLimitsEndpoint: kotlin.String) { /* compiled code */ }

        VpnSdk.init(
            this, SdkConfig(
                BuildConfig.ACCOUNT_NAME,
                BuildConfig.API_KEY,
                BuildConfig.AUTH_SUFFIX,
                BuildConfig.CLIENT,
                BuildConfig.BASE_HOSTNAME,
                MirrorsConfiguration(),
                BuildConfig.IP_GEO,
                BuildConfig.LOGIN_API,
                com.gentlebreeze.vpn.sdk.BuildConfig.LOGOUT_API,
                BuildConfig.REFRESH_API,
                BuildConfig.PROTOCOL_LIST_API,
                BuildConfig.SERVER_LIST_API,
                com.gentlebreeze.vpn.sdk.BuildConfig.LIMITS_API
            )
        ).also { vpnSdk = it }


    }

    fun disconnect(context: Context) {

        val notificationManager = context
            .getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        notificationManager.cancel("VpnNotifications", 1001)

        vpnSdk?.disconnect()
            ?.subscribe({ aBoolean ->
                // Disconnected from Receiver
            }) { throwable ->
                // Failed to disconnect
            }
    }

    companion object {
        var vpnSdk: IVpnSdk? = null
    }
}