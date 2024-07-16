package com.view.VPNView.roomdatabase

import javax.inject.Inject

class MainRepository @Inject constructor(
    private val database: Maindatabse,

    ) {
    fun getPops(): List<VpnPopCustom> = database.PopDao().getAll()
    fun getfavPops(): List<VpnPopCustom> = database.PopDao().getFavserver()
    fun getcountryFavserver(): List<VpnPopCustom> = database.PopDao().getcountryFavserver()

    fun getselectedpop() = database.PopDao().getselectedserver()
    suspend fun insertAll(pops: List<com.view.VPNView.roomdatabase.VpnPopCustom>) =
        database.PopDao().insertAll(pops)

    suspend fun updatepop(pop: VpnPopCustom) = database.PopDao().update(pop)
    suspend fun selectARandomServer(pop: VpnPopCustom) = database.PopDao().selectARandomServer(pop)
    suspend fun updateallpoptofalse() = database.PopDao().updateAllToFalse()
}

