package com.example.vpnview.roomdatabase

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface popdao {
    @Query("SELECT * FROM POP")
     fun getAll(): List<VpnPopCustom>
@Query("SELECT * FROM POP WHERE isFav=1")
fun getFavserver():List<VpnPopCustom>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
     suspend fun insertAll(pops:List<VpnPopCustom>)
    @Update
    suspend fun update(pop:VpnPopCustom)
//    @Delete
//    suspend fun delete(pop: VIEW)
}