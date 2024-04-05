package com.viewand.vpnview.roomdatabase

import androidx.room.Database
import androidx.room.RoomDatabase


@Database(entities = [VpnPopCustom::class], version = 1, exportSchema = false)
abstract class Maindatabse : RoomDatabase() {
    abstract fun PopDao(): PopDao
}
