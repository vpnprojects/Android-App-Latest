package com.example.vpnview.data

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class VpnPopCustom(

    val name: String,
    val city: String,
    val country: String,
    val countryCode: String,
    val latitude: Double,
    val longitude: Double,
    val servercount: Int,
    var isFav: Boolean = false
) : Parcelable
