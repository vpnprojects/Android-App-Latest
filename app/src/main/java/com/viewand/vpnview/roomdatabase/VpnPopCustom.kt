package com.viewand.vpnview.roomdatabase

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(tableName = "pop", primaryKeys = ["city", "country"])
data class VpnPopCustom(

    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "city") val city: String,
    @ColumnInfo(name = "country") val country: String,
    @ColumnInfo(name = "countryCode") val countryCode: String,
    @ColumnInfo(name = "latitude") val latitude: Double,
    @ColumnInfo(name = "longitude") val longitude: Double,
    @ColumnInfo(name = "serverCount") val serverCount: Int,
    @ColumnInfo(name = "isFav") var isFav: Boolean,
    @ColumnInfo(name = "iscountryFav") var iscountryFav: Boolean,

    @ColumnInfo(name = "serverconnected") var isserverconnected: Boolean


)
