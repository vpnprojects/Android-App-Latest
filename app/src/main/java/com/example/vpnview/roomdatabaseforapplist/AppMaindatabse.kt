package com.example.vpnview.roomdatabaseforapplist

import androidx.room.Database
import androidx.room.RoomDatabase


@Database(entities = [AppCustom::class], version = 1, exportSchema = false)
abstract class AppMaindatabse : RoomDatabase() {
    abstract fun AppDao(): appdao
}
