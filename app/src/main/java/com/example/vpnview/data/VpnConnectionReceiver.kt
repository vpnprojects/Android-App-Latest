package com.example.vpnview.data

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.vpnview.ViewVpnApplication

class VpnConnectionReceiver : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent?) {
            if (intent != null && intent.action != null) {
                when (intent.action) {
                    ACTION_DISCONNECT -> disconnect(context)
                }
            }
        }

        private fun disconnect(context: Context) {

            val notificationManager = context
                .getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            notificationManager.cancel("VpnNotifications", 1001)

            ViewVpnApplication.vpnSdk?.disconnect()
                ?.subscribe({ aBoolean ->
                    // Disconnected from Receiver
                }) { throwable ->
                    // Failed to disconnect
                }
        }

        companion object {
            const val ACTION_DISCONNECT = "com.myapp.action.DISCONNECT"
        }
    }
