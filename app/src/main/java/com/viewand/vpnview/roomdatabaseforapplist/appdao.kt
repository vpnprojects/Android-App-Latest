package com.viewand.vpnview.roomdatabaseforapplist

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface appdao {
    @Query("SELECT * FROM applist")
    fun getAllApps(): List<AppCustom>

    @Query("SELECT * FROM applist WHERE isappselected=1")
    fun getdisSelectedApps(): List<AppCustom>

    @Query("SELECT * FROM applist WHERE isappselected=0")
    fun getSelectedApps(): List<AppCustom>


    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllapps(apps: List<AppCustom>)

    @Update
    suspend fun updateapp(pop: AppCustom)
//    @Delete
//    suspend fun delete(pop: VIEW)
}