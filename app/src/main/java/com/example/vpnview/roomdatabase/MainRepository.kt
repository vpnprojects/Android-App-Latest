package com.example.vpnview.roomdatabase

import javax.inject.Inject

class MainRepository @Inject constructor(
    private val database: Maindatabse,

    ) {
      fun getPops(): List<VpnPopCustom> = database.PopDao().getAll()
    fun getfavPops(): List<VpnPopCustom> = database.PopDao().getFavserver()

    suspend  fun insertAll(pops:List<com.example.vpnview.roomdatabase.VpnPopCustom>) = database.PopDao().insertAll(pops)
    suspend fun updatepop(pop:VpnPopCustom)=database.PopDao().update(pop)
}

