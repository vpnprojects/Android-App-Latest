package com.view.VPNView

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import com.gentlebreeze.vpn.sdk.IVpnSdk
import com.gentlebreeze.vpn.sdk.VpnSdk
import com.gentlebreeze.vpn.sdk.config.SdkConfig
import com.microsoft.appcenter.AppCenter
import com.microsoft.appcenter.analytics.Analytics
import com.microsoft.appcenter.crashes.Crashes
import com.view.VPNView.ui.logs.LogTree
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber


@HiltAndroidApp

class ViewVpnApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCenter.start(
            this, "4abb2fa9-3afc-441b-bac7-9131e000706a",
            Analytics::class.java, Crashes::class.java
        )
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
            com.view.VPNView.BuildConfig.ACCOUNT_NAME,

            com.view.VPNView.BuildConfig.API_KEY,
            com.view.VPNView.BuildConfig.AUTH_SUFFIX
        )
            .client(com.view.VPNView.BuildConfig.CLIENT)
            .apiHost(com.view.VPNView.BuildConfig.BASE_HOSTNAME)
            .ipGeoUrl(com.view.VPNView.BuildConfig.IP_GEO)
            .apiLoginEndpoint(com.view.VPNView.BuildConfig.LOGIN_API)
            .apiTokenRefreshEndpoint(com.view.VPNView.BuildConfig.REFRESH_API)
            .apiProtocolListEndpoint(com.view.VPNView.BuildConfig.PROTOCOL_LIST_API)
            .apiServerListEndpoint(com.view.VPNView.BuildConfig.SERVER_LIST_API)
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