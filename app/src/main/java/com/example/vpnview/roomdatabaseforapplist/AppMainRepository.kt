package com.example.vpnview.roomdatabaseforapplist

import javax.inject.Inject

class AppMainRepository @Inject constructor(
    private val database: AppMaindatabse,

    ) {
    fun getAllApps(): List<AppCustom> = database.AppDao().getAllApps()
    fun getSelectedApps(): List<AppCustom> = database.AppDao().getSelectedApps()
    fun getdisSelectedApps(): List<AppCustom> = database.AppDao().getdisSelectedApps()
    suspend fun insertAllapps(apps: List<AppCustom>) =
        database.AppDao().insertAllapps(apps)

    suspend fun updateapp(app: AppCustom) = database.AppDao().updateapp(app)
}

