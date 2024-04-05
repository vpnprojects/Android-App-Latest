package com.viewand.vpnview.roomdatabaseforapplist

import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "applist")
data class AppCustom(

    @PrimaryKey
    @ColumnInfo(name = "packagename") val packagename: String,

    @ColumnInfo(name = "appname") val appName: String,
    @ColumnInfo(name = "appIcon") val appIcon: String,
    @ColumnInfo(name = "isappselected") var isappselected: Boolean,


    )
