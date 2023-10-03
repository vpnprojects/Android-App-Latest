package com.example.vpnview.data

data class VpnPopCustom(

    val name: String,
    val city: String,
    val country: String,
    val countryCode: String,
    val latitude: Double,
    val longitude: Double,
    var isFav: Boolean = false
)
