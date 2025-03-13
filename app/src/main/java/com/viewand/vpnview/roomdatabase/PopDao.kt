package com.view.VPNView.roomdatabase

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PopDao {
    @Query("SELECT * FROM POP")
    fun getAll(): List<VpnPopCustom>

    @Query("SELECT * FROM POP WHERE isFav=1")
    fun getFavserver(): List<VpnPopCustom>

    @Query("SELECT * FROM POP WHERE iscountryFav=1")
    fun getcountryFavserver(): List<VpnPopCustom>

    @Query("UPDATE POP SET serverconnected = 0")
    suspend fun updateAllToFalse()

    @Query("SELECT * FROM POP WHERE serverconnected=1")
    fun getselectedserver(): VpnPopCustom?

    @Query("SELECT * FROM POP WHERE latitude=:geoLatitude AND longitude = :geoLongitude AND countryCode = :geoCountryCode AND city = :geoCity")
    suspend fun getQCServer(
        geoLatitude: Double,
        geoLongitude: Double,
        geoCountryCode: String,
        geoCity: String
    ): VpnPopCustom?

    @Update
    fun selectARandomServer(pop: VpnPopCustom)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(pops: List<VpnPopCustom>)

    @Update
    suspend fun update(pop: VpnPopCustom)

}