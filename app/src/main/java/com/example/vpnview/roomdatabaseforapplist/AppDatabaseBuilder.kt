package com.example.vpnview.roomdatabaseforapplist

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providesDatabase(
        @ApplicationContext context: Context,
    ): AppMaindatabse = Room.databaseBuilder(
        context,
        AppMaindatabse::class.java,
        "APP",
    ).allowMainThreadQueries().build()
}

