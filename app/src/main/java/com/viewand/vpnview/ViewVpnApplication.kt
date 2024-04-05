package com.viewand.vpnview

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import com.viewand.vpnview.ui.logs.LogTree
import com.gentlebreeze.http.api.MirrorsConfiguration
import com.gentlebreeze.vpn.sdk.IVpnSdk
import com.gentlebreeze.vpn.sdk.VpnSdk
import com.gentlebreeze.vpn.sdk.config.SdkConfig
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp

class ViewVpnApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        providesVPNSdk()
        /*VpnSdk.init(
            this, SdkConfig.Builder(BuildConfig.ACCOUNT_NAME, BuildConfig.API_KEY, BuildConfig.AUTH_SUFFIX).client(
        BuildConfig.CLIENT
            ).apiHost()
        )*/
        /*VpnSdk.init(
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
        ).also { vpnSdk = it }*/

        Timber.plant(LogTree())

    }

    fun providesVPNSdk(): IVpnSdk {
        val vpnSdkConfig = SdkConfig.Builder(
            com.viewand.vpnview.BuildConfig.ACCOUNT_NAME,

            com.viewand.vpnview.BuildConfig.API_KEY,
            com.viewand.vpnview.BuildConfig.AUTH_SUFFIX
        )
            .client(com.viewand.vpnview.BuildConfig.CLIENT)
            .apiHost(com.viewand.vpnview.BuildConfig.BASE_HOSTNAME)
            .ipGeoUrl(com.viewand.vpnview.BuildConfig.IP_GEO)
            .apiLoginEndpoint(com.viewand.vpnview.BuildConfig.LOGIN_API)
            .apiTokenRefreshEndpoint(com.viewand.vpnview.BuildConfig.REFRESH_API)
            .apiProtocolListEndpoint(com.viewand.vpnview.BuildConfig.PROTOCOL_LIST_API)
            .apiServerListEndpoint(com.viewand.vpnview.BuildConfig.SERVER_LIST_API)
            .apiWireGuardConnectionEndpoint(
                "https://api.wlvpn.com/"
            )
            .apiWireGuardUserPassAuthEndpoint(
                "/generate"
            )
            .apiWireGuardBearerAuthEndpoint(
                "v3/wireguard"
            )
            .build()

        return VpnSdk.init(this, vpnSdkConfig).also { vpnSdk = it }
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