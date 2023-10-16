package com.example.vpnview.roomdatabaseforapplist

import android.graphics.drawable.Drawable

data class AppInfo(
    val appIcon: Drawable?,
    val packageName: String,
    val appName: String
)
